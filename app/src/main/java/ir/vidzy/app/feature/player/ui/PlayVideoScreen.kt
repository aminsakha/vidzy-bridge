package ir.vidzy.app.feature.player.ui

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.compose.ContentFrame
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.progress.VidzyLoadingIndicator
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.R
import ir.vidzy.app.feature.player.ui.PlayVideoContract.Action
import ir.vidzy.app.feature.player.ui.PlayVideoContract.Effect
import ir.vidzy.app.feature.player.ui.PlayVideoContract.PlaybackErrorKind
import ir.vidzy.app.feature.player.ui.PlayVideoContract.PlaybackSource
import ir.vidzy.app.feature.player.ui.PlayVideoContract.State
import ir.vidzy.app.feature.player.ui.PlayVideoContract.TrackOption
import ir.vidzy.app.feature.player.ui.PlayVideoContract.TrackType
import ir.vidzy.app.feature.player.ui.component.AdvertisementControls
import ir.vidzy.app.feature.player.ui.component.PlayerBottomControls
import ir.vidzy.app.feature.player.ui.component.PlayerDialogs
import ir.vidzy.app.feature.player.ui.component.PlayerTopBar
import ir.vidzy.app.feature.player.ui.component.UsageTimerLockOverlay
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.domain.runtime.RuntimeConfig
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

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
            source = state.playbackSource,
            downloadCache = downloadCache,
            onAction = onAction,
        )
    val currentPlayer by rememberUpdatedState(player)

    LaunchedEffect(isUsageTimerLocked, player) {
        if (isUsageTimerLocked) player?.pause()
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateBack -> onNavigateBack()
            Effect.ExitApp -> onExitApp()
            Effect.NavigateToSubscription -> onNavigateToSubscription()
            is Effect.OpenAdLink -> onOpenAdLink(effect.link)
            is Effect.ShowMessage -> onShowMessage(effect.message.asString(context))
            is Effect.ApplyTrackSelection -> applyTrackSelection(currentPlayer, effect)
        }
    }

    LaunchedEffect(
        state.controlsVisible,
        state.controllerInteractionKey,
        state.isAd,
        state.playbackSource?.key,
    ) {
        if (state.controlsVisible && !state.isAd) {
            delay(CONTROLLER_TIMEOUT_MS)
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
                            player?.seekForward()
                            onAction(Action.UserInteraction)
                            true
                        }
                        Key.MediaRewind -> {
                            player?.seekBack()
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
        if (player != null) {
            ContentFrame(
                player = player,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                keepContentOnReset = true,
                shutter = {
                    PlayerPoster(
                        posterHash = state.posterHash,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
            )
            SubtitleOverlay(player = player)
        } else {
            PlayerPoster(
                posterHash = state.posterHash,
                modifier = Modifier.fillMaxSize(),
            )
        }

        PlayerTopBar(
            title = state.videoTitle,
            internetState = internetState,
            visible = state.controlsVisible || state.isAd,
            onBackClick = { onAction(Action.BackClicked) },
        )

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            PlayerBottomControls(player = player, state = state, onAction = onAction)
        }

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
                indicatorColor = Color.White,
            )
        }

        PlayerDialogs(
            dialogState = state.dialogState,
            qualityOptions = state.qualityOptions,
            subtitleOptions = state.subtitleOptions,
            onDismiss = { onAction(Action.DialogDismissed) },
            onBuySubscription = { onAction(Action.PremiumBuyClicked) },
            onTrackSelected = { type, option ->
                onAction(Action.TrackSelected(type = type, option = option))
            },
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

@Composable
private fun SubtitleOverlay(player: Player) {
    var subtitleText by remember(player) { mutableStateOf("") }

    DisposableEffect(player) {
        val listener =
            object : Player.Listener {
                override fun onCues(cueGroup: CueGroup) {
                    subtitleText =
                        cueGroup.cues.mapNotNull { it.text?.toString() }.joinToString("\n")
                }
            }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    if (subtitleText.isNotBlank()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 92.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text(
                text = subtitleText,
                modifier =
                    Modifier
                        .clip(
                            RoundedCornerShape(
                                dimensionResource(R.dimen.corner_radius_normal),
                            ),
                        )
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                color = Color.White,
                style = VidzyTheme.typography.paragraphLarge.copy(
                    textDirection = TextDirection.ContentOrRtl,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun rememberManagedPlayer(
    source: PlaybackSource?,
    downloadCache: SimpleCache,
    onAction: (Action) -> Unit,
): ExoPlayer? {
    if (source == null) return null

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val player =
        remember(source.key) {
            val trackSelector = DefaultTrackSelector(context)
            ExoPlayer.Builder(context).setTrackSelector(trackSelector).build().apply {
                playWhenReady = true
            }
        }
    val playbackStatsListener =
        remember(source.key) {
            if ((source is PlaybackSource.Online) && source.countsWatchTime) {
                PlaybackStatsListener(false, null)
            } else {
                null
            }
        }

    DisposableEffect(player, source.key) {
        val listener = createPlayerListener(context = context, player = player, onAction = onAction)
        player.addListener(listener)
        playbackStatsListener?.let(player::addAnalyticsListener)

        onDispose {
            if ((source is PlaybackSource.Online) && source.countsWatchTime) {
                val playTimeMs = playbackStatsListener?.combinedPlaybackStats?.totalPlayTimeMs ?: 0
                onAction(
                    Action.WatchTimeMeasured(
                        sourceKey = source.key,
                        entityId = source.entityId,
                        totalPlayTimeMs = playTimeMs,
                    ),
                )
            }
            playbackStatsListener?.let(player::removeAnalyticsListener)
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

    LaunchedEffect(player, source.key) {
        val mediaSource =
            when (source) {
                is PlaybackSource.Online -> {
                    val headers =
                        mapOf("Authorization" to "Bearer ${source.bearerToken}")
                    val dataSourceFactory =
                        DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)
                    HlsMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(source.url))
                }
                is PlaybackSource.Offline -> {
                    val cacheDataSourceFactory =
                        CacheDataSource.Factory()
                            .setCache(downloadCache)
                            .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                    val videoUrl = RuntimeConfig.env.videoBaseUrl + source.videoHash
                    ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(videoUrl))
                }
            }

        player.setMediaSource(mediaSource)
        if (source.resumePositionMs > 0) player.seekTo(source.resumePositionMs)
        player.prepare()
    }

    LaunchedEffect(player) {
        while (isActive) {
            if (player.isPlaying) {
                onAction(
                    Action.PlaybackProgressChanged(
                        positionMs = player.currentPosition,
                        durationMs = player.duration.takeIf { it > 0 } ?: 0,
                    ),
                )
            }
            delay(PLAYER_PROGRESS_INTERVAL_MS)
        }
    }

    return player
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
            val (qualities, subtitles) = createTrackOptions(context, player, tracks)
            onAction(Action.TracksChanged(qualities = qualities, subtitles = subtitles))
        }
    }

@OptIn(UnstableApi::class)
private fun createTrackOptions(
    context: Context,
    player: Player,
    tracks: Tracks,
): Pair<List<TrackOption>, List<TrackOption>> {
    val parameters = player.trackSelectionParameters
    val hasVideoOverride =
        parameters.overrides.values.any { it.mediaTrackGroup.type == C.TRACK_TYPE_VIDEO }
    val qualityOptions =
        buildList {
            add(
                TrackOption(
                    id = AUTO_TRACK_ID,
                    label = context.getString(R.string.player_quality_auto),
                    groupId = null,
                    trackIndex = null,
                    isSelected = !hasVideoOverride,
                )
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
                            )
                        )
                    }
                }
        }.distinctBy { it.label }
            .sortedWith(
                compareBy<TrackOption> { it.id != AUTO_TRACK_ID }.thenByDescending {
                    it.label.filter(Char::isDigit).toIntOrNull() ?: 0
                },
            )

    val textDisabled = parameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
    val hasSelectedText =
        tracks.groups
            .filter { it.type == C.TRACK_TYPE_TEXT }
            .any { group -> (0 until group.length).any(group::isTrackSelected) }
    val subtitleOptions =
        buildList {
            add(
                TrackOption(
                    id = SUBTITLE_OFF_TRACK_ID,
                    label = context.getString(R.string.player_subtitles_off),
                    groupId = null,
                    trackIndex = null,
                    isSelected = textDisabled || !hasSelectedText,
                )
            )
            tracks.groups
                .filter { it.type == C.TRACK_TYPE_TEXT }
                .forEach { group ->
                    for (trackIndex in 0 until group.length) {
                        if (!group.isTrackSupported(trackIndex)) continue
                        val format = group.getTrackFormat(trackIndex)
                        val label =
                            format.label?.takeIf { it.isNotBlank() }
                                ?: format.language?.let(::languageDisplayName)
                                ?: context.getString(R.string.player_subtitles_unknown)
                        add(
                            TrackOption(
                                id = "text:${group.mediaTrackGroup.id}:$trackIndex",
                                label = label,
                                groupId = group.mediaTrackGroup.id,
                                trackIndex = trackIndex,
                                isSelected = !textDisabled && group.isTrackSelected(trackIndex),
                            )
                        )
                    }
                }
        }.distinctBy { it.label }

    return qualityOptions to subtitleOptions
}

private fun languageDisplayName(languageTag: String): String =
    Locale.forLanguageTag(languageTag).getDisplayLanguage(Locale.forLanguageTag("fa"))

@OptIn(UnstableApi::class)
private fun applyTrackSelection(player: ExoPlayer?, effect: Effect.ApplyTrackSelection) {
    player ?: return
    val trackType =
        when (effect.type) {
            TrackType.Video -> C.TRACK_TYPE_VIDEO
            TrackType.Text -> C.TRACK_TYPE_TEXT
        }
    val builder = player.trackSelectionParameters.buildUpon().clearOverridesOfType(trackType)

    if (effect.type == TrackType.Text) {
        builder.setTrackTypeDisabled(trackType, effect.groupId == null)
    }

    if (effect.groupId != null && effect.trackIndex != null) {
        val mediaTrackGroup =
            player.currentTracks.groups
                .firstOrNull {
                    (it.type == trackType) && (it.mediaTrackGroup.id == effect.groupId)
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
                ),
            player = null,
            isUsageTimerLocked = false,
            onAction = {},
        )
    }
}

private const val CONTROLLER_TIMEOUT_MS = 3_000L
private const val PLAYER_PROGRESS_INTERVAL_MS = 1_000L
private const val AUTO_TRACK_ID = "auto"
private const val SUBTITLE_OFF_TRACK_ID = "off"
