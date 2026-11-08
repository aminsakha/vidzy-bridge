package ir.kidzyland.story.feature.favorites

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.story.Story

object FavoritesContract {
    data class State(
        val stories: List<Story> = emptyList(),
        val isLoading: Boolean = false,
        val hasError: Boolean = false,
        val pendingDeleteStory: Story? = null,
    )

    sealed interface Action {
        data object BackClicked : Action

        data object RetryClicked : Action

        data class PlayClicked(val storyId: Long) : Action

        data class DeleteClicked(val story: Story) : Action

        data object ConfirmDeleteClicked : Action

        data object DismissDeleteDialog : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data class NavigateToPlayer(val storyId: Long) : Effect

        data class ShowToast(val message: UiText) : Effect
    }
}
