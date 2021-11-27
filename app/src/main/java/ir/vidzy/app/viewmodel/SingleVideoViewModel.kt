package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.upstream.HttpDataSource
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import java.net.HttpURLConnection
import com.google.android.exoplayer2.upstream.DefaultAllocator

import com.google.android.exoplayer2.DefaultLoadControl

import com.google.android.exoplayer2.LoadControl
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent


class SingleVideoViewModel @ViewModelInject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) : BaseViewModel() {

    private var userToken: String? = ""

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    fun videoModelIsInitialized() = ::videoModel.isInitialized

    private var videoPlayer: SimpleExoPlayer? = null
    val videoIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val newVideoIsPlaying: MutableLiveData<String> = MutableLiveData()
    val needSubscription: MutableLiveData<Boolean> = MutableLiveData()

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeVideosNoData: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true
    private var readyForFirstTime = true


    private val playlist: MutableList<VideoModel> = mutableListOf()

    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()

    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved

    fun isUserLoggedIn(): Boolean = profileRepositoryUseCase.isLoggedIn()


    init {
        userToken = videoRepositoryUseCase.getToken()
    }

    /**
     * Video player
     */
    fun isVideoReady(): Boolean = !videoModel.videoHash.isNullOrBlank()

    fun getPlayer(): SimpleExoPlayer? = videoPlayer

    fun setVideo(videoModel: VideoModel) {
        videoPlayer?.apply {
            clearMediaItems()
            stop()
            stopLoading()
        }

        this.videoModel = videoModel
        favedStateSwitched.value = videoModel.isFaved

        relativeVideosPageNumber = 1
        hasMoreRelatedVideo = true
        relativeVideos.value?.clear()


        newVideoIsPlaying.value = videoModel.title
        videoIsLoading.value = true
        readyForFirstTime = true

        getRelativeVideos()
    }


    fun getOneVideo(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }


    private fun updateVideo(videoModel: VideoModel) {
        this.videoModel = videoModel
        favedStateSwitched.value = videoModel.isFaved

        newVideoIsPlaying.value = videoModel.title

        videoPlayer?.clearMediaItems()
        addVideoToPlayer(videoModel)
    }

