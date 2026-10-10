package ir.vidzy.app.feature.serial.serialsingle

import android.net.Uri
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.VideoUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

object SingleSerialContract {

    data class State(
        val isLoading: Boolean = false,
        val isDownloadRequestLoading: Boolean = false,
        val isSerialEpisodeLoading: Boolean = false,
        val serialId: Long? = null,
        val serial: VideoUiModel? = null,
        val seasonId: Long? = null,
        val isFave: Boolean = false,
        val seriaEpisodeList: ImmutableList<VideoUiModel> = persistentListOf(),
        val isEmptyEpisodeList: Boolean = false,
        val serialInfo: ActivityInfoUiModel? = null,
        val eventSourceScreen: SourceScreens = SourceScreens.DETAIL,
        val showLoginDialog: Boolean = false,
        val isDownloaded: Boolean = false,
        val videoDownloadState: VideoDownloadState = VideoDownloadState.NotExist,
        val needDownloadPremiumService: Boolean = false,
        val needDownloadConformation: Boolean = false,
        val existInPausedDownload: Boolean = false,
        val existInDownloading: Boolean = false,
        val needTryAgainToWatch: Boolean = false,
    ) {
        val isDownloadedVideo = videoDownloadState == VideoDownloadState.Completed
        val isExistInPausedDownloadList = videoDownloadState == VideoDownloadState.Paused
        val isExistInDownloadingList = videoDownloadState == VideoDownloadState.IsDownloading
    }

    sealed interface Action {
        data class OnLaunch(val serialId: Long, val source: SourceScreens, val seasonId: Long) :
            Action

        data object OnBackClicked : Action
        data object OnLoginClicked : Action
        data object OnFavoriteClicked : Action
        data class OnPlayVideoClicked(val id: Long) : Action
        data object OnDownloadClick : Action
        data object DismissDialog : Action
        data object StartDownload : Action
        data object PauseDownloadVideo : Action
        data object ResumeDownloadVideo : Action
        data class OnShareClicked(val title: String, val entityId: Long) : Action
        data object ShowSubscription : Action
        data class GetPaymentData(val uri: Uri?) : Action
        data class OnEpisodeItemClicked(val id: Long) : Action
    }

    sealed interface Effect {
        data object NavigateToBack : Effect
        data class ShowError(val message: UiText) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data object NavigateToLogin : Effect
        data class NavigateToOnlinePlayer(val id: Long) : Effect
        data class NavigateToOfflinePlayer(val movie: VideoUiModel) : Effect
        data object NavigateToDownload : Effect
        data class ShareSerial(val title: String, val entityId: Long) : Effect
        data object NavigateToSubscription : Effect
    }

    sealed class VideoDownloadState {
        data object Completed : VideoDownloadState()
        data object Paused : VideoDownloadState()
        data object IsDownloading : VideoDownloadState()
        data object NotExist : VideoDownloadState()
    }
}