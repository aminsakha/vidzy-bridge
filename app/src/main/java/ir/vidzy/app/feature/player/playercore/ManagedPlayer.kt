package ir.vidzy.app.feature.player.playercore

import android.os.Build
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import ir.vidzy.app.feature.player.PlayVideoContract.Action
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackSource

@OptIn(UnstableApi::class)
@Composable
internal fun rememberManagedPlayer(
    activeSource: PlaybackSource?,
    playlistSources: List<PlaybackSource.Content>,
    currentPlaylistIndex: Int,
    isAd: Boolean,
    downloadCache: SimpleCache,
    onAction: (Action) -> Unit,
): ExoPlayer {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player =
        remember(context) {
            ExoPlayer.Builder(context)
                .setSeekBackIncrementMs(SEEK_INCREMENT_MS)
                .setSeekForwardIncrementMs(SEEK_INCREMENT_MS)
                .build()
                .apply { playWhenReady = true }
        }

    BindPlayerListeners(
        context = context,
        player = player,
        onAction = onAction,
    )

    DisposableEffect(lifecycleOwner, player) {
        var resumeAfterBackground = false
        val useStartStopLifecycle = Build.VERSION.SDK_INT > Build.VERSION_CODES.M
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> if (!useStartStopLifecycle) {
                        resumeAfterBackground = player.isPlaying
                        player.pause()
                    }
                    Lifecycle.Event.ON_RESUME -> if (!useStartStopLifecycle) {
                        if (resumeAfterBackground) player.play()
                        resumeAfterBackground = false
                    }
                    Lifecycle.Event.ON_STOP -> if (useStartStopLifecycle) {
                        resumeAfterBackground = player.isPlaying
                        player.pause()
                    }
                    Lifecycle.Event.ON_START -> if (useStartStopLifecycle) {
                        if (resumeAfterBackground) player.play()
                        resumeAfterBackground = false
                    }
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(
        player,
        activeSource?.key,
        playlistSources,
        currentPlaylistIndex,
    ) {
        if (activeSource == null) {
            player.clearMediaItems()
            return@LaunchedEffect
        }

        if (activeSource is PlaybackSource.Ad) {
            player.setMediaSource(buildAdMediaSource(activeSource), true)
            player.prepare()
            return@LaunchedEffect
        }

        if (activeSource !is PlaybackSource.Content) return@LaunchedEffect

        val sources = playlistSources.ifEmpty { listOf(activeSource) }
        val targetIndex = currentPlaylistIndex.coerceIn(0, sources.lastIndex)
        val playlistMatches =
            player.mediaItemCount == sources.size &&
                sources.indices.all { index ->
                    player.getMediaItemAt(index).mediaId == sources[index].mediaId()
                }
        val targetSource = sources[targetIndex]

        if (!playlistMatches) {
            player.setMediaSources(
                sources.map { buildContentMediaSource(it, downloadCache) },
                targetIndex,
                targetSource.resumePositionMs,
            )
            player.prepare()
        } else if (player.currentMediaItemIndex != targetIndex) {
            player.seekTo(targetIndex, targetSource.resumePositionMs)
        }
    }

    PollAdvertisementProgress(
        player = player,
        isAd = isAd,
        onAction = onAction,
    )

    return player
}

private const val SEEK_INCREMENT_MS = 10_000L
