package ir.kidzyland.story.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val storyListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val tagTreeModel: MutableLiveData<TagTreeModel> = MutableLiveData()
    val clearAdapter: MutableLiveData<Boolean> = MutableLiveData()
    var noDataIsNotVisible = true

    private var pageNum = 1
    private var hasMoreStories = true
    var selectedTagTreeCode: Long = 0
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    private var getStoriesJob: Job? = null

    fun isStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()

    fun isFirstPage() = pageNum == 1

    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenListPageEvent()
    }

    fun getStories(
        categoryCode: Long,
    ) {

        hasMoreStories = true
        pageNum = 1
        clearAdapter.value = true
        selectedTagTreeCode = categoryCode
        storiesUpdated.value = mutableListOf()
        loadStories()
    }

    fun loadStories() {
        getStoriesJob?.cancel()
        stopLoading()

        Log.d("PAGE", "-----> $pageNum")
        getAllProductsOfCategory()
    }

    private fun getAllProductsOfCategory() {
        if (isLoading()) {
            return
        }
        if (!hasMoreStories) {
            return
        }

        storyListEmptyStateCause.postValue(EmptyStateCause.None)

        startLoading()
        getStoriesJob =
            storyRepositoryUseCase.getAllProductsOfCategory(
                tagTreeCode = selectedTagTreeCode,
                pageNum
            )
                .onEach { result ->
                    when (result) {
                        is Result.Success -> {
                            val items = result.data.map { it.toPresentation() }
                            storiesUpdated.value = items.toMutableList()
                            pageNum += 1

                            // Query Stories have no Paging so add this two lines here
                            sendArriveEndOfStoriesListEvent()
                            hasMoreStories = true
                        }

                        is Result.Error -> {
                            when (result.error) {
                                is Error.EmptyResult -> {
                                    if (isFirstPage()) {
                                        storiesUpdated.value = mutableListOf()
                                        storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                                    } else {
                                        sendArriveEndOfStoriesListEvent()
                                        hasMoreStories = false
                                    }
                                }

                                is Error.NotFound -> {
                                    sendOpenListPageErrorEvent()
                                    // show noData
                                    if (isFirstPage()) {
                                        storyListEmptyStateCause.postValue(EmptyStateCause.Data)
                                    } else {
                                        sendArriveEndOfStoriesListEvent()
                                        hasMoreStories = false
                                    }
                                }


                                is Error.Internet -> storyListEmptyStateCause.postValue(
                                    EmptyStateCause.Internet
                                )

                                else -> {
                                    sendOpenListPageErrorEvent()
                                    storyListEmptyStateCause.postValue(EmptyStateCause.Server)
                                }
                            }
                        }
                    }
                    stopLoading()
                }.launchIn(viewModelScope)
    }

    /**
     * send firebase events
     */

    private fun sendOpenListPageEvent() {
        eventManager.openListPageEvent()
    }

    private fun sendOpenListPageErrorEvent() {
        eventManager.openListPageErrorEvent()
    }

    fun sendSelectSubCategoryEvent(subCategory: String) {
        eventManager.selectSubCategoryEvent(subCategory)
    }

    fun sendSearchFromCategoryEvent() {
        eventManager.searchFromCategory()
    }

    private fun sendArriveEndOfStoriesListEvent() {
        tagTreeModel.value?.name?.let {
            eventManager.arriveEndOfStoriesListEvent(it)
        }
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}
