package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.domain.usecases.story.GetAllProductsOfCategoryUseCase
import ir.kidzyland.story.model.CategoryUiModel
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.model.story.toPresentation
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StoryListViewModel @Inject constructor(
    private val getAllProductsOfCategoryUseCase: GetAllProductsOfCategoryUseCase
) : BaseViewModel() {

    val allStoriesPaging = MutableStateFlow<PagingData<StoryUiModel>>(PagingData.empty())
    val categoryUiModel: MutableLiveData<CategoryUiModel> = MutableLiveData()


    var selectedTagTreeCode: Long = 0
    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    init {
        isMute.value = MusicManager.getInstance().isMute
    }

    fun setCategory(category: CategoryUiModel) {
        this.categoryUiModel.value = category
    }

    fun getStories(
        categoryCode: Long,
    ) {
        selectedTagTreeCode = categoryCode
        loadStories()
    }

    fun loadStories() {
        viewModelScope.launch {
            getAllProductsOfCategoryUseCase(categoryId = selectedTagTreeCode)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    allStoriesPaging.emit(pagingData.map { it.toPresentation() })
                }
        }
    }
}
