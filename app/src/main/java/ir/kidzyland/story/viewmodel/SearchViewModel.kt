package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) :
    BaseViewModel() {

    private val stories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val stoiresUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()

    val storyNotFound: MutableLiveData<Boolean> = MutableLiveData()
    fun isStoriesLoaded() = !stories.value.isNullOrEmpty()



    private var pageNum = 1
    private var hasMoreStories = true
    private var searchKeyword: String = ""

    init {
        stopLoading()
        stories.value = arrayListOf()
    }

    fun sendOpenStoryFromSearchPage(entityId : Long, title: String) {
        eventManager.openStoryFromSearchPageEvent(entityId, title)
    }

    fun sendOpenSearchPage(){
        eventManager.openSearchPage()
    }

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
        startLoading()
        viewModelScope.launch {
            when (val response =
                storyRepositoryUseCase.searchForStory(page = pageNum, searchKeyword)
                    .also {
                        stopLoading()
                    }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        // show noData
                        if (pageNum == 1)
                            storyNotFound.value = true
                        else
                            hasMoreStories = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        stoiresUpdated.value = result.toMutableList()
                        pageNum += 1
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.NotFound -> {
                            // show noData
                            if (pageNum == 1)
                                storyNotFound.value = true
                            else
                                hasMoreStories = false

                        }
                        else -> {
                            handleError(response.error)
                        }
                    }
                }
            }
        }
    }

    private fun sendSearchStoryEvent(searchWord : String){
        eventManager.searchStoryEvent(searchWord)
    }

}