    fun initialPlayer(context: Context) {
        if (videoPlayer == null) {
            videoPlayer = SimpleExoPlayer.Builder(context).build()
            videoPlayer?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    super.onPlaybackStateChanged(state)
                    Logger.d("player state changed to : $state")
                    when (state) {
                        Player.STATE_READY -> {
                            if (readyForFirstTime) {
                                sendPlayVideoEvent(getVideoTitle())
                                sendMetrixPlayVideoEvent(getVideoTitle())
                            }
                            videoIsLoading.value = false
                        }
                        Player.STATE_BUFFERING -> videoIsLoading.value = true
                        Player.STATE_ENDED -> videoIsPlaying.value = false
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    super.onIsPlayingChanged(isPlaying)
                    videoIsPlaying.value = isPlaying
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    super.onMediaItemTransition(mediaItem, reason)
                    Logger.d("onMedia item transition ${mediaItem?.mediaMetadata?.title} , reason : $reason")
                    mediaItem?.mediaMetadata?.title.toString().let {
                        if (it.isNotEmpty() && it != "null" && reason != MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED)
                            newVideoIsPlaying.value = it
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)
                    sendNotLoadingVideoEvent(getVideoTitle())
                    sendMetrixNotLoadingVideoEvent(getVideoTitle())
                    videoIsLoading.value = false
                    error.cause?.let { it ->
                        if (it is HttpDataSource.InvalidResponseCodeException) {
                            when (it.responseCode) {
                                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                                    refreshTokenAndSetMediaSource()
                                }
                                HttpURLConnection.HTTP_NOT_FOUND -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.video_play_source_error_not_found)
                                }
                                HttpURLConnection.HTTP_FORBIDDEN -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.video_play_source_error_forbidden)
                                }
                                else -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.video_play_source_error)
                                    videoPlayer?.let{ player ->
                                        player.retry()
                                    }
                                }
                            }
                        } else {
                            errorEvent.value =
                                ErrorEvent(textRes = R.string.video_play_source_error)
                            videoPlayer?.let{ player ->
                                player.retry()
                            }
                        }
                    } ?: kotlin.run {
                        errorEvent.value = ErrorEvent(textRes = R.string.video_play_unknown_error)
                    }
                }
            })
        }
    }

    private fun refreshTokenAndSetMediaSource() {
        viewModelScope.launch {
            videoIsLoading.value = true
            when (val result = videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    userToken = result.data
                    addVideoToPlayer(videoModel)
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun createVideoUrlFromHash(videoHash: String): String =
        BuildConfig.VIDEO_BASE_URL + videoHash

    private fun addVideoToPlayer(videoModel: VideoModel) {
        createMediaSource(videoModel)?.let { mediaItem ->
            videoPlayer?.apply {
                clearMediaItems()
                stop(true)
                setMediaSource(mediaItem)
                playWhenReady = true
                videoIsLoading.value = true
                prepare()
            }
        }

        // for times that we update video after buy subscription and related videos already exists
        addVideosToPlayer(relativeVideos.value)
    }

    private fun addVideosToPlayer(videos: MutableList<VideoModel>?) {
        videos?.let { relatedVideos ->
            val mediaSource: MutableList<MediaSource> = mutableListOf()
            relatedVideos.forEach { video ->
                createMediaSource(video)?.let {
                    playlist.add(video)
                    mediaSource.add(it)
                }
            }
            videoPlayer?.apply {
                addMediaSources(mediaSource)
            }
        }


    }

    private fun createMediaSource(videoModel: VideoModel): MediaSource? {
        videoModel.videoHash?.let { hash ->
            val dataSourceFactory: DataSource.Factory = DefaultHttpDataSource.Factory()
                .setUserAgent("ExoPlayer_Vidzy")
                .setDefaultRequestProperties(hashMapOf("Authorization" to "Bearer $userToken"))
            return ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.Builder()
                        .setUri(createVideoUrlFromHash(hash))
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(videoModel.title)
                                .build()
                        )
                        .build()
                )

        }

        return null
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

    fun isVideoLoading(): Boolean = videoIsLoading.value == true

    /**
     * Get video's hash
     */

    fun getVideo() {
       // readyForFirstTime = true
        viewModelScope.launch {
            videoIsLoading.value = true
            when (val result = videoRepositoryUseCase.getVideo(videoModel.entityId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved

                    if (videoModel.videoHash.isNullOrBlank())
                        updateVideo(result.data.toPresentation())
                }
                is Result.Error -> {
                    videoIsLoading.value = false
                    handleError(result.error)
                }
            }
        }
    }

    /**
     * Relative videos
     */
    fun isRelatedVideosLoading() : Boolean = relativeVideosLoading.value == true
    fun isRelatedFirstPage() : Boolean = relativeVideosPageNumber == 1

    fun getRelativeVideos() {
        relativeVideosPageNumber = 1

        if (!hasMoreRelatedVideo)
            return

        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        viewModelScope.launch {
            relativeVideosNoData.value = false
            relativeVideosLoading.value = true

            when (val result = videoRepositoryUseCase.getRelatedVideos(
                videoModel.entityId,
                relativeVideosPageNumber
            ).also {
                relativeVideosLoading.value = false
            }) {
                is Result.Success ->
                    if (result.data.isNotEmpty()) {
                        relativeVideos.value =
                            result.data.map { it.toPresentation() }.toMutableList()
                        relativeVideosPageNumber++
                    } else {
                        if (relativeVideosPageNumber == 1)
                            relativeVideosNoData.value = true
                        hasMoreRelatedVideo = false
                    }
                is Result.Error -> {
                    if (relativeVideosPageNumber == 1)
                        relativeVideosNoData.value = true

                    handleError(result.error)
                }
            }

            // Add video to the player
            videoPlayer?.let {
                if (!it.isPlaying && !it.isLoading)
                    addVideoToPlayer(videoModel)
            }
        }
    }

    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        secondsLeft?.let {
            subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
        }
        setVideo(videoModel)
        getVideo()
        messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        sendOpenSubscriptionFromSinglePageBuy()
        sendMetrixOpenSubscriptionFromSinglePageBuy()
    }

    /**
     * Fav & unFav
     */

    fun switchFavStatus() {
        if (isVideoFaved())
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

    /**
     * send firebase events
     */

    private fun sendPlayVideoEvent(title: String) {
        Logger.d("firebase sendPlayVideoEvent : videoTitle = ${getVideoTitle()}")
        firebaseEvent.playVideoEvent(title)
        readyForFirstTime = false
    }

    private fun sendNotLoadingVideoEvent(title: String) {
        Logger.d("firebase sendNotLoadingVideoEvent : video title is = ${getVideoTitle()}")
        firebaseEvent.notLoadingVideoEvent(title)
    }

    private fun sendOpenSubscriptionFromSinglePageBuy() {
        Logger.d("firebase sendOpenSubscriptionFromSinglePageBuy")
        firebaseEvent.openSubscriptionFromSinglePageBuy()
    }

    fun sendOpenSubscriptionFromSinglePage() {
        Logger.d("firebase sendOpenSubscriptionFromSinglePage")
        firebaseEvent.openSubscriptionFromSinglePage()
    }


    /**
     * send metrix events
     */

    private fun sendMetrixPlayVideoEvent(title: String) {
        Logger.d("firebase sendPlayVideoEvent : videoTitle = ${getVideoTitle()}")
        metricsEvent.playVideoEvent(title)
        readyForFirstTime = false
    }

    private fun sendMetrixNotLoadingVideoEvent(title: String) {
        Logger.d("firebase sendNotLoadingVideoEvent : video title is = ${getVideoTitle()}")
        metricsEvent.notLoadingVideoEvent(title)
    }

    private fun sendMetrixOpenSubscriptionFromSinglePageBuy() {
        Logger.d("firebase sendOpenSubscriptionFromSinglePageBuy")
        metricsEvent.openSubscriptionFromSinglePageBuy()
    }

    fun sendMetrixOpenSubscriptionFromSinglePage() {
        Logger.d("firebase sendOpenSubscriptionFromSinglePage")
        metricsEvent.openSubscriptionFromSinglePage()
    }


}