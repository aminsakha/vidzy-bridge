package ir.vidzy.tv.videoPlayer

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import ir.vidzy.app.tv.R
import ir.vidzy.domain.runtime.RuntimeConfig
import ir.vidzy.tv.coreUi.ext.Loading
import ir.vidzy.tv.coreUi.ext.authHeaders
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.ext.formatVideoTime
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.NotLoggedIn
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.Toast
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.PlayerType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(videoId: Long?, isDownloaded: Boolean, video: DownloadVideoItemModel?) {
    val viewModel = hiltViewModel<VideoPlayerViewModel>()
    val downloadCache: SimpleCache = viewModel.getDownloadCache()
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

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.BottomCenter,
    ) {
        InitialMediaPlayer(state, downloadCache) { exoPlayer -> viewModel.initExo(exoPlayer) }

        MediaPlayerController(
            state = state,
            onPauseClick = { isPlay ->
                if (isPlay) viewModel.pauseVideo() else viewModel.resumeVideo()
            },
            onNextVideoClicked = { viewModel.getNextVideo() },
            onPreviewClicked = {},
            onBackClicked = { navigation.popBackStack() },
            adsContent = {
                if (state.isAdVideo)
                    AdsActionVideoPlayer(
                        adsImage = viewModel.getVideoImage(),
                        adsTimer = state.remainedSkippTime,
                        onSkipAds = { viewModel.skipAds() },
                    )
            },
        )
    }

    PlayerStateHandler(
        exoPlayer = state.hlsVideoPlayer,
        onReady = { if (state.isAdVideo) viewModel.setSkippTimer() },
        onEnded = { viewModel.getNextVideo() },
    )
}

