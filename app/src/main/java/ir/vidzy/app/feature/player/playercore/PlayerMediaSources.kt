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
internal fun buildContentMediaSource(
    source: PlaybackSource.Content,
    downloadCache: SimpleCache,
): MediaSource =
    when (source) {
        is PlaybackSource.Online ->
            buildOnlineMediaSource(
                source = source,
                url = source.url,
                bearerToken = source.bearerToken,
            )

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

@OptIn(UnstableApi::class)
internal fun buildAdMediaSource(source: PlaybackSource.Ad): MediaSource =
    buildOnlineMediaSource(source = source, url = source.url, bearerToken = source.bearerToken)

@OptIn(UnstableApi::class)
private fun buildOnlineMediaSource(
    source: PlaybackSource,
    url: String,
    bearerToken: String,
): MediaSource {
    val dataSourceFactory =
        DefaultHttpDataSource.Factory().setDefaultRequestProperties(
            mapOf("Authorization" to "Bearer $bearerToken"),
        )
    return HlsMediaSource.Factory(dataSourceFactory).createMediaSource(source.toMediaItem(url))
}

private fun PlaybackSource.toMediaItem(uri: String): MediaItem =
    MediaItem.Builder().setMediaId(mediaId()).setUri(uri).build()
