package ir.vidzy.app.view.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import com.google.android.exoplayer2.upstream.cache.SimpleCache
import ir.vidzy.app.R
import ir.vidzy.app.exoDownloader.DownloadUtil
import kotlinx.android.synthetic.main.activity_video_play.*


class VideoPlay : AppCompatActivity() {



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_play)

        playVideo()
    }


    fun playVideo() {
        // Create a read-only cache data source factory using the download cache.
        // Create a read-only cache data source factory using the download cache.


        val cacheDataSourceFactory: DataSource.Factory = CacheDataSource.Factory()
            .setCache(DownloadUtil.getDownloadCache(this))
//            .setUpstreamDataSourceFactory(httpDataSourceFactory)
            .setCacheWriteDataSinkFactory(null) // Disable writing.



        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(this)
//                    .setDataSourceFactory(cacheDataSourceFactory)
            )
            .build()

        val url =
            "http://offline-stream.pod.ir/PROGRESSIVE/31X85X7D54WNK5HZ192379321670775137022"

        val mediaSource = ProgressiveMediaSource.Factory(cacheDataSourceFactory)
            .createMediaSource(MediaItem.fromUri(url.toUri()))
        player.setMediaSource(mediaSource)
        player.prepare()

        offlineVideoView.clipToOutline = true
        offlineVideoView.controllerAutoShow = true
        offlineVideoView.useController = true

        player!!.playWhenReady = true
        offlineVideoView.player = player
    }


}