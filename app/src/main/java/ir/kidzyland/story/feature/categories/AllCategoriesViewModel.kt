package ir.kidzyland.story.feature.categories

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetAllStoryCategoriesUseCase
import ir.kidzyland.story.feature.categories.model.toPresentation
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AllCategoriesViewModel
@Inject
constructor(
    private val getAllStoryCategoriesUseCase: GetAllStoryCategoriesUseCase,
) : MviViewModel<
        AllCategoriesContract.State,
        AllCategoriesContract.Action,
        AllCategoriesContract.Effect,
    >(initialUiState = AllCategoriesContract.State()) {

    init {
        loadCategories()
    }

    override fun onAction(action: AllCategoriesContract.Action) {
        when (action) {
            AllCategoriesContract.Action.RetryClicked -> loadCategories()
            AllCategoriesContract.Action.BackClicked ->
                emitSideEffect(AllCategoriesContract.Effect.NavigateBack)
            is AllCategoriesContract.Action.CategoryClicked ->
                emitSideEffect(
                    AllCategoriesContract.Effect.NavigateToCategoryStories(action.categoryId),
                )
        }
    }

    private fun loadCategories() {
        if (uiState.value.isLoading) return

        updateUiState { copy(isLoading = true, hasError = false) }
        viewModelScope.launch {
            when (val result = getAllStoryCategoriesUseCase()) {
                is Result.Success -> {
                    val categories = result.data.map { category -> category.toPresentation() }
                    updateUiState {
                        copy(
                            categories = categories,
                            isLoading = false,
                            hasError = categories.isEmpty(),
                        )
                    }
                }

                is Result.Error -> updateUiState { copy(isLoading = false, hasError = true) }
            }
        }
    }
}
