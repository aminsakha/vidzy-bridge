package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.story.GetAllProductsOfCategoryUseCase

import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.TagTreeUiModel
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val getAllProductsOfCategoryUseCase: GetAllProductsOfCategoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val allStoriesPaging = MutableStateFlow<PagingData<StoryUiModel>>(PagingData.empty())
    val tagTreeModel: MutableLiveData<TagTreeUiModel> = MutableLiveData()


    var selectedTagTreeCode: Long = 0
    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    init {
        isMute.value = MusicManager.getInstance().isMute
        sendOpenListPageEvent()
    }

    fun setTagTreeModel(tagTreeModel: TagTreeUiModel) {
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
            getAllProductsOfCategoryUseCase(tagTreeCode = selectedTagTreeCode)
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

    fun sendSelectSubCategoryEvent(subCategory: String) {
        eventManager.selectSubCategoryEvent(subCategory)
    }

    fun sendSearchFromCategoryEvent() {
        eventManager.searchFromCategory()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}
