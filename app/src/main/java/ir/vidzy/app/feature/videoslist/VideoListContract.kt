package ir.vidzy.app.feature.videoslist

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.feature.videoslist.model.VideoListType
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object VideoListContract {

    data class State(
        val isLoading: Boolean = false,
        val name: String = "",
        val id: Long = 0,
        val tags: List<String> = emptyList(),
        val pageNumber: Int = 1,
        val hasMoreVideos: Boolean = true,
        val screenType: VideoListType = VideoListType.NONE,
        val videoList: ImmutableList<VideoUiModel> = persistentListOf(),
        val showLoginDialog: Boolean = false,
        val showNoInternet: Boolean = false,
        val showServerError: Boolean = false,
        val isEmptyList: Boolean = false
    ) {
        val isSeasonType = screenType == VideoListType.SEASON
    }

    sealed interface Action {
        data class OnLaunch(
            val type: VideoListType,
            val name: String,
            val id: Long,
            val tags: List<String>
        ) : Action

        data object DismissDialogs : Action
        data object OnBackClicked : Action
        data class OnItemClicked(val video: VideoUiModel) : Action
        data object OnPaginate : Action
        data object OnRetry : Action
        data object OnLoginClicked : Action
    }

    sealed interface Effect {
        data class ShowError(val message: UiText) : Effect
        data class NavigateToSerial(val entityId: Long) : Effect
        data class NavigateToSeason(val video: VideoUiModel) : Effect
        data class NavigateToSingleVideo(val video: VideoUiModel) : Effect
        data object NavigateToBack : Effect
        data object NavigateToLogin : Effect
    }
}