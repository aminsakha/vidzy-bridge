package ir.kidzyland.story.feature.player

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

object PlayerContract {
    data class State(
        val storyId: Long? = null,
        val suggestedStories: List<SuggestedStoryUiModel> = emptyList(),
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
    )

    sealed interface Action {
        data class Started(val storyId: Long) : Action

        data object RetryClicked : Action

        data class StoryClicked(val storyId: Long) : Action
    }

    sealed interface Effect {
        data class NavigateToStory(val storyId: Long) : Effect
    }
}
