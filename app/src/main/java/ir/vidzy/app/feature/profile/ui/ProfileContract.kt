package ir.vidzy.app.feature.profile.ui

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.FormattedTimeUiModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.domain.model.Video

object ProfileContract {

    data class State(
        val pageState: PageState = PageState.Loading,
        val user: UserUiModel? = null,
        val phoneNumber: String = "",
        val isMusicMuted: Boolean = true,
        val childrenExpanded: Boolean = false,
        val children: List<UserUiModel> = emptyList(),
        val areChildrenLoading: Boolean = false,
        val showChildrenEmpty: Boolean = false,
        val favouritesState: FavouritesState = FavouritesState.Loading,
        val favourites: List<Video> = emptyList(),
        val subscriptionState: SubscriptionState = SubscriptionState.Hidden,
        val isBlockingLoading: Boolean = false,
        val dialogState: DialogState? = null,
    )

    enum class PageState {
        Loading,
        NotLoggedIn,
        ChildLoggedIn,
        ParentLoggedIn,
    }

    enum class FavouritesState {
        Loading,
        Data,
        Empty,
    }

    sealed interface SubscriptionState {
        data object Hidden : SubscriptionState

        data object WithoutSubscription : SubscriptionState

        data class Active(
            val name: String,
            val remainingTime: FormattedTimeUiModel,
        ) : SubscriptionState

        data object ZypodCollaboration : SubscriptionState
    }

    sealed interface DialogState {
        data object MoreOptions : DialogState

        data object Logout : DialogState

        data class RemoveFavourite(val video: Video) : DialogState

        data class SwitchChild(val child: UserUiModel) : DialogState
    }

    sealed interface Action {
        data object Resumed : Action

        data object LoginClicked : Action

        data object MoreOptionsClicked : Action

        data object DialogDismissed : Action

        data object LogoutClicked : Action

        data object LogoutConfirmed : Action

        data object AboutClicked : Action

        data object PrivacyClicked : Action

        data object MusicClicked : Action

        data object BuySubscriptionClicked : Action

        data object MoreFavouritesClicked : Action

        data object ToggleChildrenClicked : Action

        data class ChildClicked(val child: UserUiModel) : Action

        data class SwitchChildConfirmed(val ssoId: Long) : Action

        data class FavouriteClicked(val video: Video) : Action

        data class RemoveFavouriteClicked(val video: Video) : Action

        data class RemoveFavouriteConfirmed(val video: Video) : Action
    }

    sealed interface Effect {
        data object NavigateToLogin : Effect

        data object NavigateToSubscription : Effect

        data object NavigateToFavourites : Effect

        data object NavigateToAbout : Effect

        data object NavigateToPrivacy : Effect

        data object RestartApp : Effect

        data object NotifyUserSwitched : Effect

        data class NavigateToVideo(val video: Video) : Effect

        data class ShowError(val message: UiText) : Effect

        data class ShowMessage(val message: UiText) : Effect

        data class InitializeMusic(val isMuted: Boolean) : Effect

        data class SetMusicMuted(val isMuted: Boolean) : Effect
    }
}
