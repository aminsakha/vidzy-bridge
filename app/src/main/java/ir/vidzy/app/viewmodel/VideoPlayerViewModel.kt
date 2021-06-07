package ir.vidzy.app.viewmodel

import android.content.Context
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer


class VideoPlayerViewModel : BaseViewModel() {

    private val videoUrl = "https://www.rmp-streaming.com/media/big-buck-bunny-360p.mp4"

    private var videoPlayer: SimpleExoPlayer? = null

    fun getPlayer() : SimpleExoPlayer? = videoPlayer

    fun initialPlayer(context: Context) {
        if (videoPlayer == null)
            videoPlayer = SimpleExoPlayer.Builder(context).build()

        addVideoToPlayer()
    }

    fun addVideoToPlayer() {
        val mediaItem: MediaItem = MediaItem.fromUri(videoUrl)
        videoPlayer?.apply {
            setMediaItem(mediaItem)
            playWhenReady = true

            prepare()
        }

    }

    fun releasePlayer() {
        videoPlayer?.let {
            it.release()
            videoPlayer = null
        }
    }


}