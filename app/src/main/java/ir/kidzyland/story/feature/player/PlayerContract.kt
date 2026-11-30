package ir.kidzyland.story.feature.player

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.feature.player.model.PlayerDetailsUiModel
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel

object PlayerContract {
    data class State(
        val suggestedStories: List<Story> = emptyList(),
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
        val downloadStatus: DownloadEntry.Status? = null,
        val isDownloadStarting: Boolean = false,
        val showDownloadConfirmation: Boolean = false,
        val audioTitle: String? = null,
    )

    sealed interface Action {
        data object ScreenPaused : Action
        data object RetryClicked : Action
        data object SuggestedStoriesRetryClicked : Action
        data class StoryClicked(val storyId: Long) : Action
        data object BackClicked : Action
        data object PlayClicked : Action
        data object DownloadClicked : Action
        data object DownloadConfirmed : Action
        data object DownloadDismissed : Action
        data class SeekChanged(val positionMs: Long) : Action
        data class SeekByClicked(val offsetMs: Long) : Action
        data object FavoriteClicked : Action
        data object LoginClicked : Action
        data object LoginDialogDismissed : Action
        data object ShareClicked : Action
        data object DescriptionToggleClicked : Action
        data object RatingDialogDismissed : Action
        data class RatingSubmitted(val rating: Int) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object NavigateToLogin : Effect
        data object NavigateToDownloads : Effect
        data class NavigateToStory(val storyId: Long) : Effect
        data class ShareStory(val storyId: Long, val message: UiText) : Effect
        data class ShowDownloadInfo(val message: UiText) : Effect
        data class ShowMessage(val message: UiText, val isError: Boolean = true) : Effect
    }
}
