package ir.kidzyland.story.feature.categories

import ir.kidzyland.story.feature.categories.model.CategoryUiModel

object AllCategoriesContract {
    data class State(
        val categories: List<CategoryUiModel> = emptyList(),
        val isLoading: Boolean = false,
        val hasError: Boolean = false,
    )

    sealed interface Action {
        data object RetryClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
    }
}
