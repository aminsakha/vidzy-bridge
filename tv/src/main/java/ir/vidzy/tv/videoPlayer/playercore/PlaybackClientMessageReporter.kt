package ir.vidzy.tv.videoPlayer.playercore

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStats
import ir.vidzy.domain.model.ClientMessageType

@OptIn(UnstableApi::class)
internal class PlaybackClientMessageReporter(
    private val context: Context,
    private val onReport: (ClientMessageType, Map<String, Any?>) -> Unit,
) {
    private val sessionRegistry = PlaybackTelemetrySessionRegistry()

    fun onMediaItemTransition(identity: PlaybackIdentity) {
        sessionRegistry.sessionFor(identity)
    }

    fun reportStats(identity: PlaybackIdentity, playbackStats: PlaybackStats) {
        val session = sessionRegistry.finalizeStats(identity) ?: return

        val videoFormat =
            playbackStats.videoFormatHistory
                .asReversed()
                .firstNotNullOfOrNull { it.format }
        val metadata =
            linkedMapOf<String, Any?>(
                "entity_id" to identity.entityId,
                "session_id" to session.id,
                "total_play_time_ms" to playbackStats.totalPlayTimeMs,
                "abandoned_before_ready" to (playbackStats.abandonedBeforeReadyCount > 0),
                "mean_join_time_ms" to playbackStats.meanJoinTimeMs.valueOrNull(),
                "wait_time_ratio" to playbackStats.waitTimeRatio.valueOrNull(),
                "total_rebuffer_count" to playbackStats.totalRebufferCount,
                "total_rebuffer_time_ms" to playbackStats.totalRebufferTimeMs,
                "total_seek_count" to playbackStats.totalSeekCount,
                "total_audio_underruns" to playbackStats.totalAudioUnderruns,
                "mean_bandwidth_bps" to playbackStats.meanBandwidth.valueOrNull(),
                "fatal_error_count" to playbackStats.fatalErrorCount,
                "non_fatal_error_count" to playbackStats.nonFatalErrorCount,
                "total_join_time_ms" to playbackStats.totalJoinTimeMs.valueOrNull(),
                "total_paused_time_ms" to playbackStats.totalPausedTimeMs,
                "total_seek_time_ms" to playbackStats.totalSeekTimeMs,
                "total_pause_count" to playbackStats.totalPauseCount,
                "total_dropped_frames" to playbackStats.totalDroppedFrames,
                "mean_video_format_height" to
                        playbackStats.meanVideoFormatHeight.valueOrNull(),
                "mean_video_format_bitrate" to
                        playbackStats.meanVideoFormatBitrate.valueOrNull(),
            )
        metadata.putVideoFormat(videoFormat)
        onReport(ClientMessageType.PlaybackStats, metadata)
    }

    fun reportError(player: ExoPlayer, error: PlaybackException) {
        val identity =
            player.currentMediaItem
                ?.mediaId
                ?.toPlaybackIdentity()
                ?.takeIf(PlaybackIdentity::isPlaylistItem)
                ?: return
        val session = sessionRegistry.registerError(identity, error) ?: return
        val exoError = error as? ExoPlaybackException
        val rendererFormat =
            exoError
                ?.rendererFormat
                ?.takeIf { exoError.type == ExoPlaybackException.TYPE_RENDERER }
        val videoFormat = rendererFormat?.takeIf(Format::isVideo) ?: player.videoFormat
        val metadata =
            linkedMapOf<String, Any?>(
                "entity_id" to identity.entityId,
                "session_id" to session.id,
                "error_code" to error.errorCode,
                "error_code_name" to error.errorCodeName,
                "message" to error.message,
                "cause_type" to error.cause?.javaClass?.name,
                "cause_message" to error.cause?.message,
                "type" to exoError?.type,
                "renderer_name" to
                        exoError
                            ?.rendererName
                            ?.takeIf { exoError.type == ExoPlaybackException.TYPE_RENDERER },
                "renderer_format" to rendererFormat?.toString(),
                "renderer_format_support" to
                        exoError
                            ?.rendererFormatSupport
                            ?.takeIf { exoError.type == ExoPlaybackException.TYPE_RENDERER },
                "playback_position_ms" to player.currentPosition,
                "duration_ms" to player.duration.valueOrNull(),
                "http_status_code" to error.httpStatusCode(),
                "network_type" to context.currentNetworkType(),
            )
        metadata.putVideoFormat(videoFormat)
        onReport(ClientMessageType.PlaybackError, metadata)
    }

    fun clear() {
        sessionRegistry.clear()
    }
}

@OptIn(UnstableApi::class)
private fun MutableMap<String, Any?>.putVideoFormat(format: Format?) {
    if (format == null) return
    put("video_width", format.width.valueOrNull())
    put("video_height", format.height.valueOrNull())
    put("video_bitrate", format.bitrate.valueOrNull())
    put("video_codecs", format.codecs)
    put("video_sample_mime_type", format.sampleMimeType)
    put("video_container_mime_type", format.containerMimeType)
    put("video_frame_rate", format.frameRate.valueOrNull())
}

private fun Format.isVideo(): Boolean =
    sampleMimeType?.startsWith("video/") == true ||
            width != Format.NO_VALUE ||
            height != Format.NO_VALUE

private fun PlaybackException.httpStatusCode(): Int? {
    var throwable: Throwable? = this
    while (throwable != null) {
        if (throwable is HttpDataSource.InvalidResponseCodeException) {
            return throwable.responseCode
        }
        throwable = throwable.cause
    }
    return null
}

private fun Long.valueOrNull(): Long? = takeUnless { it == C.TIME_UNSET }

private fun Int.valueOrNull(): Int? = takeUnless { it == Format.NO_VALUE }

private fun Float.valueOrNull(): Float? =
    takeIf { it.isFinite() && it != Format.NO_VALUE.toFloat() }

@Suppress("DEPRECATION")
private fun Context.currentNetworkType(): String? {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
    val capabilities =
        connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork) ?: return null
    return when {
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "bluetooth"
        else -> "other"
    }
}
