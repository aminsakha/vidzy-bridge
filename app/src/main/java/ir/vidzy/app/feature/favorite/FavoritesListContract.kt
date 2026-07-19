package ir.vidzy.app.feature.favorite

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object FavoritesListContract {

    data class State(
        val isLoading: Boolean = false,
        val isEmptyList: Boolean = false,
        val favouritesList: ImmutableList<VideoUiModel> = persistentListOf(),
        val showLoginDialog: Boolean = false
    )

    sealed interface Action {
        data class RemoveFromFavourites(val entityId: Long, val postId: Long) : Action
        data class ItemClicked(val video: VideoUiModel) : Action
        data object DismissLoginDialog : Action
        data object OnLoginClicked : Action
        data object OnBackClicked : Action
    }

    sealed interface Effect {
        data class ShowMessage(val message: UiText) : Effect
        data object NavigateToLogin : Effect
        data object NavigateToBack : Effect
        data class NavigateSingleVideo(val video: VideoUiModel) : Effect
    }

}