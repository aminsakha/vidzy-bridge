package ir.vidzy.app.feature.player.playercore

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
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
    isAd: Boolean,
    onAction: (Action) -> Unit,
) {
    val currentOnAction by rememberUpdatedState(onAction)
    val currentIsAd by rememberUpdatedState(isAd)
    val playbackStatsListener =
        remember(player) {
            PlaybackStatsListener(false) { eventTime, playbackStats ->
                if (currentIsAd) return@PlaybackStatsListener
                eventTime.playbackIdentity()?.takeIf(PlaybackIdentity::countsWatchTime)?.let {
                    currentOnAction(
                        Action.WatchTimeMeasured(
                            entityId = it.entityId,
                            totalPlayTimeMs = playbackStats.totalPlayTimeMs,
                        ),
                    )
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