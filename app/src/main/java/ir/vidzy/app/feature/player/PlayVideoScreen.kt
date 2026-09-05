package ir.vidzy.app.feature.player

import android.graphics.Rect
import androidx.annotation.OptIn
import androidx.compose.foundation.background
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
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
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackSource
import ir.vidzy.app.feature.player.PlayVideoContract.State
import ir.vidzy.app.feature.player.component.*
import ir.vidzy.app.feature.player.playercore.applyQualitySelection
import ir.vidzy.app.feature.player.playercore.rememberManagedPlayer
import ir.vidzy.app.util.extension.createImageUrl
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@OptIn(UnstableApi::class)
@Composable
fun PlayVideoScreenRoot(
    viewModel: PlayVideoViewModel = hiltViewModel(),
    initialAction: Action?,
    resumeEventKey: Long,
    downloadCache: SimpleCache,
    isPictureInPictureUiHidden: Boolean,
    onPictureInPictureParamsChanged: (Boolean, Rect, VideoSize) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onOpenAdLink: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val onAction = viewModel::onAction

    LaunchedEffect(initialAction) {
        initialAction?.let(onAction)
    }

    LaunchedEffect(resumeEventKey) {
        if (resumeEventKey > 0) {
            onAction(Action.ScreenResumed)
        }
    }

    val player =
        rememberManagedPlayer(
            activeSource = state.playbackSource,
            playlistSources = state.playlistSources,
            currentPlaylistIndex = state.currentPlaylistIndex,
            isAd = state.isAd,
            downloadCache = downloadCache,
            onAction = onAction,
        )
    val currentPlayer by rememberUpdatedState(player)
    var isPlaying by remember(player) { mutableStateOf(player.isPlaying) }
    var videoSize by remember(player) { mutableStateOf(player.videoSize) }
    var playerBounds by remember { mutableStateOf<Rect?>(null) }

    DisposableEffect(player) {
        val listener =
            object : Player.Listener {
                override fun onIsPlayingChanged(value: Boolean) {
                    isPlaying = value
                }

                override fun onVideoSizeChanged(value: VideoSize) {
                    videoSize = value
                }
            }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(isPlaying, videoSize, playerBounds) {
        playerBounds?.let { bounds ->
            onPictureInPictureParamsChanged(isPlaying, bounds, videoSize)
        }
    }

    val playerModifier =
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInWindow()
                playerBounds =
                    Rect(
                        bounds.left.roundToInt(),
                        bounds.top.roundToInt(),
                        bounds.right.roundToInt(),
                        bounds.bottom.roundToInt(),
                    )
            }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            Effect.NavigateBack -> onNavigateBack()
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
        modifier = playerModifier,
        isPictureInPictureUiHidden = isPictureInPictureUiHidden,
        onAction = onAction,
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayVideoScreen(
    state: State,
    player: Player?,
    modifier: Modifier,
    isPictureInPictureUiHidden: Boolean,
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
                        modifier = modifier,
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
            if (!isPictureInPictureUiHidden) {
                PlayerBottomControls(
                    player = player,
                    state = state,
                    onAction = onAction,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        if (!isPictureInPictureUiHidden) {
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
            modifier = Modifier.fillMaxSize(),
            isPictureInPictureUiHidden = false,
            onAction = {},
        )
    }
}

private const val CONTROLLER_TIMEOUT_MS = 3_000L
