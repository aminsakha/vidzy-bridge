package ir.vidzy.app.feature.player.playercore

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.analytics.PlaybackStats
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import ir.vidzy.app.feature.player.PlayVideoContract.Action
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackErrorKind
import ir.vidzy.domain.model.ClientMessageType
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@OptIn(UnstableApi::class)
@Composable
internal fun BindPlayerListeners(
    context: Context,
    player: ExoPlayer,
    onAction: (Action) -> Unit,
) {
    val currentOnAction by rememberUpdatedState(onAction)
    val watchTimeReporter =
        remember(player) {
            WatchTimeReporter { entityId, watchDurationMs, playbackPositionMs, totalDurationMs ->
                currentOnAction(
                    Action.WatchTimeFinalized(
                        entityId = entityId,
                        watchDurationMs = watchDurationMs,
                        playbackPositionMs = playbackPositionMs,
                        totalDurationMs = totalDurationMs,
                    ),
                )
            }
        }
    val clientMessageReporter =
        remember(player) {
            PlaybackClientMessageReporter(context) { type, metadata ->
                currentOnAction(Action.ReportClientMessage(type, metadata))
            }
        }
    val playbackStatsListener =
        remember(player) {
            PlaybackStatsListener(true) { eventTime, playbackStats ->
                val identity =
                    eventTime
                        .playbackIdentity()
                        ?.takeIf(PlaybackIdentity::isPlaylistItem)
                        ?: return@PlaybackStatsListener
                val totalDurationMs =
                    if (eventTime.windowIndex in 0 until eventTime.timeline.windowCount) {
                        eventTime.timeline
                            .getWindow(eventTime.windowIndex, Timeline.Window())
                            .durationMs
                    } else {
                        C.TIME_UNSET
                    }
                watchTimeReporter.addPlaybackStats(
                    entityId = identity.entityId,
                    playbackStats = playbackStats,
                    playbackPositionMs =
                        playbackStats.mediaTimeHistory.lastOrNull()?.get(1) ?: C.TIME_UNSET,
                    totalDurationMs = totalDurationMs,
                )
                watchTimeReporter.report(identity.entityId)
                clientMessageReporter.reportStats(identity, playbackStats)
            }
        }
    val watchTimeFlushListener =
        remember(player) {
            object : AnalyticsListener {
                override fun onMediaItemTransition(
                    eventTime: AnalyticsListener.EventTime,
                    mediaItem: MediaItem?,
                    reason: Int,
                ) {
                    mediaItem
                        ?.mediaId
                        ?.toPlaybackIdentity()
                        ?.let(watchTimeReporter::onMediaItemTransition)
                }

                override fun onEvents(player: Player, events: AnalyticsListener.Events) {
                    watchTimeReporter.reportPendingTransitions()
                    if (events.contains(AnalyticsListener.EVENT_PLAYER_RELEASED)) {
                        watchTimeReporter.reportActiveItem()
                    }
                }
            }
        }

    DisposableEffect(player) {
        val listener =
            createPlayerListener(
                context = context,
                player = player,
                clientMessageReporter = clientMessageReporter,
                onAction = { currentOnAction(it) },
            )
        player.addListener(listener)
        player.addAnalyticsListener(playbackStatsListener)
        player.addAnalyticsListener(watchTimeFlushListener)

        onDispose {
            flushActiveItemStats(
                player = player,
                playbackStatsListener = playbackStatsListener,
                watchTimeReporter = watchTimeReporter,
                clientMessageReporter = clientMessageReporter,
            )
            player.removeListener(listener)
            player.removeAnalyticsListener(playbackStatsListener)
            player.removeAnalyticsListener(watchTimeFlushListener)
            clientMessageReporter.clear()
            player.release()
        }
    }
}

@Composable
internal fun PollPlaybackProgress(
    player: ExoPlayer,
    isAd: Boolean,
    onAction: (Action) -> Unit,
) {
    val currentOnAction by rememberUpdatedState(onAction)

    LaunchedEffect(player, isAd) {
        while (isActive) {
            if (player.isPlaying) {
                if (isAd) {
                    currentOnAction(Action.AdvertisementProgressChanged(player.currentPosition))
                } else {
                    player.currentMediaItem?.mediaId?.toPlaybackIdentity()
                        ?.takeIf { it.isPlaylistItem }
                        ?.let { identity ->
                            currentOnAction(
                                Action.PlaybackProgressChanged(identity.sourceKey, player.currentPosition, player.duration)
                            )
                        }
                }
            }
            delay(1_000L.milliseconds)
        }
    }
}

