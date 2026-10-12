package ir.kidzyland.story.feature.categorystories

import ir.kidzyland.story.feature.categorystories.model.CategoryFilterUiModel

object CategoryStoriesContract {
    data class State(
        val parentCategoryId: Long? = null,
        val categoryName: String = "",
        val categoryFilters: List<CategoryFilterUiModel> = emptyList(),
        val selectedCategoryId: Long? = null,
        val categoryDetailsLoadState: CategoryDetailsLoadState = CategoryDetailsLoadState.Idle,
    )

    enum class CategoryDetailsLoadState {
        Idle,
        Loading,
        Success,
        Error,
    }

    sealed interface Action {
        data class Started(val parentCategoryId: Long) : Action

        data class FilterSelected(val categoryId: Long) : Action

        data object RetryClicked : Action

        data object BackClicked : Action

        data class StoryClicked(val storyId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data class NavigateToPlayer(val storyId: Long) : Effect
    }
}
