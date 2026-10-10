package ir.kidzyland.story.feature.player

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

object PlayerContract {
    data class State(
        val suggestedStories: List<SuggestedStoryUiModel> = emptyList(),
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val slides: List<PlayerSlideUiModel> = emptyList(),
        val title: String = "",
        val isGalleryLoading: Boolean = true,
        val galleryErrorMessage: UiText? = null,
        val galleryPositionMs: Long? = null,
        val galleryDurationMs: Long = 0L,
        val gallerySnapToPage: Boolean = false,
    )

    sealed interface Action {
        data object RetryClicked : Action
        data object SuggestedStoriesRetryClicked : Action
        data class StoryClicked(val storyId: Long) : Action
        data object BackClicked : Action
        data class PlaybackPositionChanged(
            val positionMs: Long,
            val durationMs: Long,
            val snapToPage: Boolean,
        ) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToStory(val storyId: Long) : Effect
    }
}
