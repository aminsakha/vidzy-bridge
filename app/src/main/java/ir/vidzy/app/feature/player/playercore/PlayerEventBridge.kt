package ir.vidzy.app.feature.player.playercore

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.analytics.PlaybackStats
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import ir.vidzy.app.feature.player.PlayVideoContract.Action
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackErrorKind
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
            WatchTimeReporter { entityId, totalPlayTimeMs ->
                currentOnAction(
                    Action.WatchTimeFinalized(
                        entityId = entityId,
                        totalPlayTimeMs = totalPlayTimeMs,
                    ),
                )
            }
        }
    val playbackStatsListener =
        remember(player) {
            PlaybackStatsListener(false) { eventTime, playbackStats ->
                eventTime.playbackIdentity()?.takeIf(PlaybackIdentity::isPlaylistItem)?.let {
                    watchTimeReporter.addPlaybackStats(it.entityId, playbackStats)
                }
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
                onAction = { currentOnAction(it) },
            )
        player.addListener(listener)
        player.addAnalyticsListener(playbackStatsListener)
        player.addAnalyticsListener(watchTimeFlushListener)

        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }
}

@Composable
internal fun PollAdvertisementProgress(
    player: ExoPlayer,
    isAd: Boolean,
    onAction: (Action) -> Unit,
) {
    val currentOnAction by rememberUpdatedState(onAction)

    LaunchedEffect(player, isAd) {
        if (!isAd) return@LaunchedEffect
        while (isActive) {
            if (player.isPlaying) {
                currentOnAction(
                    Action.AdvertisementProgressChanged(
                        positionMs = player.currentPosition,
                    ),
                )
            }
            delay(1_000L.milliseconds)
        }
    }
}

private fun createPlayerListener(
    context: Context,
    player: ExoPlayer,
    onAction: (Action) -> Unit,
): Player.Listener =
    object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> onAction(Action.PlaybackBuffering)
                Player.STATE_READY -> onAction(Action.PlaybackReady)
                Player.STATE_ENDED -> onAction(Action.PlaybackEnded)
                Player.STATE_IDLE -> Unit
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val identity = mediaItem?.mediaId?.toPlaybackIdentity() ?: return
            if (!identity.isPlaylistItem) return
            onAction(
                Action.PlaylistItemChanged(
                    sourceKey = identity.sourceKey,
                    shouldCreatePlayEvent =
                        reason != Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED,
                ),
            )
        }

        override fun onPlayerError(error: PlaybackException) {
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

private class WatchTimeReporter(
    private val onWatchTimeReady: (entityId: Long, totalPlayTimeMs: Long) -> Unit,
) {
    private val playbackStatsByEntityId = mutableMapOf<Long, PlaybackStats>()
    private val pendingTransitionEntityIds = linkedSetOf<Long>()
    private var activeEntityId: Long? = null

    @OptIn(UnstableApi::class)
    fun addPlaybackStats(entityId: Long, playbackStats: PlaybackStats) {
        playbackStatsByEntityId[entityId] =
            playbackStatsByEntityId[entityId]?.let { previousStats ->
                PlaybackStats.merge(previousStats, playbackStats)
            } ?: playbackStats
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
    private fun report(entityId: Long) {
        val totalPlayTimeMs =
            playbackStatsByEntityId.remove(entityId)?.totalPlayTimeMs ?: return
        if (totalPlayTimeMs > 0) onWatchTimeReady(entityId, totalPlayTimeMs)
    }
}
