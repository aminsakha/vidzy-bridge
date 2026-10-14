package ir.kidzyland.story.feature.player

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.player.model.PlayerDetailsUiModel
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel

object PlayerContract {
    data class State(
        val suggestedStories: List<SuggestedStoryUiModel> = emptyList(),
        val isSuggestedStoriesLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val slides: List<PlayerSlideUiModel> = emptyList(),
        val details: PlayerDetailsUiModel? = null,
        val isGalleryLoading: Boolean = true,
        val galleryErrorMessage: UiText? = null,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val gallerySnapToPage: Boolean = false,
        val isRegistering: Boolean = false,
        val isDescriptionExpanded: Boolean = false,
        val isControllerConnected: Boolean = false,
        val playWhenReady: Boolean = false,
        val isBuffering: Boolean = false,
        val canSeek: Boolean = false,
        val showLoginRequiredDialog: Boolean = false,
        val showRatingDialog: Boolean = false,
    )

    sealed interface Action {
        data object RetryClicked : Action
        data object SuggestedStoriesRetryClicked : Action
        data class StoryClicked(val storyId: Long) : Action
        data object BackClicked : Action
        data class PlayClicked(val isCurrentStory: Boolean = false) : Action
        data class SeekChanged(val positionMs: Long) : Action
        data class SeekByClicked(val offsetMs: Long) : Action
        data object FavoriteClicked : Action
        data object LoginClicked : Action
        data object LoginDialogDismissed : Action
        data object ShareClicked : Action
        data object DescriptionToggleClicked : Action
        data object PlaybackCompleted : Action
        data object RatingDialogDismissed : Action
        data class RatingSubmitted(val rating: Int) : Action
        data class ControllerConnectionChanged(val connected: Boolean) : Action
        data class PlaybackFailed(val message: UiText) : Action
        data class PlaybackChanged(
            val positionMs: Long,
            val durationMs: Long,
            val snapToPage: Boolean,
            val playWhenReady: Boolean,
            val isBuffering: Boolean,
            val canSeek: Boolean,
        ) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object NavigateToLogin : Effect
        data class NavigateToStory(val storyId: Long) : Effect
        data class Play(val url: String?) : Effect
        data object Pause : Effect
        data class SeekTo(val positionMs: Long) : Effect
        data class SeekBy(val offsetMs: Long) : Effect
        data class ShareStory(val storyId: Long, val message: UiText) : Effect
        data class ShowMessage(val message: UiText, val isError: Boolean = true) : Effect
    }
}
