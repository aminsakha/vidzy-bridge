package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.model.TagTreeModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val allStoriesPaging = MutableStateFlow<PagingData<StoryModel>>(PagingData.empty())
    val tagTreeModel: MutableLiveData<TagTreeModel> = MutableLiveData()


    var selectedTagTreeCode: Long = 0
    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenListPageEvent()
    }

    fun setTagTreeModel(tagTreeModel: TagTreeModel) {
        this.tagTreeModel.value = tagTreeModel
    }

    fun getStories(
        categoryCode: Long,
    ) {
        selectedTagTreeCode = categoryCode
        loadStories()
    }

    fun loadStories() {
        viewModelScope.launch {
            storyRepositoryUseCase.getAllProductsOfCategory(tagTreeCode = selectedTagTreeCode)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    allStoriesPaging.emit(pagingData.map { it.toPresentation() })
                }
        }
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
