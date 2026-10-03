package ir.kidzyland.story.feature.search

import androidx.lifecycle.viewModelScope
import androidx.paging.*
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.usecases.story.GetSearchedStoriesUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.story.feature.search.model.toPresentation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel
@Inject
constructor(
    private val getSearchedStoriesUseCase: GetSearchedStoriesUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<SearchContract.State, SearchContract.Action, SearchContract.Effect>(
        initialUiState = SearchContract.State(),
    ) {
    private val searchRequests = MutableStateFlow("" to SearchContract.InputType.Text)

    val stories: Flow<PagingData<SearchStoryUiModel>> =
        searchRequests
            .map { (query, inputType) -> query.trim() to inputType }
            .distinctUntilChanged()
            .debounce(SEARCH_DEBOUNCE_MILLIS.milliseconds)
            .onEach { (query, inputType) ->
                if (query.length >= MIN_QUERY_LENGTH) {
                    updateUiState {
                        if (this.query.trim() == query && this.inputType == inputType) {
                            copy(hasActiveSearch = true)
                        } else {
                            this
                        }
                    }
                    sendEventUseCase(
                        AppAnalyticsEvents.SearchQueryEnter(
                            searchQuery = query,
                            searchType =
                                when (inputType) {
                                    SearchContract.InputType.Text -> SEARCH_TYPE_TEXT
                                    SearchContract.InputType.Voice -> SEARCH_TYPE_VOICE
                                },
                            sourceScreen = AppAnalyticsEvents.SourceScreens.SEARCH,
                        )
                    )
                }
            }
            .flatMapLatest { (query, _) ->
                if (query.length < MIN_QUERY_LENGTH) {
                    flowOf(PagingData.empty())
                } else {
                    getSearchedStoriesUseCase(
                        pageSize = PAGE_SIZE,
                        storyName = query,
                    ).map { pagingData ->
                        pagingData.map { story -> story.toPresentation() }
                    }
                }
            }
            .cachedIn(viewModelScope)

    override fun onAction(action: SearchContract.Action) {
        when (action) {
            is SearchContract.Action.QueryChanged -> {
                updateUiState {
                    copy(
                        query = action.query,
                        inputType = SearchContract.InputType.Text,
                        hasActiveSearch = false,
                    )
                }
                searchRequests.value = action.query to SearchContract.InputType.Text
            }

            is SearchContract.Action.VoiceQueryReceived -> {
                updateUiState {
                    copy(
                        query = action.query,
                        inputType = SearchContract.InputType.Voice,
                        hasActiveSearch = false,
                    )
                }
                searchRequests.value = action.query to SearchContract.InputType.Voice
            }

            SearchContract.Action.VoiceSearchUnavailable -> {
                emitSideEffect(
                    SearchContract.Effect.ShowMessage(
                        UiText.StringResource(R.string.search_voice_unavailable)
                    )
                )
            }

            SearchContract.Action.ClearClicked -> {
                updateUiState {
                    copy(
                        query = "",
                        inputType = SearchContract.InputType.Text,
                        hasActiveSearch = false,
                    )
                }
                searchRequests.value = "" to SearchContract.InputType.Text
            }
        }
    }

    private companion object {
        const val MIN_QUERY_LENGTH = 2
        const val SEARCH_DEBOUNCE_MILLIS = 1_200L
        const val PAGE_SIZE = 50
        const val SEARCH_TYPE_TEXT = "text"
        const val SEARCH_TYPE_VOICE = "voice"
    }
}
