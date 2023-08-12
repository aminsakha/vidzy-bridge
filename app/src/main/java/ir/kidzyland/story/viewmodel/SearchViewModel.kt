package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    private val stories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()

    val storyNotFound: MutableLiveData<Boolean> = MutableLiveData()
    val showSuggestedTitle: MutableLiveData<Boolean> = MutableLiveData() //2
    val suggestedStories: MutableList<StoryModel> = arrayListOf() //2

    fun isStoriesLoaded() = !stories.value.isNullOrEmpty()


    private var pageNum = 1
    private var hasMoreStories = true
    private var searchKeyword: String = ""

    init {
        stopLoading()
        stories.value = arrayListOf()
    }

    fun sendOpenStoryFromSearchPageEvent(entityId: Long, title: String) {
        eventManager.openStoryFromSearchPageEvent(entityId, title)
    }

    fun sendOpenSearchPage() {
        eventManager.openSearchPage()
    }

    fun isSuggestedStoriesLoaded(): Boolean = !suggestedStories.isNullOrEmpty() //2

    fun searchTheWord(keyword: String) {
        if (TextUtils.isEmpty(keyword)) {
            searchKeyword = keyword
            clearAdapter.value = true
            errorEvent.value = ErrorEvent(textRes = R.string.error_no_story_found)
            return
        }

        if (!isTheSameWord(keyword)) {
            // it's new keyword
            clearAdapter.value = true
            searchKeyword = keyword
            hasMoreStories = true
            pageNum = 1
            stories.value?.clear()
            storyNotFound.value = false
            showSuggestedTitle.value = false
        }
        sendSearchStoryEvent(keyword)
        searchForStories()
    }

    private fun isTheSameWord(keyword: String): Boolean = searchKeyword == keyword

    fun loadNextPage() {
        if (TextUtils.isEmpty(searchKeyword)) {
            return
        }
        searchForStories()
    }

    private fun searchForStories() {
        if (isLoading())
            return
        if (!hasMoreStories)
            return
        storyNotFound.value = false
        showSuggestedTitle.value = false
        startLoading()
        viewModelScope.launch {
            when (val response =
                storyRepositoryUseCase.searchForStory(page = pageNum, searchKeyword)
                    .also {
                        stopLoading()
                    }) {
                is Result.Success -> {
                    if (pageNum == 1) {
                        sendSearchStoryResultEvent(searchKeyword, response.data.size)
                    }
                    if (response.data.isNullOrEmpty()) {
                        // show noData
                        if (pageNum == 1) {
                            storyNotFound.value = true
                            getSuggestedStories()
                        } else
                            hasMoreStories = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        storiesUpdated.value = result.toMutableList()
                        pageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (pageNum == 1) {
                                storyNotFound.value = true
                                getSuggestedStories()
                            } else
                                hasMoreStories = false

                        }
                        else -> {
                            handleError(response.error)
                        }
                    }

                    sendSearchStoryErrorEvent(searchKeyword, response.error.toString())
                }
            }
        }
    }

    private fun getSuggestedStories() { //2
        startLoading()
        suggestedStories.clear()
        showSuggestedTitle.value = true
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories().also {
                stopLoading()
            }) {
                is Result.Success -> {
                    showSuggestedTitle.value = true
                    if (!result.data.isNullOrEmpty()) {
                        suggestedStories.addAll(result.data.map { it.toPresentation() })
                        storiesUpdated.value = suggestedStories
                    }
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun sendSearchStoryEvent(searchWord: String) {
        eventManager.searchStoryEvent(searchWord)
    }

    private fun sendSearchStoryErrorEvent(searchWord: String, error: String) {
        eventManager.searchStoryErrorEvent(searchWord, error)
    }

    private fun sendSearchStoryResultEvent(searchWord: String, foundStoriesCount: Int) {
        eventManager.searchStoryResultEvent(searchWord, foundStoriesCount)
    }

    fun sendOpenSuggestedStoryFromSearchPage(entityId: Long, title: String) {
        eventManager.openSuggestedStoryFromSearchPage(entityId, title)
    }
}