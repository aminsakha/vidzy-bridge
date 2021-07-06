package ir.vidzy.app.viewmodel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel
import kotlinx.coroutines.launch


class SingleVideoViewModel : BaseViewModel() {

    private val videoUrl = "https://podspace.pod.ir/api/files/9A3NHLX8M4YXWWYA"
    private var videoPlayer: SimpleExoPlayer? = null

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1

    /**
     * Video player
     */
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

    fun playVideo() {
        videoPlayer?.apply {
            play()
        }
    }

    fun pausePlayer() {
        videoPlayer?.apply { pause() }
    }

    fun releasePlayer() {
        videoPlayer?.apply {
            release()
            videoPlayer = null
        }
    }

    /**
     * Relative videos
     */
    fun loadRelativeVideos() {
        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        viewModelScope.launch {
            relativeVideosLoading.value = true
            // loaddata
            relativeVideosLoading.value = false
        }

    }


}