package ir.vidzy.app.feature.seasonlist

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.SeasonUiModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SeasonListContract {
    data class State(
        val isLoading: Boolean = false,
        val serialId: Long? = null,
        val seasonsList: ImmutableList<SeasonUiModel> = persistentListOf(),
        val serial: VideoUiModel? = null,
        val serialInfo: ActivityInfoUiModel? = null,
        val showLoginDialog: Boolean = false,
        val showNoInternet: Boolean = false,
        val showServerError: Boolean = false,
        val isEmptyList: Boolean = false
    )

    sealed interface Action {
        data class OnLaunch(val serialId: Long) : Action
    }

    sealed interface Effect {
        data class ShowError(val message: UiText) : Effect
        data object NavigateToLogin : Effect
    }
}