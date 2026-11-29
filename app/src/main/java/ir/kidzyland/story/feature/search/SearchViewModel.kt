package ir.kidzyland.story.feature.search

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetMostFavoriteStoriesUseCase
import ir.kidzyland.domain.usecases.story.GetSearchedStoriesUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.story.feature.search.model.toPresentation
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel
@Inject
constructor(
    private val getSearchedStoriesUseCase: GetSearchedStoriesUseCase,
    private val getMostFavoriteStoriesUseCase: GetMostFavoriteStoriesUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<SearchContract.State, SearchContract.Action, SearchContract.Effect>(
        initialUiState = SearchContract.State(),
    ) {
    private val searchRequests = MutableStateFlow("" to SearchContract.InputType.Text)

    private var currentRequestId = 0L
    private var suggestionsJob: Job? = null
    // Bind refresh callbacks to their paging request, never to a newer text-field value.
    private val pagingRequests = MutableStateFlow(
        0L to flowOf(PagingData.empty<SearchStoryUiModel>()),
    )
    val stories = pagingRequests.asStateFlow()

    init {
        viewModelScope.launch {
            searchRequests.collectLatest { (rawQuery, inputType) ->
                val requestId = ++currentRequestId
                pagingRequests.value = 0L to flowOf(PagingData.empty())
                val query = rawQuery.trim()
                if (query.length < MIN_QUERY_LENGTH) return@collectLatest
                delay(SEARCH_DEBOUNCE_MILLIS)
                sendEventUseCase(
                    AppAnalyticsEvents.SearchQueryEnter(
                        searchQuery = query,
                        searchType = when (inputType) {
                            SearchContract.InputType.Text -> SEARCH_TYPE_TEXT
                            SearchContract.InputType.Voice -> SEARCH_TYPE_VOICE
                        },
                        sourceScreen = AppAnalyticsEvents.SourceScreens.SEARCH,
                    )
                )
                coroutineScope {
                    val pages = getSearchedStoriesUseCase(pageSize = PAGE_SIZE, storyName = query)
                        .map { pagingData -> pagingData.map { it.toPresentation() } }
                        .cachedIn(this)
                    pagingRequests.value = requestId to pages
                    updateUiState { copy(hasActiveSearch = true) }
                    // Keep this query's Paging cache alive until the next input cancels it.
                    awaitCancellation()
                }
            }
        }
    }

    override fun onAction(action: SearchContract.Action) {
        when (action) {
            is SearchContract.Action.QueryChanged ->
                changeQuery(action.query, SearchContract.InputType.Text)

            is SearchContract.Action.VoiceQueryReceived ->
                changeQuery(action.query, SearchContract.InputType.Voice)

            SearchContract.Action.VoiceSearchUnavailable -> {
                emitSideEffect(
                    SearchContract.Effect.ShowMessage(
                        UiText.StringResource(R.string.search_voice_unavailable)
                    )
                )
            }

            SearchContract.Action.ClearClicked -> changeQuery("", SearchContract.InputType.Text)
            is SearchContract.Action.EmptySearchCompleted -> {
                if (uiState.value.suggestionsLoadState == SearchContract.SuggestionsLoadState.NotRequested) {
                    loadSuggestions(action.requestId)
                }
            }
        }
    }

    private fun changeQuery(query: String, inputType: SearchContract.InputType) {
        if (query == uiState.value.query && inputType == uiState.value.inputType) return
        suggestionsJob?.cancel()
        updateUiState {
            copy(
                query = query,
                inputType = inputType,
                hasActiveSearch = false,
                suggestions = emptyList(),
                suggestionsLoadState = SearchContract.SuggestionsLoadState.NotRequested,
            )
        }
        searchRequests.value = query to inputType
    }

    private fun loadSuggestions(requestId: Long) {
        if (
            requestId != currentRequestId ||
            !uiState.value.hasActiveSearch ||
            suggestionsJob?.isActive == true
        ) return
        updateUiState { copy(suggestionsLoadState = SearchContract.SuggestionsLoadState.Loading) }
        suggestionsJob = viewModelScope.launch {
            val result = getMostFavoriteStoriesUseCase(offset = 0, size = 5)
            ensureActive()
            if (requestId != currentRequestId || !uiState.value.hasActiveSearch) return@launch
            when (result) {
                is Result.Success -> updateUiState {
                    copy(
                        suggestions = result.data.map { it.toPresentation() },
                        suggestionsLoadState = SearchContract.SuggestionsLoadState.Success,
                    )
                }
                is Result.Error -> updateUiState {
                    copy(suggestionsLoadState = SearchContract.SuggestionsLoadState.Error)
                }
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
