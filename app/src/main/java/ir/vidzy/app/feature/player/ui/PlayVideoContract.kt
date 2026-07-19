package ir.vidzy.app.feature.player.ui

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.VideoUiModel

object PlayVideoContract {

    data class State(
        val pageState: PageState = PageState.Loading,
        val videoTitle: String = "",
        val posterHash: String? = null,
        val playbackSource: PlaybackSource? = null,
        val isAd: Boolean = false,
        val advertisement: Advertisement? = null,
        val isUsingIranianIp: Boolean? = null,
        val controlsVisible: Boolean = true,
        val controllerInteractionKey: Long = 0,
        val showRetry: Boolean = false,
        val dialogState: DialogState? = null,
        val qualityOptions: List<TrackOption> = emptyList(),
        val subtitleOptions: List<TrackOption> = emptyList(),
    ) {
        val isLoading: Boolean
            get() = pageState == PageState.Loading
    }

    enum class PageState {
        Loading,
        Ready,
        Error,
    }

    sealed interface PlaybackSource {
        val key: Long
        val entityId: Long
        val resumePositionMs: Long

        data class Online(
            override val key: Long,
            override val entityId: Long,
            override val resumePositionMs: Long,
            val url: String,
            val bearerToken: String,
            val countsWatchTime: Boolean,
        ) : PlaybackSource

        data class Offline(
            override val key: Long,
            override val entityId: Long,
            override val resumePositionMs: Long = 0,
            val videoHash: String,
        ) : PlaybackSource
    }

    data class Advertisement(
        val title: String?,
        val actionLink: String?,
        val actionImageHash: String?,
        val skipImageHash: String?,
        val isSkippable: Boolean,
        val remainingSkipSeconds: Int,
    )

    data class TrackOption(
        val id: String,
        val label: String,
        val groupId: String?,
        val trackIndex: Int?,
        val isSelected: Boolean,
    )

    enum class TrackType {
        Video,
        Text,
    }

    sealed interface DialogState {
        data object Premium : DialogState

        data object Quality : DialogState

        data object Subtitles : DialogState
    }

    enum class PlaybackErrorKind {
        BadHttpStatus,
        Network,
        Other,
    }

    sealed interface Action {
        data class InitializeOnline(val video: VideoUiModel) : Action

        data class InitializeOffline(val video: VideoUiModel) : Action

        data class InitializeVideoId(val videoId: Long) : Action

        data class InitializeChallenge(val videoId: Long) : Action

        data object BackClicked : Action

        data object ExitAppClicked : Action

        data object RetryClicked : Action

        data object NextClicked : Action

        data object SkipAdClicked : Action

        data object AdActionClicked : Action

        data object QualityClicked : Action

        data object SubtitlesClicked : Action

        data object PremiumBuyClicked : Action

        data object DialogDismissed : Action

        data object UserInteraction : Action

        data object HideControls : Action

        data object ScreenResumed : Action

        data object PlaybackBuffering : Action

        data object PlaybackReady : Action

        data object PlaybackEnded : Action

        data class PlaybackError(
            val kind: PlaybackErrorKind,
            val message: String?,
            val positionMs: Long,
        ) : Action

        data class PlaybackProgressChanged(
            val positionMs: Long,
            val durationMs: Long,
        ) : Action

        data class TracksChanged(
            val qualities: List<TrackOption>,
            val subtitles: List<TrackOption>,
        ) : Action

        data class TrackSelected(
            val type: TrackType,
            val option: TrackOption,
        ) : Action

        data class WatchTimeMeasured(
            val sourceKey: Long,
            val entityId: Long,
            val totalPlayTimeMs: Long,
        ) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object ExitApp : Effect

        data object NavigateToSubscription : Effect

        data class OpenAdLink(val link: String) : Effect

        data class ShowMessage(val message: UiText) : Effect

        data class ApplyTrackSelection(
            val type: TrackType,
            val groupId: String?,
            val trackIndex: Int?,
        ) : Effect
    }
}
