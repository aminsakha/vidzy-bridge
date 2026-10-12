package ir.kidzyland.story.feature.allcategories

import ir.kidzyland.story.feature.allcategories.model.CategoryUiModel

object AllCategoriesContract {
    data class State(
        val categories: List<CategoryUiModel> = emptyList(),
        val isLoading: Boolean = false,
        val hasError: Boolean = false,
    )

    sealed interface Action {
        data object RetryClicked : Action

        data object BackClicked : Action

        data class CategoryClicked(val categoryId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data class NavigateToCategoryStories(val parentCategoryId: Long) : Effect
    }
}
