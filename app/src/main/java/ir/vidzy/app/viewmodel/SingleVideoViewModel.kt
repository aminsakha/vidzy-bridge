package ir.vidzy.app.viewmodel

import android.content.Context
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.initOnce
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch


class SingleVideoViewModel @ViewModelInject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : BaseViewModel() {

    private var videoModel: VideoModel by initOnce()

    private var videoPlayer: SimpleExoPlayer? = null

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()

    fun getVideoTitle(): String = videoModel.title

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()


    /**
     * Video player
     */
    fun getPlayer(): SimpleExoPlayer? = videoPlayer

    fun setVideo(videoModel: VideoModel) {
        this.videoModel = videoModel

        favedStateSwitched.value = videoModel.isFaved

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
            playWhenReady = false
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
        if (!hasMoreRelatedVideo)
            return

        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        viewModelScope.launch {
            relativeVideosLoading.value = true
            when (val result = videoRepositoryUseCase.getRelatedVideos(
                videoModel.entityId,
                relativeVideosPageNumber
            ).also { relativeVideosLoading.value = false }) {
                is Result.Success ->
                    if (result.data.isNotEmpty()) {
                        relativeVideos.value =
                            result.data.map { it.toPresentation() }.toMutableList()
                        relativeVideosPageNumber++
                    } else {
                        hasMoreRelatedVideo = false
                    }
                is Result.Error -> handleError(result.error)
            }
        }
    }

    /**
     * Fav & unFav
     */

    fun isVideoFaved(): Boolean = videoModel.isFaved

    fun switchFavStatus() {
        if (videoModel.isFaved)
            removeFromFavourites()
        else
            addToFavourites()
    }

    private fun addToFavourites() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val result =
                videoRepositoryUseCase.addToFavourites(videoModel.entityId, videoModel.postId)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    messageEvent.value = MessageEvent(textRes = R.string.video_added_to_favourite)
                    videoModel.isFaved = true
                    favedStateSwitched.value = true
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun removeFromFavourites() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val result =
                videoRepositoryUseCase.removeFromFavourites(videoModel.entityId, videoModel.postId)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    messageEvent.value =
                        MessageEvent(textRes = R.string.video_remove_from_favourite)
                    videoModel.isFaved = false
                    favedStateSwitched.value = false
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }


}