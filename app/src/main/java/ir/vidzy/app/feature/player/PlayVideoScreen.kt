package ir.vidzy.app.feature.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.*
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import coil3.compose.AsyncImage
import com.mrtdk.glass.GlassContainer
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.PlayVideoContract.Action
import ir.vidzy.app.feature.player.PlayVideoContract.Effect
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackErrorKind
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackSource
import ir.vidzy.app.feature.player.PlayVideoContract.State
import ir.vidzy.app.feature.player.PlayVideoContract.TrackOption
import ir.vidzy.app.feature.player.component.AdvertisementControls
import ir.vidzy.app.feature.player.component.PlayerBottomControls
import ir.vidzy.app.feature.player.component.PlayerDialogs
import ir.vidzy.app.feature.player.component.PlayerTopBar
import ir.vidzy.app.feature.player.component.UsageTimerLockOverlay
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.runtime.RuntimeConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.time.Duration.Companion.milliseconds

@OptIn(UnstableApi::class)
@Composable
fun PlayVideoScreenRoot(
    viewModel: PlayVideoViewModel,
    downloadCache: SimpleCache,
    isUsageTimerLocked: Boolean,
    onNavigateBack: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onOpenAdLink: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onExitApp: () -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction
    val player =
        rememberManagedPlayer(
            activeSource = state.playbackSource,
            playlistSources = state.playlistSources,
            currentPlaylistIndex = state.currentPlaylistIndex,
            playlistRevision = state.playlistRevision,
            isAd = state.isAd,
            downloadCache = downloadCache,
            onAction = onAction,
        )
    val currentPlayer by rememberUpdatedState(player)

    LaunchedEffect(isUsageTimerLocked, player) {
        if (isUsageTimerLocked) player.pause()
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateBack -> onNavigateBack()
            Effect.ExitApp -> onExitApp()
            Effect.NavigateToSubscription -> onNavigateToSubscription()
            is Effect.OpenAdLink -> onOpenAdLink(effect.link)
            is Effect.ShowMessage -> onShowMessage(effect.message.asString(context))
            is Effect.ApplyQualitySelection -> applyQualitySelection(currentPlayer, effect)
        }
    }

    LaunchedEffect(
        state.controlsVisible,
        state.controllerInteractionKey,
        state.isAd,
        state.playbackSource?.key,
    ) {
        if (state.controlsVisible && !state.isAd) {
            delay(CONTROLLER_TIMEOUT_MS.milliseconds)
            onAction(Action.HideControls)
        }
    }

    PlayVideoScreen(
        state = state,
        player = player,
        isUsageTimerLocked = isUsageTimerLocked,
        onAction = onAction,
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayVideoScreen(
    state: State,
    player: Player?,
    isUsageTimerLocked: Boolean,
    onAction: (Action) -> Unit,
) {
    val internetState =
        when {
            state.playbackSource is PlaybackSource.Offline ->
                stringResource(R.string.play_activity_offline)
            state.isUsingIranianIp == true -> stringResource(R.string.activity_play_half_price)
            state.isUsingIranianIp == false -> stringResource(R.string.activity_play_full_pirce)
            else -> ""
        }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color.Black)
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.MediaPlay -> {
                            player?.play()
                            onAction(Action.UserInteraction)
                            true
                        }
                        Key.MediaPause -> {
                            player?.pause()
                            onAction(Action.UserInteraction)
                            true
                        }
                        Key.MediaFastForward -> {
                            if (!state.isAd) player?.seekForward()
                            onAction(Action.UserInteraction)
                            true
                        }
                        Key.MediaRewind -> {
                            if (!state.isAd) player?.seekBack()
                            onAction(Action.UserInteraction)
                            true
                        }
                        Key.DirectionLeft,
                        Key.DirectionRight,
                        Key.DirectionUp,
                        Key.DirectionDown,
                        Key.DirectionCenter,
                        -> {
                            onAction(Action.UserInteraction)
                            false
                        }
                        else -> false
                    }
                }
                .focusable()
                .pointerInput(state.controlsVisible, state.isAd) {
                    detectTapGestures {
                        if (state.isAd || !state.controlsVisible) {
                            onAction(Action.UserInteraction)
                        } else {
                            onAction(Action.HideControls)
                        }
                    }
                },
    ) {
        GlassContainer(
            modifier = Modifier.fillMaxSize(),
            content = {
                if (player != null) {
                    ContentFrame(
                        player = player,
                        modifier = Modifier.fillMaxSize(),
                        surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                        contentScale = ContentScale.Fit,
                        keepContentOnReset = true,
                        shutter = {
                            PlayerPoster(
                                posterHash = state.posterHash,
                                modifier = Modifier.fillMaxSize(),
                            )
                        },
                    )
                } else {
                    PlayerPoster(
                        posterHash = state.posterHash,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            },
        ) {
            PlayerBottomControls(
                player = player,
                state = state,
                onAction = onAction,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        PlayerTopBar(
            title = state.videoTitle,
            internetState = internetState,
            visible = state.controlsVisible || state.isAd,
            onBackClick = { onAction(Action.BackClicked) },
        )

        state.advertisement?.let { advertisement ->
            AdvertisementControls(
                advertisement = advertisement,
                onSkipClick = { onAction(Action.SkipAdClicked) },
                onActionClick = { onAction(Action.AdActionClicked) },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 76.dp),
            )
        }

        if (state.showRetry) {
            IconButton(
                modifier = Modifier.align(Alignment.Center),
                onClick = { onAction(Action.RetryClicked) },
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.retry),
                    tint = Color.White,
                )
            }
        }

        if (state.isLoading) {
            VidzyLoadingIndicator(
                modifier = Modifier.align(Alignment.Center),
                isLoading = true,
                contained = true,
            )
        }

        PlayerDialogs(
            dialogState = state.dialogState,
            qualityOptions = state.qualityOptions,
            onDismiss = { onAction(Action.DialogDismissed) },
            onBuySubscription = { onAction(Action.PremiumBuyClicked) },
            onTrackSelected = { option -> onAction(Action.TrackSelected(option)) },
        )

        if (isUsageTimerLocked) {
            UsageTimerLockOverlay(onExitClick = { onAction(Action.ExitAppClicked) })
        }
    }
}

