package ir.vidzy.app.feature.search

import androidx.lifecycle.viewModelScope
import androidx.paging.*
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.R
import ir.vidzy.app.feature.search.SearchContract.Action
import ir.vidzy.app.feature.search.SearchContract.Effect
import ir.vidzy.app.feature.search.SearchContract.SearchContentState
import ir.vidzy.app.feature.search.SearchContract.State
import ir.vidzy.app.mapper.toEmptyStateType
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.search.SearchVideoPagingUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import java.text.Normalizer
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel
@Inject
constructor(
    private val searchVideoPagingUseCase: SearchVideoPagingUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<State, Action, Effect>(initialUiState = State()) {
    private val immediateQueries = MutableSharedFlow<String?>(extraBufferCapacity = 1)
    private var handledRefreshError: Throwable? = null
    private var isAwaitingFirstRefresh = false

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val searchResults =
        merge(
            uiState
                .map { state ->
                    state.query.toSearchQueryOrNull()
                }.distinctUntilChanged()
                .debounce { query ->
                    if (query == null) 0L else SEARCH_DEBOUNCE.inWholeMilliseconds
                },
            immediateQueries,
        )
            .distinctUntilChanged()
            .flatMapLatest { query ->
                query?.let { searchVideoPagingUseCase(name = it) }
                    ?: flowOf(PagingData.empty())
            }.cachedIn(viewModelScope)

    override fun onAction(action: Action) {
        when (action) {
            is Action.QueryChanged -> onQueryChanged(action.query)
            Action.SearchClicked -> submitSearch(SearchMethod.TEXT)
            Action.VoiceSearchClicked -> emitSideEffect(Effect.StartVoiceSearch)
            is Action.VoiceSearchResult -> onVoiceSearchResult(action.query)
            Action.VoiceSearchUnavailable ->
                emitSideEffect(
                    Effect.ShowError(UiText.StringResource(R.string.voice_detection_not_active)),
                )

            is Action.ResultClicked -> onResultClicked(action.result)
            is Action.PagingStateChanged ->
                onPagingStateChanged(action.refreshState, action.itemCount)
        }
    }

    private fun onQueryChanged(query: String) {
        val wasSearchable = uiState.value.query.toSearchQueryOrNull() != null
        val isSearchable = query.toSearchQueryOrNull() != null
        isAwaitingFirstRefresh = !wasSearchable && isSearchable
        updateUiState {
            copy(
                query = query,
                contentState =
                    when {
                        !isSearchable -> SearchContentState.Idle
                        !wasSearchable -> SearchContentState.Loading
                        else -> contentState
                    },
            )
        }
    }

    private fun onPagingStateChanged(refreshState: LoadState, itemCount: Int) {
        val query = uiState.value.query.toSearchQueryOrNull()
        if (query == null || refreshState !is LoadState.NotLoading || itemCount > 0) {
            isAwaitingFirstRefresh = false
        }

        val error = (refreshState as? LoadState.Error)?.error as? Error
        val contentState =
            when {
                query == null -> SearchContentState.Idle
                isAwaitingFirstRefresh -> SearchContentState.Loading
                refreshState is LoadState.Loading && itemCount == 0 ->
                    SearchContentState.Loading

                error == Error.EmptyResult || error == Error.NotFound ->
                    SearchContentState.Empty

                refreshState is LoadState.Error && itemCount == 0 ->
                    SearchContentState.Error((error ?: Error.Unknown).toEmptyStateType())

                refreshState is LoadState.NotLoading && itemCount == 0 ->
                    SearchContentState.Empty

                else -> SearchContentState.Success
            }

        updateUiState { copy(contentState = contentState) }

        if (refreshState !is LoadState.Error) {
            handledRefreshError = null
            return
        }

        if (
            uiState.value.query.toSearchQueryOrNull() != null &&
            error != Error.EmptyResult &&
            error != Error.NotFound &&
            refreshState.error !== handledRefreshError
        ) {
            emitSideEffect(Effect.ShowError((error ?: Error.Unknown).toUiText()))
        }
        handledRefreshError = refreshState.error
    }

    private fun onVoiceSearchResult(query: String) {
        onQueryChanged(query)
        submitSearch(SearchMethod.VOICE)
    }

    private fun submitSearch(method: SearchMethod) {
        val query = uiState.value.query.normalizeSearchQuery()
        if (query.length < MIN_SEARCH_QUERY_LENGTH) {
            if (query.isEmpty()) {
                emitSideEffect(
                    Effect.ShowError(UiText.StringResource(R.string.search_text_empty_error)),
                )
            }
            return
        }

        sendEventUseCase(
            AppAnalyticsEvents.SearchQueryEnter(
                searchQuery = query,
                searchType = method.analyticsValue,
                sourceScreen = SourceScreens.HOME,
            ),
        )
        updateUiState { copy(query = query) }
        immediateQueries.tryEmit(query)
    }

    private fun onResultClicked(result: Video) {
        when (result.type) {
            ProductType.Film,
            ProductType.Episode,
                -> {
                sendEventUseCase(
                    AppAnalyticsEvents.VideoDetailView(
                        contentTitle = result.name,
                        contentType = result.type.name.lowercase(),
                        sourceScreen = SourceScreens.HOME,
                    ),
                )
                emitSideEffect(Effect.NavigateToVideo(result.entityId))
            }

            ProductType.Serial -> {
                sendEventUseCase(
                    AppAnalyticsEvents.ContentSeasonView(
                        contentTitle = result.name,
                        sourceScreen = SourceScreens.HOME,
                    ),
                )
                emitSideEffect(Effect.NavigateToSerial(result.entityId))
            }

            ProductType.Season ->
                emitSideEffect(Effect.NavigateToSeason(result.entityId, result.name))

            ProductType.Banner,
            ProductType.Character,
                -> Unit
        }
    }

    private enum class SearchMethod(val analyticsValue: String) {
        TEXT("text"),
        VOICE("voice"),
    }
}

private val SEARCH_DEBOUNCE = 1_200.milliseconds
private const val MIN_SEARCH_QUERY_LENGTH = 2
private val repeatedWhitespace = Regex("\\s+")

private fun String.normalizeSearchQuery(): String =
    Normalizer.normalize(this, Normalizer.Form.NFKC).trim().replace(repeatedWhitespace, " ")

private fun String.toSearchQueryOrNull(): String? =
    normalizeSearchQuery().takeIf { it.length >= MIN_SEARCH_QUERY_LENGTH }
