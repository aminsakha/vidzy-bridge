package ir.vidzy.tv.videoPlayer

import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import ir.kidzyland.core.ui.components.button.VidzyButtonStyle
import ir.kidzyland.core.ui.components.button.VidzyIconButton
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.loading.Loading
import ir.vidzy.tv.common.ext.noRippleClick
import ir.vidzy.tv.common.ext.tvFocusableScale
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.SingleEventEffect
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.NotLoggedIn
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.Toast
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.PlayerType
import ir.vidzy.tv.videoPlayer.component.ControllerButtons
import ir.vidzy.tv.videoPlayer.component.InitialMediaPlayer
import ir.vidzy.tv.videoPlayer.component.PlayerSeekbar
import ir.vidzy.tv.videoPlayer.component.PlayerStateHandler
import ir.vidzy.tv.videoPlayer.component.PlayerTopBar
import ir.vidzy.tv.videoPlayer.component.SkipAd

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(videoId: Long?, isDownloaded: Boolean, video: DownloadVideoItemModel?) {
    val viewModel = hiltViewModel<VideoPlayerViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigation = LocalNavigation.current
    val toast = LocalToast.current

    SingleEventEffect(sideEffectFlow = viewModel.events) { event ->
        when (event) {
            NotLoggedIn -> {
                navigation.navigate(Screen.NeedLoginDialog.route)
            }

            is Toast -> {
                toast.showToast(event.message)
            }
        }
    }

    LaunchedEffect(videoId) {
        if (isDownloaded) {
            viewModel.setPlayerType(PlayerType.OFFLINE)
            video?.let { viewModel.setOfflineVideo(it) }
        } else videoId?.let { id -> viewModel.getVideoData(videoId = id) }
    }

    VideoPlayerContent(
        state = state,
        onInitExo = viewModel::initExo,
        onSkipAd = viewModel::skipAds,
        onNextVideo = viewModel::getNextVideo,
        onPauseVideo = viewModel::pauseVideo,
        onResumeVideo = viewModel::resumeVideo,
        onPlayStateChanged = viewModel::setPlayerStatus,
        onControllerVisibilityChanged = viewModel::setControllerStatus,
        onBackClick = navigation::popBackStack,
    )

    PlayerStateHandler(
        exoPlayer = state.hlsVideoPlayer,
        onReady = { if (state.isAdVideo) viewModel.setSkippTimer() },
        onEnded = { viewModel.getNextVideo() },
    )
}

@Composable
private fun VideoPlayerContent(
    state: VideoPlayerViewModel.State,
    onInitExo: (ExoPlayer) -> Unit,
    onSkipAd: () -> Unit,
    onNextVideo: () -> Unit,
    onPauseVideo: () -> Unit,
    onResumeVideo: () -> Unit,
    onPlayStateChanged: (Boolean) -> Unit,
    onControllerVisibilityChanged: (Boolean) -> Unit,
    onBackClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.MediaPlay -> {
                                onResumeVideo()
                                onControllerVisibilityChanged(true)
                                onPlayStateChanged(true)
                                true
                            }

                            Key.MediaPause -> {
                                onResumeVideo()
                                onControllerVisibilityChanged(true)
                                onPlayStateChanged(false)
                                true
                            }

                            Key.MediaFastForward -> {
                                onControllerVisibilityChanged(true)
                                state.hlsVideoPlayer?.takeUnless { state.isAdVideo }?.let { exo ->
                                    exo.seekTo(
                                        (exo.currentPosition + 10000).coerceAtMost(exo.duration)
                                    )
                                }
                                true
                            }

                            Key.MediaRewind -> {
                                onControllerVisibilityChanged(true)
                                state.hlsVideoPlayer?.takeUnless { state.isAdVideo }?.let { exo ->
                                    exo.seekTo(
                                        (exo.currentPosition - 10000).coerceAtMost(exo.duration)
                                    )
                                }
                                true
                            }

                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .fillMaxSize()
                .background(Color.Black),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (state.newVideoIsReady)
            InitialMediaPlayer(state, state.downloadCache) { exoPlayer -> onInitExo(exoPlayer) }

        if (!state.isAdVideo)
            VidzyIconButton(
                modifier =
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 56.dp, start = 14.dp)
                        .tvFocusableScale(1.3f)
                        .noRippleClick { onControllerVisibilityChanged(!state.controllerVisible) },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_full_screen),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = VidzyTheme.colors.onPrimary,
                    )
                },
                style = VidzyButtonStyle.Icon.NoBack,
                onClick = {},
            )

        if (state.controllerVisible) {
            PlayerTopBar(
                modifier = Modifier.align(Alignment.TopCenter),
                videoTitle = state.videoTitleChanged,
                onBackClick = onBackClick,
            )

            state.hlsVideoPlayer?.let { exoPlayer ->
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                )
                            )
                            .padding(12.dp)
                ) {
                    if (state.isAdVideo) {
                        SkipAd(
                            remainedSkippTime = state.remainedSkippTime,
                            videoImage = state.videoImage,
                            onSkipAd = onSkipAd,
                        )
                    }

                    if (!state.isAdVideo) {
                        ControllerButtons(
                            isPlay = state.isPlay,
                            onNextVideo = onNextVideo,
                            onPauseVideo = onPauseVideo,
                            onResumeVideo = onResumeVideo,
                            onPlayStateChanged = onPlayStateChanged,
                        )

                        PlayerSeekbar(
                            exoPlayer = exoPlayer,
                            onControllerVisibilityChanged = onControllerVisibilityChanged,
                        )
                    }
                }
            }
        }

        if (state.isLoading) Loading()
    }
}