@Composable
private fun PlayerPoster(posterHash: String?, modifier: Modifier = Modifier) {
    if (posterHash.isNullOrBlank()) {
        Box(modifier = modifier.background(Color.Black))
    } else {
        AsyncImage(
            model = createImageUrl(posterHash),
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop,
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun rememberManagedPlayer(
    activeSource: PlaybackSource?,
    playlistSources: List<PlaybackSource>,
    currentPlaylistIndex: Int,
    playlistRevision: Long,
    isAd: Boolean,
    downloadCache: SimpleCache,
    onAction: (Action) -> Unit,
): ExoPlayer {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnAction by rememberUpdatedState(onAction)
    val currentIsAd by rememberUpdatedState(isAd)
    val player =
        remember(context) {
            ExoPlayer.Builder(context)
                .setSeekBackIncrementMs(SEEK_INCREMENT_MS)
                .setSeekForwardIncrementMs(SEEK_INCREMENT_MS)
                .build()
                .apply { playWhenReady = true }
        }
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
    var appliedPlaylistKeys by remember(player) { mutableStateOf(emptyList<Long>()) }
    var adSourceApplied by remember(player) { mutableStateOf(false) }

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
            delay(PLAYER_PROGRESS_INTERVAL_MS.milliseconds)
        }
    }

    return player
}

@OptIn(UnstableApi::class)
private fun buildMediaSource(
    source: PlaybackSource,
    downloadCache: SimpleCache,
): MediaSource =
    when (source) {
        is PlaybackSource.Online -> {
            val headers = mapOf("Authorization" to "Bearer ${source.bearerToken}")
            val dataSourceFactory =
                DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)
            val mediaItem =
                MediaItem.Builder()
                    .setMediaId(source.mediaId())
                    .setUri(source.url)
                    .build()
            HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
        }

        is PlaybackSource.Offline -> {
            val cacheDataSourceFactory =
                CacheDataSource.Factory()
                    .setCache(downloadCache)
                    .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
            val videoUrl = RuntimeConfig.env.videoBaseUrl + source.videoHash
            val mediaItem =
                MediaItem.Builder()
                    .setMediaId(source.mediaId())
                    .setUri(videoUrl)
                    .build()
            ProgressiveMediaSource.Factory(cacheDataSourceFactory).createMediaSource(mediaItem)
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
            onAction(Action.TracksChanged(qualities = createQualityOptions(context, player, tracks)))
        }
    }

