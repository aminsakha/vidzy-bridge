package ir.vidzy.app.viewmodel

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.SimpleExoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel()  {

    private var streamIsReady: Boolean = false
    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    val videoIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()
    var needRegisterAgain: MutableLiveData<Boolean> = MutableLiveData()


    val needSubscription: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val hlsControllerIsVisible: MutableLiveData<Boolean> = MutableLiveData()

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true

    private var resetStreamPlayer = false

    private var isAllowedRefreshToken = true


    var hlsStream: MutableLiveData<Stream> = MutableLiveData()
    var videoPlayer: SimpleExoPlayer? = null



    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()

    init {
        needRegisterAgain.value = false
    }


    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved


    fun checkLoggedInStatus() = profileRepositoryUseCase.isLoggedIn()

    /**
     * Video player
     */
    fun setVideo(videoModel: VideoModel) {
        lastRegisterJob?.cancel()
        stopLoading()

        hlsStream.value = null

        this.videoModel = videoModel
        videoTitleChanged.value = videoModel.title
        getFavFromDb()

        // reload related videos
        relativeVideosPageNumber = 1
        hasMoreRelatedVideo = true
        relativeVideos.value?.clear()

        videoIsLoading.value = true

        registerAndGetRelativeVideos()

    }

    fun getVideoData(videoId: Long) {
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

    fun getNextVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getNextVideo(videoId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    playRelativeVideo()
                }
            }
        }
    }

    private fun playRelativeVideo() {
        relativeVideos.value?.let { playList ->
            val currentlyPlayedVideo = findVideoHashInRelatedVideos(videoModel.videoHash!!)
            Logger.d("currently played video is $currentlyPlayedVideo and playlist last index is : ${playList.lastIndex}")
            val nextVideo = if (currentlyPlayedVideo >= 0) {
                if (currentlyPlayedVideo > playList.lastIndex)
                    null
                else
                    playList[currentlyPlayedVideo + 1]
            } else {
                // play first related video
                playList[0]
            }

            nextVideo?.let {
                playNextVideo(nextVideo)
            } ?: kotlin.run {
                // exit fullscreen and stop loading
                videoIsLoading.value = false
                videoIsPlaying.value = false
                pauseVideo()
                fullscreenStateChanged.postValue(false)

            }
        }
    }



    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")
        this.videoModel = videoModel
        videoTitleChanged.postValue(videoModel.title)
        getFavFromDb()
        registerVideo(videoModel.entityId)
    }

    private fun findVideoHashInRelatedVideos(videoHash: String): Int {
        relativeVideos.value?.forEachIndexed { index, video ->
            video.videoHash?.let {
                if (it == videoHash)
                    return index
            }
        }
        return -1
    }


    private fun handleVideoError(errorCode: Int) {
        when (errorCode) {
            HttpURLConnection.HTTP_UNAUTHORIZED -> {
//                refreshTokenAndSetMediaSource()
                refreshTokenChecking()
            }
            else -> {
                eventManager.videoErrorEvent()
                errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
            }
        }
    }

    private fun refreshTokenAndSetMediaSource() {
        val token = videoRepositoryUseCase.getToken()
        refreshTokenJob = viewModelScope.launch {
            when (val result =
                videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    if (result.data != token) {

                    }
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun refreshTokenChecking() {
        if (::refreshTokenJob.isInitialized) {
            if (!refreshTokenJob.isActive) {
                refreshTokenAndSetMediaSource()
            }
        } else {
            refreshTokenAndSetMediaSource()
        }
    }

    fun pauseVideo() {
        lastRegisterJob?.cancel()
        videoIsPlaying.postValue(false)
    }

    fun resumeVideo() {
        val needSubscribe = needSubscription.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoModel.entityId)
            }
        }
    }

    fun isVideoLoading(): Boolean = videoIsLoading.value == true

    /**
     * Relative videos
     */
    fun isRelatedVideosLoading(): Boolean = relativeVideosLoading.value == true
    fun isRelatedFirstPage(): Boolean = relativeVideosPageNumber == 1

    private fun registerAndGetRelativeVideos() {

        // Its important to run getRelativeVideos firstly and then  registerVideo
        viewModelScope.launch {
            getRelativeVideos()
            registerVideo(videoModel.entityId)
        }
    }

    fun updateRelatedVideos() {
        viewModelScope.launch { getRelativeVideos() }
    }

    private suspend fun getRelativeVideos() {
        relativeVideosPageNumber = 1

        if (!hasMoreRelatedVideo)
            return

        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        relativeEmptyState.postValue(EmptyStateCause.None)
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
//                    handleNoRelatedVideo()
                }
            is Result.Error -> {
                handleNoRelatedVideo(result.error)
            }
        }
    }

    private fun handleNoRelatedVideo(error: Error? = null) {
        if (relativeVideosPageNumber == 1) {
            relativeEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreRelatedVideo = false
        }
    }

    fun registerVideo(entityId: Long) {
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (val result = videoRepositoryUseCase.registerVideoForStream(
                entityId,
                BuildConfig.FLAVOR
            )) {
                is Result.Success -> {
                    sendPlayVideoEvent(videoModel.title)
                    needSubscription.postValue(false)
                    needRegisterAgain.value = false
                    hlsStream.value = result.data
                }
                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }
                        Error.AccessDenied -> {
                            pauseVideo()
                            needSubscription.postValue(true)
                            val needDialog: Boolean =
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                        }
                        else -> {
                            needRegisterAgain.postValue(true)
                            eventManager.videoErrorEvent()
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
                        }
                    }
                }
            }
            videoIsLoading.postValue(false)
        }
    }


    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        Logger.d("paymentUri is :  ${paymentUri.toString()} ")
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        val entityId: String? = paymentUri?.getQueryParameter("entityId")
        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let {
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
            }
            sendIsBoughtSubscription()
            if (::videoModel.isInitialized) {
                setVideo(videoModel)
            } else {
                entityId?.let {
                    getVideoData(entityId.toLong())
                }
            }

            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else {
            sendPaymentIsNotSuccessful()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
        }

    }

    /**
     * Fav & unFav
     */

    fun switchFavStatus() {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.please_wait)
            return
        }

        if (::videoModel.isInitialized) {
            if (isVideoFaved())
                removeFromFavourites()
            else
                addToFavourites()
        }
    }

    private fun addToFavourites() {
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
        viewModelScope.launch {
            startLoading()
            when (val result =
                favouriteRepositoryUseCase.removeFromFavourites(
                    videoModel.entityId,
                    videoModel.postId
                )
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
        eventManager.playVideoEvent(title)
        viewModelScope.launch {
            videoRepositoryUseCase.createPlayEvent(videoModel.entityId, videoModel.postId)
        }
    }

    fun sendOpenSubscriptionFromSinglePage() {
        eventManager.openSubscriptionFromSinglePage()

    }

    private fun sendClickOnFave(title: String) {
        eventManager.clickOnFave(title)
    }

    fun sendClickOnShare() {
        eventManager.clickOnShare(getVideoTitle())
    }

    fun sendClickOnVideo(title: String , type:ProductType) {
        eventManager.clickOnVideo(title,type)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }


}