package ir.vidzy.app.feature.player.playercore

import android.os.Handler
import androidx.annotation.OptIn
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import ir.vidzy.domain.util.INetworkWarningMonitor

@OptIn(UnstableApi::class)
internal class PlaybackNetworkListener(
    private val player: ExoPlayer,
    private val monitor: INetworkWarningMonitor,
) : AnalyticsListener {
    private val handler = Handler(player.applicationLooper)
    private var bufferingWarning: Runnable? = null
    private var bandwidthMediaId: String? = null
    private var estimatedBandwidth = 0L

    override fun onEvents(player: Player, events: AnalyticsListener.Events) {
        if (events.contains(AnalyticsListener.EVENT_MEDIA_ITEM_TRANSITION)) cancelBufferingWarning()
        if (events.containsAny(
            AnalyticsListener.EVENT_PLAYBACK_STATE_CHANGED,
            AnalyticsListener.EVENT_MEDIA_ITEM_TRANSITION,
            AnalyticsListener.EVENT_PLAY_WHEN_READY_CHANGED,
            AnalyticsListener.EVENT_IS_LOADING_CHANGED,
            AnalyticsListener.EVENT_TRACKS_CHANGED,
            AnalyticsListener.EVENT_DOWNSTREAM_FORMAT_CHANGED,
            AnalyticsListener.EVENT_POSITION_DISCONTINUITY,
        )) evaluate()
    }

    override fun onBandwidthEstimate(
        eventTime: AnalyticsListener.EventTime,
        totalLoadTimeMs: Int,
        totalBytesLoaded: Long,
        bitrateEstimate: Long,
    ) {
        val mediaId = player.currentMediaItem?.mediaId ?: return
        if (eventTime.mediaPeriodId?.isAd == true || eventTime.windowIndex != eventTime.currentWindowIndex ||
            mediaId.toPlaybackIdentity()?.isPlaylistItem != true
        ) return

        bandwidthMediaId = mediaId
        estimatedBandwidth = if (totalLoadTimeMs > 0 && totalBytesLoaded > 0 && bitrateEstimate > 0) {
            bitrateEstimate
        } else {
            0L
        }
        evaluate()
    }

    private fun evaluate() {
        val currentVideoBitrate = player.videoFormat?.bitrate ?: 0
        if (
            bandwidthMediaId == player.currentMediaItem?.mediaId &&
                player.playWhenReady && player.playbackState == Player.STATE_BUFFERING &&
                !player.isPlayingAd && estimatedBandwidth > 0 && currentVideoBitrate > 0 &&
                estimatedBandwidth < currentVideoBitrate
        ) monitor.reportWeakPlayback()

        if (!isBufferingAndLoadingContent()) {
            cancelBufferingWarning()
        } else if (bufferingWarning == null) {
            // Keep the reference after firing so the same stall only schedules once.
            bufferingWarning = Runnable {
                if (isBufferingAndLoadingContent()) monitor.reportWeakPlayback()
            }.also { handler.postDelayed(it, 10_000L) }
        }
    }

    fun cancelBufferingWarning() {
        bufferingWarning?.let(handler::removeCallbacks)
        bufferingWarning = null
    }

    private fun isBufferingAndLoadingContent(): Boolean =
        player.playWhenReady && player.playbackState == Player.STATE_BUFFERING &&
            player.isLoading && !player.isPlayingAd &&
            player.currentMediaItem?.mediaId?.toPlaybackIdentity()?.isPlaylistItem == true
}

internal fun Int.isPlaybackNetworkError() =
    this == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
        this == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT
