package ir.vidzy.app.viewmodel

import android.content.Context
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.SeasonModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.initOnce
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch


class SingleVideoViewModel @ViewModelInject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel() {

    private var videoModel : VideoModel by initOnce()

    private var videoPlayer: SimpleExoPlayer? = null

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1


    /**
     * Video player
     */
    fun getPlayer() : SimpleExoPlayer? = videoPlayer

    fun setVideo(videoModel: VideoModel){
        this.videoModel = videoModel
        addVideoToPlayer()

        getRelativeVideos()
    }

    fun initialPlayer(context: Context) {
        if (videoPlayer == null)
            videoPlayer = SimpleExoPlayer.Builder(context).build()
    }

    private fun createVideoUrlFromHash(): String = BuildConfig.VIDEO_BASE_URL + videoModel.videoHash

    private fun addVideoToPlayer() {
        val mediaItem: MediaItem = MediaItem.fromUri(createVideoUrlFromHash())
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
    private fun getRelativeVideos() {
        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        viewModelScope.launch {
            relativeVideosLoading.value = true
            when(val result = videoRepositoryUseCase.getRelatedVideos(videoModel.id).also { relativeVideosLoading.value = false }) {
                is Result.Success -> relativeVideos.value = result.data.map { it.toPresentation() }.toMutableList()
                is Result.Error -> handleError(result.error)
            }
        }

    }


}