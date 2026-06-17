package ir.vidzy.tv.videoPlayer

import androidx.annotation.OptIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import ir.vidzy.tv.coreUi.theme.purple300
import ir.vidzy.tv.coreUi.theme.purple900
import ir.vidzy.tv.coreUi.theme.white
import ir.vidzy.tv.coreUi.util.SingleEventEffect
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.NotLoggedIn
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.Event.Toast
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.PlayerType
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(videoId: Long?, isDownloaded: Boolean, video: DownloadVideoItemModel?) {
  val viewModel = hiltViewModel<VideoPlayerViewModel>()
  val downloadCache: SimpleCache = viewModel.getDownloadCache()
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val navigation = LocalNavigation.current
  val toast = LocalToast.current

  val exoPlayer = state.hlsVideoPlayer

  var isPlay by remember { mutableStateOf(true) }
  var controllerVisible by remember { mutableStateOf(true) }

  var isBackFocused by remember { mutableStateOf(false) }
  val backScale by animateFloatAsState(if (isBackFocused) 1.4f else 1f)

  var isNextVideoFocused by remember { mutableStateOf(false) }
  val nextVideoScale by animateFloatAsState(if (isNextVideoFocused) 1.4f else 1f)

  var isPlayFocused by remember { mutableStateOf(false) }
  val playScale by animateFloatAsState(if (isPlayFocused) 1.4f else 1f)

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
        modifier = Modifier.onPreviewKeyEvent { event ->
          if (event.type == KeyEventType.KeyDown) {
            when (event.key) {
              Key.MediaPlay -> {
                viewModel.resumeVideo()
                controllerVisible = true
                isPlay = true
                true
              }

              Key.MediaPause -> {
                viewModel.pauseVideo()
                controllerVisible = true
                isPlay = false
                true
              }

              Key.MediaFastForward -> {
                controllerVisible = true
                exoPlayer?.let { exo ->
                  exo.seekTo((exo.currentPosition + 10000).coerceAtMost(exo.duration))
                }
                true
              }

              Key.MediaRewind -> {
                controllerVisible = true
                exoPlayer?.let { exo ->
                  exo.seekTo((exo.currentPosition - 10000).coerceAtMost(exo.duration))
                }
                true
              }

              else -> false
            }
          } else {
            false
          }
        }.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.BottomCenter,
    ) {
  if (state.newVideoIsReady)      InitialMediaPlayer(state, downloadCache) { exoPlayer -> viewModel.initExo(exoPlayer) }

    var isFullFocused by remember { mutableStateOf(false) }
    val fullScale by animateFloatAsState(if (isFullFocused) 1.3f else 1f)

    if (!state.isAdVideo)
      Icon(
        painterResource(R.drawable.ic_full_screen),
        null,
        tint = Color.White,
        modifier =
          Modifier.align(Alignment.BottomStart)
            .padding(bottom = 60.dp, start = 14.dp)
            .size(24.dp)
            .onFocusChanged { isFullFocused = it.isFocused }
            .graphicsLayer(scaleX = fullScale, scaleY = fullScale)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
            ) {
              controllerVisible = !controllerVisible
            },
      )

    if (controllerVisible) {
      // ===== TOP BAR =====
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent))
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(state.videoTitleChanged, style = AppTextStyles.textWhite)

        Icon(
          painter = painterResource(R.drawable.ic_back_transparent),
          contentDescription = null,
          tint = white,
          modifier =
            Modifier.onFocusChanged { isBackFocused = it.isFocused }
              .graphicsLayer(scaleX = backScale, scaleY = backScale)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
              ) {
                navigation.popBackStack()
              },
        )
      }

      // ===== BOTTOM CONTROLS =====
      Column(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)))
            )
            .padding(12.dp)
      ) {

        // ===== AD CONTROLS =====
        if (state.isAdVideo) {
          val timer = state.remainedSkippTime
          var userCanSkipAds by remember { mutableStateOf(false) }

          LaunchedEffect(timer) { if (timer <= 0) userCanSkipAds = true }

          var isFocused by remember { mutableStateOf(false) }
          val scale by
            animateFloatAsState(targetValue = if (isFocused) 1.1f else 1f, label = "scale")

          Row(
            modifier =
              Modifier.padding(10.dp)
                .height(60.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { if (userCanSkipAds) viewModel.skipAds() },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            AsyncImage(
              model = viewModel.getVideoImage().createImageUrl(),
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

        if (!state.isAdVideo) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              painterResource(R.drawable.ic_next_video),
              null,
              tint = Color.White,
              modifier =
                Modifier.size(28.dp)
                  .onFocusChanged { isNextVideoFocused = it.isFocused }
                  .graphicsLayer(scaleX = nextVideoScale, scaleY = nextVideoScale)
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                  ) {
                    viewModel.getNextVideo()
                  },
            )

            Spacer(Modifier.width(14.dp))

            Icon(
              painterResource(if (isPlay) R.drawable.ic_play_white else R.drawable.ic_pause),
              null,
              tint = Color.White,
              modifier =
                Modifier.size(28.dp)
                  .onFocusChanged { isPlayFocused = it.isFocused }
                  .graphicsLayer(scaleX = playScale, scaleY = playScale)
                  .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                  ) {
                    if (isPlay) viewModel.pauseVideo() else viewModel.resumeVideo()
                    isPlay = !isPlay
                  },
            )
          }

          // ===== SEEKBAR CONTROLS =====
          var sliderPosition by remember { mutableFloatStateOf(0f) }
          var duration by remember { mutableLongStateOf(0L) }
          var position by remember { mutableLongStateOf(0L) }
          var isFocused by remember { mutableStateOf(false) }
          val color by animateColorAsState(if (isFocused) purple300 else purple900)
          val scale by animateFloatAsState(if (isFocused) 1.02f else 1f)

          exoPlayer?.let { exo ->
            LaunchedEffect(exo) {
              while (true) {
                position = exo.currentPosition
                duration = exo.duration.takeIf { it > 0 } ?: 0L
                sliderPosition = if (duration > 0) position / duration.toFloat() else 0f
                delay(500)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(position.formatVideoTime(), style = AppTextStyles.textWhite)

                Spacer(Modifier.width(14.dp))

                Slider(
                  modifier =
                    Modifier.weight(1f)
                      .onFocusChanged { isFocused = it.isFocused }
                      .graphicsLayer(scaleX = scale, scaleY = scale)
                      .onPreviewKeyEvent { event ->
                        if (isFocused && event.type == KeyEventType.KeyDown) {
                          when (event.key) {
                            Key.DirectionRight -> {
                              exo.seekTo((exo.currentPosition + 10000).coerceAtMost(exo.duration))
                              true
                            }

                            Key.DirectionLeft -> {
                              exo.seekTo((exo.currentPosition - 10000).coerceAtLeast(0))
                              true
                            }

                            else -> false
                          }
                        } else {
                          false
                        }
                      },
                  value = sliderPosition,
                  colors = SliderDefaults.colors(color, color),
                  onValueChange = {
                    sliderPosition = it
                    controllerVisible = true
                  },
                  onValueChangeFinished = { exo.seekTo((sliderPosition * duration).toLong()) },
                )

                Spacer(Modifier.width(14.dp))

                Text(duration.formatVideoTime(), style = AppTextStyles.textWhite)
              }
            }
          }
        }
      }
    }

    (!state.newVideoIsReady).Loading()
  }PlayerStateHandler(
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
