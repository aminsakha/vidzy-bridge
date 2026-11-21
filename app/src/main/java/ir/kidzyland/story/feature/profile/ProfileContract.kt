package ir.kidzyland.story.feature.profile

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.models.story.Story

object ProfileContract {
    data class State(
        val isGuest: Boolean,
        val user: User? = null,
        val profileError: Boolean = false,
        val favoriteStories: List<Story>? = null,
        val hasFavoritesError: Boolean = false,
        val downloadedStories: List<DownloadEntry>? = null,
        val hasDownloadsError: Boolean = false,
        val lastListenedStories: List<LastListenedStory>? = null,
        val isChildSelectorExpanded: Boolean = false,
        val authorizedChildren: List<User>? = null,
        val accountActionInProgress: Boolean = false,
        val confirmation: Confirmation? = null,
    )

    sealed interface Confirmation {
        data class Favorite(val id: Long) : Confirmation
        data class Download(val id: String) : Confirmation
        data class SwitchChild(val child: User) : Confirmation
        data object Logout : Confirmation
    }

    sealed interface Action {
        data object ReturnedToProfile : Action
        data object LoginClicked : Action
        data object DownloadsClicked : Action
        data object FavoritesClicked : Action
        data object RetryProfile : Action
        data object RetryDownloads : Action
        data object RetryFavorites : Action
        data object ChildSelectorClicked : Action
        data class ChildClicked(val id: Long) : Action
        data object LogoutClicked : Action
        data object DismissConfirmation : Action
        data object Confirm : Action
        data class PlayClicked(val id: Long, val startPositionMs: Long? = null) : Action
        data class RemoveFavorite(val id: Long) : Action
        data class RemoveDownload(val id: String) : Action
        data class PauseDownload(val id: String) : Action
        data class ResumeDownload(val id: String) : Action
        data class RetryDownload(val id: String) : Action
    }

    sealed interface Effect {
        data object NavigateToGuestHome : Effect
        data object NavigateToLogin : Effect
        data object NavigateToDownloads : Effect
        data object NavigateToFavorites : Effect
        data class NavigateToPlayer(val id: Long, val startPositionMs: Long?) : Effect
        data class ShowError(val message: UiText) : Effect
    }
}
