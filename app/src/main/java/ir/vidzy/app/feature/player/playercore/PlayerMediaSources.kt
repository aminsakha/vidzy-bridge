package ir.vidzy.app.feature.player.playercore

import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import ir.vidzy.app.feature.player.PlayVideoContract.PlaybackSource
import ir.vidzy.domain.runtime.RuntimeConfig

@OptIn(UnstableApi::class)
internal fun buildMediaSource(
    source: PlaybackSource,
    downloadCache: SimpleCache,
): MediaSource =
    when (source) {
        is PlaybackSource.Online -> {
            val dataSourceFactory =
                DefaultHttpDataSource.Factory().setDefaultRequestProperties(
                    mapOf("Authorization" to "Bearer ${source.bearerToken}"),
                )
            HlsMediaSource.Factory(dataSourceFactory).createMediaSource(
                source.toMediaItem(source.url),
            )
        }

        is PlaybackSource.Offline -> {
            val cacheDataSourceFactory =
                CacheDataSource.Factory()
                    .setCache(downloadCache)
                    .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
            val videoUrl = RuntimeConfig.env.videoBaseUrl + source.videoHash
            ProgressiveMediaSource.Factory(cacheDataSourceFactory).createMediaSource(
                source.toMediaItem(videoUrl),
            )
        }
    }

private fun PlaybackSource.toMediaItem(uri: String): MediaItem =
    MediaItem.Builder().setMediaId(mediaId()).setUri(uri).build()
