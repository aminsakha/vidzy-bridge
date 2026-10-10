package ir.vidzy.app.feature.movies.single

import android.net.Uri
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object MovieDetailsContract {
    data class State(
        val isLoading: Boolean = false,
        val isActivityInfoLoading: Boolean = false,
        val isDownloadRequestLoading: Boolean = false,
        val isSuggestedMoviesLoading: Boolean = false,
        val movie: VideoUiModel? = null,
        val movieInfo: ActivityInfoUiModel? = null,
        val movieId: Long? = null,
        val eventSourceScreen: SourceScreens = SourceScreens.DETAIL,
        val suggestedMoviesList: ImmutableList<VideoUiModel> = persistentListOf(),
        val isEmptySuggestedList: Boolean = false,
        val needTryAgainToWatch: Boolean = false,
        val isFave: Boolean = false,
        val showLoginDialog: Boolean = false,
        val isDownloaded: Boolean = false,
        val videoDownloadState: VideoDownloadState = VideoDownloadState.NotExist,
        val needDownloadPremiumService: Boolean = false,
        val needDownloadConformation: Boolean = false,
        val existInPausedDownload: Boolean = false,
        val existInDownloading: Boolean = false,
    ) {
        val isDownloadedVideo = videoDownloadState == VideoDownloadState.Completed
        val isExistInPausedDownloadList = videoDownloadState == VideoDownloadState.Paused
        val isExistInDownloadingList = videoDownloadState == VideoDownloadState.IsDownloading
    }

    sealed interface Action {
        data class OnLaunch(val movieId: Long, val source: SourceScreens) : Action
        data object OnLikeOrRemoveClicked : Action
        data object OnDisLikeOrRemoveClicked : Action
        data object OnFavoriteClicked : Action
        data object OnBackClicked : Action
        data class OnPlayVideoClicked(val id: Long) : Action
        data object OnDownloadClick : Action
        data object DismissDialog : Action
        data object StartDownload : Action
        data object OnLoginClicked : Action
        data object PauseDownloadVideo : Action
        data object ResumeDownloadVideo : Action
        data class OnShareClicked(val title: String, val entityId: Long) : Action
        data object ShowSubscription : Action
        data object OnMoreItemClicked : Action
        data class GetPaymentData(val uri: Uri?) : Action
    }

    sealed interface Effect {
        data object NavigateToBack : Effect
        data class ShowError(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object NavigateToLogin : Effect
        data class NavigateToOnlinePlayer(val id: Long) : Effect
        data class NavigateToOfflinePlayer(val movie: VideoUiModel) : Effect
        data object NavigateToDownload : Effect
        data class ShareMovie(val title: String, val entityId: Long) : Effect
        data object NavigateToSubscription : Effect
        data object NavigateToMoviesList : Effect
    }

    sealed class VideoDownloadState {
        object Completed : VideoDownloadState()
        object Paused : VideoDownloadState()
        object IsDownloading : VideoDownloadState()
        object NotExist : VideoDownloadState()
    }
}