package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.domain.usecases.story.GetSearchedStoriesUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.story.SearchedStoryStateModel
import ir.kidzyland.story.model.story.toPresentation
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel
@Inject
constructor(
    private val getSearchedStoriesUseCase: GetSearchedStoriesUseCase,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val allStoriesPaging = MutableStateFlow<PagingData<SearchedStoryStateModel>>(PagingData.empty())
    val isSuggestedStories: MutableLiveData<Boolean> = MutableLiveData()
    private var isStoryTypeDetermined: Boolean = false

    enum class SearchButtonMode {
        VOICE_READY,
        SEARCH_READY,
        CLEAR_READY,
    }

    val searchButtonMode: MutableLiveData<SearchButtonMode> = MutableLiveData()

    private var searchKeyword: String = ""

    init {
        searchButtonMode.value = SearchButtonMode.VOICE_READY
        sendOpenSearchPage()
    }

    fun searchTheWord(keyword: String) {
        if (TextUtils.isEmpty(keyword)) {
            errorEvent.value = ErrorEvent(textRes = R.string.error_no_story_found)
            return
        }

        if (isTheSameWord(keyword)) {
            errorEvent.value = ErrorEvent(textRes = R.string.error_repetitive_search)
            return
        }

        searchKeyword = keyword
        isSuggestedStories.value = false
        sendSearchStoryEvent(keyword)
        searchForStories()
    }

    private fun isTheSameWord(keyword: String): Boolean = searchKeyword == keyword

    fun isSuggestedStories() = isSuggestedStories.value ?: false

    private fun searchForStories() {
        isStoryTypeDetermined = false
        viewModelScope.launch {
            viewModelScope.launch {
                getSearchedStoriesUseCase(storyName = searchKeyword)
                    .cachedIn(viewModelScope)
                    .collectLatest { pagingData ->
                        val mappedPagingData =
                            pagingData.map { item ->
                                if (!isStoryTypeDetermined) {
                                    isStoryTypeDetermined = true
                                    isSuggestedStories.value = !item.first
                                    if (item.first) sendSearchStoryResultEvent()
                                }
                                item.toPresentation()
                            }

                        allStoriesPaging.emit(mappedPagingData)
                    }
            }
        }
    }

    fun changeSearchButtonState(isVoice: Boolean) {
        if (isVoice) {
            searchButtonMode.value = SearchButtonMode.VOICE_READY
        } else {
            searchButtonMode.value = SearchButtonMode.SEARCH_READY
        }
    }

    /** event */
    fun sendSearchQueryEnterEvent(searchType: String, searchQuery: String) {
        sendEventUseCase(
            AppAnalyticsEvents.SearchQueryEnter(
                searchType = searchType,
                sourceScreen = AppAnalyticsEvents.SourceScreens.SEARCH,
                searchQuery = searchQuery,
            )
        )
    }

    private fun sendSearchStoryEvent(searchWord: String) {
        eventManager.searchStoryEvent(searchWord, searchButtonMode.value?.name ?: "text")
    }

    fun sendSearchStoryErrorEvent(error: String) {
        eventManager.searchStoryErrorEvent(
            searchKeyword,
            error,
            searchButtonMode.value?.name ?: "text",
        )
    }

    private fun sendSearchStoryResultEvent() {
        eventManager.searchStoryResultEvent(searchKeyword, searchButtonMode.value?.name ?: "text")
    }

    fun sendSearchStoryResultByZeroValueEvent() {
        eventManager.searchStoryResultByZeroValueEvent(
            searchKeyword,
            searchButtonMode.value?.name ?: "text",
        )
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    private fun sendOpenSearchPage() {
        eventManager.openSearchPage()
    }

    fun sendClickOnVoiceSearchEvent() {
        eventManager.clickOnVoiceSearch()
    }
}
