package ir.vidzy.app.feature.serial.seasonlist

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.SeasonUiModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SeasonListContract {
    data class State(
        val isLoading: Boolean = false,
        val isActivityInfoLoading: Boolean = false,
        val isEpisodeLoading: Boolean = false,
        val serialId: Long? = null,
        val seasonsList: ImmutableList<SeasonUiModel> = persistentListOf(),
        val episodeList: ImmutableList<VideoUiModel> = persistentListOf(),
        val serial: VideoUiModel? = null,
        val serialInfo: ActivityInfoUiModel? = null,
        val showLoginDialog: Boolean = false,
        val showNoInternet: Boolean = false,
        val showServerError: Boolean = false,
        val isEmptyList: Boolean = false,
        val selectedSeasonIndex: Int = 0
    ) {
        val episodeTime = seasonsList.getOrNull(0)?.episodes?.firstOrNull()?.duration
        val seasonId = seasonsList.getOrNull(selectedSeasonIndex)?.id ?: 0
    }

    sealed interface Action {
        data class OnLaunch(val serialId: Long) : Action
        data object OnLikeOrRemoveClicked : Action
        data object OnDisLikeOrRemoveClicked : Action
        data object OnBackClicked : Action
        data class OnSeasonSelected(val index: Int, val seasonId: Long) : Action
        data class OnEpisodeItemClicked(val id: Long) : Action
    }

    sealed interface Effect {
        data class ShowError(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object NavigateToLogin : Effect
        data object NavigateToBack : Effect
        data class NavigateToSingleEpisode(val id: Long, val seasonId: Long) : Effect
    }
}