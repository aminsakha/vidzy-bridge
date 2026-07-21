package ir.vidzy.app.feature.player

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
    playlistSources: List<PlaybackSource>,
    currentPlaylistIndex: Int,
    playlistRevision: Long,
    isAd: Boolean,
    isUsageTimerLocked: Boolean,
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

    var appliedPlaylistKeys by remember(player) { mutableStateOf(emptyList<Long>()) }
    var adSourceApplied by remember(player) { mutableStateOf(false) }

    BindPlayerListeners(
        context = context,
        player = player,
        isAd = isAd,
        onAction = onAction,
    )

    DisposableEffect(lifecycleOwner, player) {
        var resumeAfterBackground = false
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> {
                        resumeAfterBackground = player.isPlaying
                        player.pause()
                    }
                    Lifecycle.Event.ON_RESUME -> {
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
        playlistRevision,
        currentPlaylistIndex,
        isAd,
    ) {
        if (activeSource == null) {
            player.clearMediaItems()
            appliedPlaylistKeys = emptyList()
            adSourceApplied = false
            return@LaunchedEffect
        }

        if (isAd) {
            player.setMediaSource(buildMediaSource(activeSource, downloadCache))
            if (activeSource.resumePositionMs > 0) player.seekTo(activeSource.resumePositionMs)
            player.prepare()
            adSourceApplied = true
            return@LaunchedEffect
        }

        val sources = playlistSources.ifEmpty { listOf(activeSource) }
        val sourceKeys = sources.map(PlaybackSource::key)
        val targetIndex = currentPlaylistIndex.coerceIn(0, sources.lastIndex)
        val canAppendAndAdvance =
            !adSourceApplied &&
                appliedPlaylistKeys.isNotEmpty() &&
                sourceKeys.size == appliedPlaylistKeys.size + 1 &&
                sourceKeys.dropLast(1) == appliedPlaylistKeys &&
                targetIndex == sourceKeys.lastIndex

        when {
            canAppendAndAdvance -> {
                player.addMediaSource(buildMediaSource(sources.last(), downloadCache))
                player.seekToNextMediaItem()
                if (activeSource.resumePositionMs > 0) player.seekTo(activeSource.resumePositionMs)
            }

            adSourceApplied || sourceKeys != appliedPlaylistKeys -> {
                player.setMediaSources(
                    sources.map { buildMediaSource(it, downloadCache) },
                    targetIndex,
                    activeSource.resumePositionMs,
                )
                player.prepare()
            }

            else -> Unit
        }

        appliedPlaylistKeys = sourceKeys
        adSourceApplied = false
    }

    PollAdvertisementProgress(
        player = player,
        isAd = isAd,
        onAction = onAction,
    )

    LaunchedEffect(isUsageTimerLocked, player) {
        if (isUsageTimerLocked) player.pause()
    }

    return player
}

private const val SEEK_INCREMENT_MS = 10_000L
