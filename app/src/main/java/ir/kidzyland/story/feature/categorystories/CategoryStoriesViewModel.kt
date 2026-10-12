package ir.kidzyland.story.feature.categorystories

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetAllProductsOfCategoryUseCase
import ir.kidzyland.domain.usecases.story.GetCategoryByIdUseCase
import ir.kidzyland.story.feature.categorystories.model.CategoryStoryUiModel
import ir.kidzyland.story.feature.categorystories.model.toPresentation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CategoryStoriesViewModel
@Inject
constructor(
    private val getCategoryByIdUseCase: GetCategoryByIdUseCase,
    private val getAllProductsOfCategoryUseCase: GetAllProductsOfCategoryUseCase,
) : MviViewModel<
        CategoryStoriesContract.State,
        CategoryStoriesContract.Action,
        CategoryStoriesContract.Effect,
        >(initialUiState = CategoryStoriesContract.State()) {

    private val storiesByCategory = mutableMapOf<Long, Flow<PagingData<CategoryStoryUiModel>>>()

    override fun onAction(action: CategoryStoriesContract.Action) {
        when (action) {
            is CategoryStoriesContract.Action.Started -> start(action.parentCategoryId)
            is CategoryStoriesContract.Action.FilterSelected -> selectFilter(action.categoryId)
            CategoryStoriesContract.Action.RetryClicked -> retryCategoryMetadata()
            CategoryStoriesContract.Action.BackClicked ->
                emitSideEffect(CategoryStoriesContract.Effect.NavigateBack)
            is CategoryStoriesContract.Action.StoryClicked ->
                emitSideEffect(
                    CategoryStoriesContract.Effect.NavigateToPlayer(action.storyId),
                )
        }
    }

    fun storiesFor(categoryId: Long): Flow<PagingData<CategoryStoryUiModel>> =
        storiesByCategory.getOrPut(categoryId) {
            flow {
                emitAll(
                    getAllProductsOfCategoryUseCase(
                        categoryId = categoryId,
                        pageSize = PAGE_SIZE,
                    ),
                )
            }
                .map { pagingData -> pagingData.map { story -> story.toPresentation() } }
                .cachedIn(viewModelScope)
        }

    private fun start(parentCategoryId: Long) {
        val currentState = uiState.value
        if (
            currentState.parentCategoryId == parentCategoryId &&
            currentState.categoryDetailsLoadState != CategoryStoriesContract.CategoryDetailsLoadState.Idle
        ) {
            return
        }

        updateUiState {
            copy(
                parentCategoryId = parentCategoryId,
                categoryName = "",
                categoryFilters = emptyList(),
                selectedCategoryId = parentCategoryId,
                categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Loading,
            )
        }
        loadCategoryMetadata(parentCategoryId)
    }

    private fun retryCategoryMetadata() {
        val currentState = uiState.value
        if (currentState.categoryDetailsLoadState != CategoryStoriesContract.CategoryDetailsLoadState.Error) {
            return
        }
        val parentCategoryId = currentState.parentCategoryId ?: return
        updateUiState {
            copy(categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Loading)
        }
        loadCategoryMetadata(parentCategoryId)
    }

    private fun loadCategoryMetadata(parentCategoryId: Long) {
        if (parentCategoryId <= 0L) {
            updateUiState {
                copy(categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Error)
            }
            return
        }

        viewModelScope.launch {
            when (val result = getCategoryByIdUseCase(parentCategoryId)) {
                is Result.Success ->
                    updateUiState {
                        copy(
                            categoryName = result.data.name,
                            categoryFilters =
                                result.data.categoryFilters.map { filter -> filter.toPresentation() },
                            categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Success,
                        )
                    }

                is Result.Error ->
                    updateUiState {
                        copy(categoryDetailsLoadState = CategoryStoriesContract.CategoryDetailsLoadState.Error)
                    }
            }
        }
    }

    private fun selectFilter(categoryId: Long) {
        if (uiState.value.selectedCategoryId == categoryId) return
        updateUiState { copy(selectedCategoryId = categoryId) }
    }

    private companion object {
        const val PAGE_SIZE = 15
    }
}
