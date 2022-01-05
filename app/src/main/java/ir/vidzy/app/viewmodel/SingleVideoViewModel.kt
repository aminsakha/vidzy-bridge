package ir.vidzy.app.viewmodel

import android.net.Uri
import android.webkit.WebView
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fanap.podstream.listeners.EventListener
import com.fanap.podstream.streamer.PodStreamer
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.gson.Gson
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoErrorModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import kotlinx.coroutines.*


class SingleVideoViewModel @ViewModelInject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) : BaseViewModel(), EventListener{

    companion object {
        private const val DEFAULT_VIDEO_QUALITY = "360"
    }

    private var userToken: String? = ""

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    fun videoModelIsInitialized() = ::videoModel.isInitialized

    private var podStreamer: PodStreamer? = null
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


    private val playlistHash: MutableList<String> = mutableListOf()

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

    fun getPlayer(): PodStreamer? = podStreamer

    fun setVideo(videoModel: VideoModel) {
        podStreamer?.apply {
            stopLoading()
        }

        this.videoModel = videoModel
        getFavFromDb()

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


    private fun updateVideo(videoModel: VideoModel, addToPlayer: Boolean = true) {
        Logger.d("update video model, title is: ${videoModel.title} and add to player : $addToPlayer")
        this.videoModel = videoModel
        getFavFromDb()
        newVideoIsPlaying.postValue(videoModel.title)
        if (addToPlayer)
            addVideoToPlayer(videoModel)
    }

    fun initialPlayer(videoWebView: WebView) {
        if (!isUserLoggedIn()) {
            notLoggedIn.value = true
            return
        }
        if (podStreamer == null) {
            podStreamer = PodStreamer(userToken!!, videoWebView, this)
        }
    }


    override fun onVideoPlaying() {
        Logger.d("on video playing")
        videoIsLoading.postValue(false)
        videoIsPlaying.postValue(true)
    }

    override fun onEndVideo(videoHash: String) {
        Logger.d("video End, videoHash is: $videoHash")
        videoIsPlaying.postValue(false)
        // play next video
        relativeVideos.value?.let { playList ->
            val currentlyPlayedVideo = findVideoHashInRelatedVideos(videoHash)
            val nextVideo = if (currentlyPlayedVideo>=0) {
                if (currentlyPlayedVideo > playList.lastIndex)
                    null
                else
                    playList[currentlyPlayedVideo + 1]
            } else {
                // play first related video
                playList[0]
            }

            nextVideo?.let { podStreamer?.apply { nextVideo.videoHash?.let { it1 ->
                Logger.d("playing next media ....")
                nextMedia(userToken!!,
                    it1, DEFAULT_VIDEO_QUALITY
                )
                updateVideo(nextVideo, false)
            } } }
        }
    }

    private fun findVideoHashInRelatedVideos(videoHash: String) : Int {
        relativeVideos.value?.forEachIndexed { index, video ->
            video.videoHash?.let {
                if (it == videoHash)
                    return index
            }
        }
        return -1
    }

    override fun onError(content: String?) {
        Logger.d("on Error : $content")
        content?.let {
            val videoErrorModel : VideoErrorModel = Gson().fromJson(it,VideoErrorModel::class.java)
            when(videoErrorModel.errorCode) {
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
                }
            }
        }?: run {
            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_unknown_error))
        }
    }

    override fun onRegister(content: String) {
        Logger.d("on video registered")
        sendPlayVideoEvent(getVideoTitle())
        videoIsLoading.postValue(false)
    }

    override fun onStartRegister(content: String) {
        Logger.d("on start register")
        videoIsLoading.postValue(true)
    }


    private fun refreshTokenAndSetMediaSource() {
        viewModelScope.launch {
            videoIsLoading.value = true
            when (val result = videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    userToken = result.data
                    podStreamer?.apply {
                        videoModel.videoHash?.let { nextMedia(userToken!!, it, DEFAULT_VIDEO_QUALITY) }
                    }
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun addVideoToPlayer(videoModel: VideoModel) {
        videoModel.videoHash?.let {
            podStreamer
            podStreamer?.apply {
                videoIsLoading.value = false
                prepareStreaming(DEFAULT_VIDEO_QUALITY, it)
            }
            // for times that we update video after buy subscription and related videos already exists
//            addVideosToPlayer(relativeVideos.value)
        }

    }

    fun playVideo() {
//        videoPlayer?.apply {
//            play()
//        }
    }

    fun pausePlayer() {
//        videoPlayer?.apply { pause() }
    }

    fun releasePlayer() {
//       podStreamer
    }

    fun isVideoLoading(): Boolean = videoIsLoading.value == true

    /**
     * Get video's hash
     */

    fun getVideo() {
        readyForFirstTime = true
        viewModelScope.launch {
            videoIsLoading.value = true
            when (val result = videoRepositoryUseCase.getVideo(videoModel.entityId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()

                    if (videoModel.videoHash.isNullOrBlank())
                        updateVideo(result.data.toPresentation())
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
            videoIsLoading.value = false
        }
    }

    /**
     * Relative videos
     */
    fun isRelatedVideosLoading(): Boolean = relativeVideosLoading.value == true
    fun isRelatedFirstPage(): Boolean = relativeVideosPageNumber == 1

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
                        playlistHash.addAll(relativeVideos.value!!.map {
                            it.videoHash?.let {
                                    hash -> return@map hash
                            }
                                ?: kotlin.run { "" }
                        })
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
            addVideoToPlayer(videoModel)
        }
    }

    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let {
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
            }
            setVideo(videoModel)
            getVideo()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)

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
                favouriteRepositoryUseCase.addToFavourites(videoModel.entityId, videoModel.postId)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.insertFav(videoModel.postId)
                    sendClickOnFave(title = getVideoTitle())
                    messageEvent.value = MessageEvent(textRes = R.string.video_added_to_favourite)
                    videoModel.isFaved = true
                    favedStateSwitched.value = true
                }
                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun getFavFromDb() {
        viewModelScope.launch {
            when (favouriteRepositoryUseCase.isFav(videoModel.postId)) {
                true -> {
                    videoModel.isFaved = true
                    favedStateSwitched.value = true
                }
                false -> {
                    videoModel.isFaved = false
                    favedStateSwitched.value = false

                }
            }
        }
    }

    private fun removeFromFavourites() {
        if (isLoading())
            return

        viewModelScope.launch {
            startLoading()
            when (val result =
                favouriteRepositoryUseCase.removeFromFavourites(videoModel.entityId, videoModel.postId)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.deleteFav(videoModel.postId)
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
     * send events
     */

    private fun sendPlayVideoEvent(title: String) {
        firebaseEvent.playVideoEvent(title)
        metricsEvent.playVideoEvent(title)
        readyForFirstTime = false
    }

    fun sendOpenSubscriptionFromSinglePage() {
        firebaseEvent.openSubscriptionFromSinglePage()
        metricsEvent.openSubscriptionFromSinglePage()

    }

    private fun sendClickOnFave(title: String) {
        firebaseEvent.clickOnFave(title)
        metricsEvent.clickOnFave(title)
    }

    fun sendClickOnShare() {
        firebaseEvent.clickOnShare(getVideoTitle())
        metricsEvent.clickOnShare(getVideoTitle())
    }

    fun sendClickOnVideo(title: String) {
        firebaseEvent.clickOnVideo(title)
        metricsEvent.clickOnVideo(title)
    }


}