@OptIn(UnstableApi::class)
@Composable
fun InitialMediaPlayer(
    state: VideoPlayerViewModel.State,
    downloadCache: SimpleCache,
    onInitMediaPlayer: (ExoPlayer) -> Unit,
) {
    val context = LocalContext.current

    when (state.playerType) {

        // online mode
        PlayerType.ONLINE -> {
            state.hlsStream?.let { hlsStream ->
                val link = if (state.isAdVideo) hlsStream.advertisement?.link else hlsStream.link

                val exoPlayer = remember {
                    ExoPlayer.Builder(context).build().apply { playWhenReady = true }
                }

                LaunchedEffect(link) {
                    link ?: return@LaunchedEffect
                    val headers = hlsStream.authHeaders()
                    val dataSourceFactory =
                        DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)

                    val mediaItem = MediaItem.fromUri(link.toUri())
                    val mediaSource =
                        HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)

                    exoPlayer.setMediaSource(mediaSource)
                    exoPlayer.prepare()
                }

                LaunchedEffect(Unit) { onInitMediaPlayer(exoPlayer) }

                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // offline mode
        PlayerType.OFFLINE -> {
            state.offlineVideo?.let { offlineVideo ->
                val videoUrl = RuntimeConfig.env.videoBaseUrl + offlineVideo.videoHash

                val exoPlayer = remember {
                    ExoPlayer.Builder(context).build().apply { playWhenReady = true }
                }

                LaunchedEffect(videoUrl) {
                    val cacheDataSourceFactory =
                        CacheDataSource.Factory()
                            .setCache(downloadCache)
                            .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

                    val mediaSource =
                        ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                            .createMediaSource(MediaItem.fromUri(videoUrl))

                    exoPlayer.setMediaSource(mediaSource)
                    exoPlayer.prepare()
                }

                LaunchedEffect(Unit) { onInitMediaPlayer(exoPlayer) }

                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                            clipToOutline = true
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun MediaPlayerController(
    state: VideoPlayerViewModel.State,
    modifier: Modifier = Modifier,
    onPauseClick: (isPlay: Boolean) -> Unit,
    onNextVideoClicked: () -> Unit,
    onPreviewClicked: () -> Unit,
    onBackClicked: () -> Unit,
    adsContent: @Composable () -> Unit,
) {
    val exoPlayer = state.hlsVideoPlayer
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableLongStateOf(0L) }
    var position by remember { mutableLongStateOf(0L) }
    var isPlay by remember { mutableStateOf(true) }
    var controllerVisible by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun showControllerTemporarily() {
        controllerVisible = true
        scope.launch {
            delay(4000)
            controllerVisible = false
        }
    }

    LaunchedEffect(Unit) { showControllerTemporarily() }

    exoPlayer?.let { exo ->
        LaunchedEffect(exo) {
            while (true) {
                position = exo.currentPosition
                duration = exo.duration.takeIf { it > 0 } ?: 0L
                sliderPosition =
                    if (duration > 0) {
                        position.toFloat() / duration
                    } else 0f
                delay(500L)
            }
        }

        Box(
            modifier =
                modifier.fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    showControllerTemporarily()
                }
        ) {
            AnimatedVisibility(
                visible = controllerVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)
                                    )
                            )
                            .padding(12.dp)
                            .padding(bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(text = state.videoTitleChanged, style = AppTextStyles.textWhite)

                    Icon(
                        painter = painterResource(R.drawable.ic_back_transparent),
                        contentDescription = null,
                        tint = white,
                        modifier = Modifier.clickable { onBackClicked() },
                    )
                }
            }

            Column(
                modifier = Modifier.align(AbsoluteAlignment.BottomRight),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = AbsoluteAlignment.Right,
            ) {
                adsContent()

                AnimatedVisibility(
                    visible = controllerVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .background(
                                    brush =
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color.Black.copy(alpha = 0.8f),
                                            )
                                        )
                                )
                                .padding(12.dp)
                                .padding(top = 20.dp)
                    ) {
                        if (!state.isAdVideo)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_next_video),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier =
                                        Modifier.clickable {
                                            onNextVideoClicked()
                                            showControllerTemporarily()
                                        },
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Icon(
                                    painter =
                                        painterResource(
                                            if (isPlay) R.drawable.ic_play_white
                                            else R.drawable.ic_pause
                                        ),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier =
                                        Modifier.clickable {
                                            onPauseClick(isPlay)
                                            isPlay = !isPlay
                                            showControllerTemporarily()
                                        },
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Icon(
                                    painter = painterResource(R.drawable.ic_preview_video),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier =
                                        Modifier.clickable {
                                            onPreviewClicked()
                                            showControllerTemporarily()
                                        },
                                )
                            }

                        CompositionLocalProvider(
                            LocalLayoutDirection provides LayoutDirection.Ltr
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = position.formatVideoTime(),
                                    style = AppTextStyles.textWhite,
                                )

                                Slider(
                                    value = sliderPosition,
                                    onValueChange = { newValue ->
                                        sliderPosition = newValue
                                        controllerVisible = true
                                    },
                                    onValueChangeFinished = {
                                        if (duration > 0) {
                                            exo.seekTo((sliderPosition * duration).toLong())
                                        }
                                        showControllerTemporarily()
                                    },
                                    modifier = Modifier.fillMaxWidth(0.95f),
                                )
                                Text(
                                    text = duration.formatVideoTime(),
                                    style = AppTextStyles.textWhite,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdsActionVideoPlayer(adsImage: String?, adsTimer: Int?, onSkipAds: () -> Unit) {
    adsTimer?.let { timer ->
        var userCanSkipAds by remember { mutableStateOf(false) }

        LaunchedEffect(timer) { if (timer <= 0) userCanSkipAds = true }

        Row(
            modifier =
                Modifier.padding(10.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { if (userCanSkipAds) onSkipAds() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AsyncImage(
                model = adsImage.createImageUrl(),
                contentDescription = null,
                modifier = Modifier.fillMaxHeight().aspectRatio(3 / 2f),
                contentScale = ContentScale.Crop,
            )

            Text(
                text =
                    if (userCanSkipAds) stringResource(R.string.activity_play_skip_ads)
                    else stringResource(R.string.play_activity_seconds, timer),
                style = AppTextStyles.textWhiteSmall,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

@Composable
fun PlayerStateHandler(exoPlayer: ExoPlayer?, onReady: () -> Unit, onEnded: () -> Unit) {
    var playbackState by remember {
        mutableIntStateOf(exoPlayer?.playbackState ?: Player.STATE_IDLE)
    }

    DisposableEffect(exoPlayer) {
        val listener =
            object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    playbackState = state
                }
            }
        exoPlayer?.addListener(listener)
        onDispose {
            exoPlayer?.release()
            exoPlayer?.removeListener(listener)
        }
    }

    when (playbackState) {
        Player.STATE_BUFFERING -> true.Loading()

        Player.STATE_READY -> LaunchedEffect(Unit) { onReady() }

        Player.STATE_ENDED -> LaunchedEffect(Unit) { onEnded() }

        Player.STATE_IDLE -> true.Loading()

        else -> {}
    }
}
