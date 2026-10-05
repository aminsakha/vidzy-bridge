package ir.vidzy.app.feature.player

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.domain.model.ClientMessageType

object PlayVideoContract {

    data class State(
        val pageState: PageState = PageState.Loading,
        val videoTitle: String = "",
        val posterHash: String? = null,
        val playbackSource: PlaybackSource? = null,
        val playlist: List<PlaylistEntry> = emptyList(),
        val currentPlaylistIndex: Int = -1,
        val isAd: Boolean = false,
        val advertisement: Advertisement? = null,
        val isUsingIranianIp: Boolean? = null,
        val controlsVisible: Boolean = false,
        val controllerInteractionKey: Long = 0,
        val showRetry: Boolean = false,
        val dialogState: DialogState? = null,
        val qualityOptions: List<TrackOption> = emptyList(),
        val canRequestNext: Boolean = false,
        val isRequestingNext: Boolean = false,
    ) {
        val isLoading: Boolean
            get() = pageState == PageState.Loading

        val playlistSources: List<PlaybackSource.Content>
            get() = playlist.map(PlaylistEntry::source)

        val currentPlaylistEntry: PlaylistEntry?
            get() = playlist.getOrNull(currentPlaylistIndex)
    }

    enum class PageState {
        Loading,
        Ready,
        Error,
    }

    sealed interface PlaybackSource {
        val key: Long
        val entityId: Long

        sealed interface Content : PlaybackSource {
            val resumePositionMs: Long
        }

        data class Online(
            override val key: Long,
            override val entityId: Long,
            override val resumePositionMs: Long,
            val url: String,
            val bearerToken: String,
        ) : Content

        data class Offline(
            override val key: Long,
            override val entityId: Long,
            override val resumePositionMs: Long = 0,
            val videoHash: String,
        ) : Content

        data class Ad(
            override val key: Long,
            override val entityId: Long,
            val url: String,
            val bearerToken: String,
        ) : PlaybackSource
    }

    data class PlaylistEntry(
        val video: VideoUiModel?,
        val source: PlaybackSource.Content,
    )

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

    sealed interface DialogState {
        data object Premium : DialogState

        data object Quality : DialogState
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

        data object RetryClicked : Action

        data object NextClicked : Action

        data object SkipAdClicked : Action

        data object AdActionClicked : Action

        data object QualityClicked : Action

        data object PremiumBuyClicked : Action

        data object DialogDismissed : Action

        data object UserInteraction : Action

        data object HideControls : Action

        data object ScreenResumed : Action

        data object PlaybackBuffering : Action

        data object PlaybackReady : Action

        data object PlaybackEnded : Action

        data class FirstFrameRendered(val sourceKey: Long) : Action

        data class PlaybackProgressChanged(
            val sourceKey: Long,
            val positionMs: Long,
            val durationMs: Long,
        ) : Action

        data class PlaybackError(
            val kind: PlaybackErrorKind,
            val httpStatusCode: Int?,
            val message: String?,
            val positionMs: Long,
        ) : Action

        data class AdvertisementProgressChanged(
            val positionMs: Long,
        ) : Action

        data class TracksChanged(val qualities: List<TrackOption>) : Action

        data class PlaylistItemChanged(val sourceKey: Long) : Action

        data class TrackSelected(val option: TrackOption) : Action

        data class WatchTimeFinalized(
            val entityId: Long,
            val watchDurationMs: Long,
            val playbackPositionMs: Long,
            val totalDurationMs: Long,
        ) : Action

        data class ReportClientMessage(
            val type: ClientMessageType,
            val metadata: Map<String, Any?>,
        ) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object NavigateToSubscription : Effect

        data class OpenAdLink(val link: String) : Effect

        data class ShowMessage(val message: UiText) : Effect

        data class ApplyQualitySelection(
            val groupId: String?,
            val trackIndex: Int?,
        ) : Effect
    }
}
