package ir.vidzy.tv.videoPlayer.component

import androidx.annotation.OptIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import ir.vidzy.domain.runtime.RuntimeConfig
import ir.vidzy.tv.common.ext.authHeaders
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel
import ir.vidzy.tv.videoPlayer.VideoPlayerViewModel.PlayerType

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

                    val mediaId =
                        if (state.isAdVideo) {
                            "ad:${state.sourceKey}:${state.video?.entityId ?: 0L}"
                        } else {
                            "content:${state.sourceKey}:${state.video?.entityId ?: 0L}"
                        }

                    val mediaItem =
                        MediaItem.Builder()
                            .setUri(link.toUri())
                            .setMediaId(mediaId)
                            .build()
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

                    val mediaId = "offline:${state.sourceKey}:${offlineVideo.videoId}"

                    val mediaItem =
                        MediaItem.Builder()
                            .setUri(videoUrl)
                            .setMediaId(mediaId)
                            .build()

                    val mediaSource =
                        ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                            .createMediaSource(mediaItem)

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