@OptIn(UnstableApi::class)
private fun createPlayerListener(
    context: Context,
    player: ExoPlayer,
    clientMessageReporter: PlaybackClientMessageReporter,
    onAction: (Action) -> Unit,
): Player.Listener =
    object : Player.Listener {
        override fun onRenderedFirstFrame() {
            player.currentMediaItem?.mediaId?.toPlaybackIdentity()
                ?.takeIf { it.isPlaylistItem }
                ?.let { onAction(Action.FirstFrameRendered(it.sourceKey)) }
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int,
        ) {
            val identity = oldPosition.mediaItem?.mediaId?.toPlaybackIdentity() ?: return
            if (!identity.isPlaylistItem || oldPosition.mediaItemIndex !in 0 until player.currentTimeline.windowCount) return
            val durationMs = player.currentTimeline.getWindow(oldPosition.mediaItemIndex, Timeline.Window()).durationMs
            onAction(Action.PlaybackProgressChanged(identity.sourceKey, oldPosition.positionMs, durationMs))
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> onAction(Action.PlaybackBuffering)
                Player.STATE_READY -> onAction(Action.PlaybackReady)
                Player.STATE_ENDED -> {
                    player.currentMediaItem?.mediaId?.toPlaybackIdentity()
                        ?.takeIf { it.isPlaylistItem }
                        ?.let { identity ->
                            onAction(Action.PlaybackProgressChanged(identity.sourceKey, player.currentPosition, player.duration))
                        }
                    // Final-session callbacks or disposal report these cumulative stats once.
                    onAction(Action.PlaybackEnded)
                }
                Player.STATE_IDLE -> Unit
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val identity = mediaItem?.mediaId?.toPlaybackIdentity() ?: return
            if (!identity.isPlaylistItem) return
            clientMessageReporter.onMediaItemTransition(identity)
            onAction(
                Action.PlaylistItemChanged(
                    sourceKey = identity.sourceKey,
                ),
            )
        }

        override fun onPlayerError(error: PlaybackException) {
            clientMessageReporter.reportError(player, error)
            val kind =
                when (error.errorCode) {
                    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
                        PlaybackErrorKind.BadHttpStatus

                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
                        ->
                        PlaybackErrorKind.Network

                    else -> PlaybackErrorKind.Other
                }
            onAction(
                Action.PlaybackError(
                    kind = kind,
                    httpStatusCode = error.httpStatusCode(),
                    message = error.message,
                    positionMs = player.currentPosition,
                ),
            )
        }

        override fun onTracksChanged(tracks: Tracks) {
            onAction(
                Action.TracksChanged(
                    qualities = createQualityOptions(
                        context,
                        player,
                        tracks
                    )
                )
            )
        }
    }

@OptIn(UnstableApi::class)
private fun flushActiveItemStats(
    player: ExoPlayer,
    playbackStatsListener: PlaybackStatsListener,
    watchTimeReporter: WatchTimeReporter,
    clientMessageReporter: PlaybackClientMessageReporter,
) {
    val identity =
        player.currentMediaItem
            ?.mediaId
            ?.toPlaybackIdentity()
            ?.takeIf(PlaybackIdentity::isPlaylistItem)
            ?: return
    val playbackStats = playbackStatsListener.playbackStats ?: return
    val positionMs = player.currentPosition
    val durationMs = player.duration.valueOrNull() ?: C.TIME_UNSET

    watchTimeReporter.addPlaybackStats(
        entityId = identity.entityId,
        playbackStats = playbackStats,
        playbackPositionMs = positionMs,
        totalDurationMs = durationMs,
    )
    watchTimeReporter.report(identity.entityId)
    clientMessageReporter.reportStats(identity, playbackStats)
}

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

@OptIn(UnstableApi::class)
private class PlaybackClientMessageReporter(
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

private class WatchTimeReporter(
    private val onWatchTimeReady: (
        entityId: Long,
        watchDurationMs: Long,
        playbackPositionMs: Long,
        totalDurationMs: Long,
    ) -> Unit,
) {
    private val playbackStatsByEntityId = mutableMapOf<Long, PlaybackStats>()
    private val playbackProgressByEntityId = mutableMapOf<Long, PlaybackProgress>()
    private val pendingTransitionEntityIds = linkedSetOf<Long>()
    private var activeEntityId: Long? = null

    @OptIn(UnstableApi::class)
    fun addPlaybackStats(
        entityId: Long,
        playbackStats: PlaybackStats,
        playbackPositionMs: Long,
        totalDurationMs: Long,
    ) {
        playbackStatsByEntityId[entityId] =
            playbackStatsByEntityId[entityId]?.let { previousStats ->
                PlaybackStats.merge(previousStats, playbackStats)
            } ?: playbackStats
        playbackProgressByEntityId[entityId] =
            PlaybackProgress(
                playbackPositionMs = playbackPositionMs,
                totalDurationMs = totalDurationMs,
            )
    }

    fun onMediaItemTransition(identity: PlaybackIdentity) {
        if (!identity.isPlaylistItem) return
        activeEntityId
            ?.takeIf { it != identity.entityId }
            ?.let(pendingTransitionEntityIds::add)
        activeEntityId = identity.entityId
    }

    fun reportPendingTransitions() {
        pendingTransitionEntityIds.toList().forEach(::report)
        pendingTransitionEntityIds.clear()
    }

    fun reportActiveItem() {
        reportPendingTransitions()
        activeEntityId?.let(::report)
        activeEntityId = null
    }

    @OptIn(UnstableApi::class)
    fun report(entityId: Long) {
        val watchDurationMs =
            playbackStatsByEntityId.remove(entityId)?.totalPlayTimeMs ?: return
        val progress = playbackProgressByEntityId.remove(entityId) ?: return
        if (watchDurationMs > 0) {
            onWatchTimeReady(
                entityId,
                watchDurationMs,
                progress.playbackPositionMs,
                progress.totalDurationMs,
            )
        }
    }

    private data class PlaybackProgress(
        val playbackPositionMs: Long,
        val totalDurationMs: Long,
    )
}