@OptIn(UnstableApi::class)
private fun createQualityOptions(
    context: Context,
    player: Player,
    tracks: Tracks,
): List<TrackOption> {
    val parameters = player.trackSelectionParameters
    val hasVideoOverride =
        parameters.overrides.values.any { it.mediaTrackGroup.type == C.TRACK_TYPE_VIDEO }
    return buildList {
        add(
            TrackOption(
                id = AUTO_TRACK_ID,
                label = context.getString(R.string.player_quality_auto),
                groupId = null,
                trackIndex = null,
                isSelected = !hasVideoOverride,
            ),
        )
        tracks.groups
            .filter { it.type == C.TRACK_TYPE_VIDEO }
            .forEach { group ->
                for (trackIndex in 0 until group.length) {
                    if (!group.isTrackSupported(trackIndex)) continue
                    val format = group.getTrackFormat(trackIndex)
                    val label =
                        format.label?.takeIf { it.isNotBlank() }
                            ?: format.height.takeIf { it > 0 }?.let { "${it}p" }
                            ?: context.getString(R.string.player_quality_unknown)
                    add(
                        TrackOption(
                            id = "video:${group.mediaTrackGroup.id}:$trackIndex",
                            label = label,
                            groupId = group.mediaTrackGroup.id,
                            trackIndex = trackIndex,
                            isSelected = hasVideoOverride && group.isTrackSelected(trackIndex),
                        ),
                    )
                }
            }
    }.distinctBy { it.label }
        .sortedWith(
            compareBy<TrackOption> { it.id != AUTO_TRACK_ID }.thenByDescending {
                it.label.filter(Char::isDigit).toIntOrNull() ?: 0
            },
        )
}

@OptIn(UnstableApi::class)
private fun applyQualitySelection(player: ExoPlayer?, effect: Effect.ApplyQualitySelection) {
    player ?: return
    val builder =
        player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)

    if (effect.groupId != null && effect.trackIndex != null) {
        val mediaTrackGroup =
            player.currentTracks.groups
                .firstOrNull {
                    it.type == C.TRACK_TYPE_VIDEO && it.mediaTrackGroup.id == effect.groupId
                }
                ?.mediaTrackGroup
        if (mediaTrackGroup != null) {
            builder.setOverrideForType(
                TrackSelectionOverride(mediaTrackGroup, listOf(effect.trackIndex)),
            )
        }
    }

    player.trackSelectionParameters = builder.build()
}

private data class PlaybackIdentity(
    val sourceKey: Long,
    val entityId: Long,
    val countsWatchTime: Boolean,
    val isPlaylistItem: Boolean,
)

private fun PlaybackSource.mediaId(): String =
    when (this) {
        is PlaybackSource.Online ->
            "${if (countsWatchTime) MEDIA_TYPE_CONTENT else MEDIA_TYPE_AD}:$key:$entityId"
        is PlaybackSource.Offline -> "$MEDIA_TYPE_OFFLINE:$key:$entityId"
    }

private fun String.toPlaybackIdentity(): PlaybackIdentity? {
    val parts = split(':')
    if (parts.size != 3) return null
    val sourceKey = parts[1].toLongOrNull() ?: return null
    val entityId = parts[2].toLongOrNull() ?: return null
    return PlaybackIdentity(
        sourceKey = sourceKey,
        entityId = entityId,
        countsWatchTime = parts[0] == MEDIA_TYPE_CONTENT,
        isPlaylistItem = parts[0] != MEDIA_TYPE_AD,
    )
}

@OptIn(UnstableApi::class)
private fun AnalyticsListener.EventTime.playbackIdentity(): PlaybackIdentity? {
    if (windowIndex !in 0 until timeline.windowCount) return null
    val mediaItem = timeline.getWindow(windowIndex, Timeline.Window()).mediaItem
    return mediaItem.mediaId.toPlaybackIdentity()
}

@Preview(name = "Player", widthDp = 800, heightDp = 450, showBackground = true)
@Composable
private fun PlayVideoScreenPreview() {
    ProvideVidzyTheme {
        PlayVideoScreen(
            state =
                State(
                    pageState = PlayVideoContract.PageState.Ready,
                    videoTitle = "ماجراهای جنگل",
                    controlsVisible = true,
                    isUsingIranianIp = true,
                    canRequestNext = true,
                ),
            player = null,
            isUsageTimerLocked = false,
            onAction = {},
        )
    }
}

private const val CONTROLLER_TIMEOUT_MS = 3_000L
private const val PLAYER_PROGRESS_INTERVAL_MS = 1_000L
private const val SEEK_INCREMENT_MS = 10_000L
private const val AUTO_TRACK_ID = "auto"
private const val MEDIA_TYPE_CONTENT = "content"
private const val MEDIA_TYPE_AD = "ad"
private const val MEDIA_TYPE_OFFLINE = "offline"
