package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.ExoPlayer
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import com.tonyodev.fetch2.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toDomain
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
    val tokenRefresher: TokenRefresher
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()
    var offlineVideo: MutableLiveData<VideoModel> = MutableLiveData()

    val videoIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()
    var needRegisterAgain: MutableLiveData<Boolean> = MutableLiveData()


    val needWatchingPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needRegisterVideoPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needDownloadPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val hlsControllerIsVisible: MutableLiveData<Boolean> = MutableLiveData()
    var hlsVideoPlayer: ExoPlayer? = null


    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true


    var hlsStream: MutableLiveData<Stream> = MutableLiveData()
    var adsActionLink: MutableLiveData<String?> = MutableLiveData()
    var activeSkippAdsButton: MutableLiveData<Boolean> = MutableLiveData()
    var halfDurationOfVideo: Long? = null
    private var publishMiddleSent = false
    private var publishMiddleJob: Job? = null


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()


    val isVideoExitInDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val isNotCompletedVideo: MutableLiveData<Boolean> = MutableLiveData()
    val isDownloadedVideo: MutableLiveData<Boolean> = MutableLiveData()

    var isPermitToDownload: MutableLiveData<Boolean> = MutableLiveData()
    var downloadVideoSize: Long = 0

    private enum class SingleActivityType { ONLINE, OFFLINE }

    private var activityType: SingleActivityType = SingleActivityType.ONLINE


    private var premiumTimerJob: Job? = null
    private var totalWatchedTime: Long = 0
    private var sentWatchTime: Long = 0

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    var isAdVideo: Boolean = false
    lateinit var videoStream: Stream
    val isVideoStreamInitialized get() = this::videoStream.isInitialized

    var skippTimer: Job? = null
    val remainedSkippTime: MutableLiveData<Int> = MutableLiveData()
    val newVideoIsReady: MutableLiveData<Boolean> = MutableLiveData()


    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    val isMyketType = BuildConfig.FLAVOR == "myket"


    val finishedFreemiumStatus: MutableLiveData<FinishedFreemiumState> = MutableLiveData()

    enum class FinishedFreemiumState {
        FINISHED_MOVIE, FINISHED_EPISODE
    }


    init {
        videoIsDownloading.value = false
        needRegisterAgain.value = false
        isNotCompletedVideo.value = false
    }

    fun setSingleActivityType(activityType: String) {
        when (activityType) {
            SingleVideoActivity.ONLINE_PLAYER_TYPE -> {
                this.activityType = SingleActivityType.ONLINE
            }

            SingleVideoActivity.OFFLINE_PLAYER_TYPE -> {
                this.activityType = SingleActivityType.OFFLINE
            }
        }
    }


    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved


    fun isLoggedIn() = profileRepositoryUseCase.isLoggedIn()

    /**
     * Video player
     */
    fun setVideo(videoModel: VideoModel) {
        lastRegisterJob?.cancel()
        stopLoading()
        videoIsLoading.value = false

        hlsStream.value = null

        if (activityType == SingleActivityType.ONLINE) {
            this.videoModel = videoModel

            videoTitleChanged.value = videoModel.title
            getFavFromDb()

            // reload related videos
            relativeVideosPageNumber = 1
            hasMoreRelatedVideo = true
            relativeVideos.value?.clear()


            registerAndGetRelativeVideos()


        } else {

            this.videoModel = videoModel
            videoTitleChanged.value = videoModel.title
            this.offlineVideo.value = videoModel
        }
    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needRegisterVideoPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun getNextVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getNextVideo(videoId)) {
                is Result.Success -> {
                    needRegisterVideoPremiumService.value = result.data.videoHash.isNullOrEmpty()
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
                if (playList.isNotEmpty())
                    playList[0]
                else null
            }

            nextVideo?.let {
                playNextVideo(nextVideo)
            } ?: kotlin.run {
                // exit fullscreen and stop loading
                videoIsLoading.value = false
                videoIsPlaying.value = false
                replayPlayer()
                fullscreenStateChanged.postValue(false)

            }
        }
    }

    private fun replayPlayer() {
        hlsVideoPlayer?.seekTo(0);
        hlsVideoPlayer?.playWhenReady = true;
    }

    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")
        this.videoModel = videoModel
        videoTitleChanged.postValue(videoModel.title)
        getFavFromDb()
    }

    private fun saveWatchTime(desiredWatchTime: Long) {
        Logger.d("javad", "desiredWatchTime is $desiredWatchTime")
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.saveWatchTime(
                videoModel.entityId,
                desiredWatchTime, BuildConfig.FLAVOR
            )
            ) {
                is Result.Success -> {
                    Logger.d("javad", "result.data is ${result.data}")
                    sentWatchTime = totalWatchedTime
                    needWatchingPremiumService.value = !result.data
                    if (!result.data)
                        premiumTimerJob?.cancel()
                }

                is Result.Error -> {
                    Logger.d("javad", "error message is : ${result.error}")
                }
            }

        }

    }

    private fun findVideoHashInRelatedVideos(videoHash: String): Int {
        relativeVideos.value?.let { list ->
            if (list.isNotEmpty()) {
                list.forEachIndexed { index, video ->
                    video.videoHash?.let {
                        if (it == videoHash)
                            return index
                    }
                }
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
//                        podStreamer?.setToken(result.data)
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
        hlsVideoPlayer?.pause()
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()
        val needSubscribe = needRegisterVideoPremiumService.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoModel.entityId)
            }
        }

        if (isAdVideo)
            hlsVideoPlayer?.play()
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
            if (isDownloadedVideo.value!!) {
                offlineVideo.value = videoModel
            } else {
                if (!isMyketType) {
                    videoIsLoading.value = true
                    registerVideo(videoModel.entityId)
                }
            }
            getRelativeVideos()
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

    fun registerVideo(entityId: Long, secondRegister: Boolean = false) {

        if (!isLoggedIn()) {
            stopLoading()
            videoIsLoading.value = false
            needRegisterAgain.postValue(true)
            return
        }

        hlsVideoPlayer?.release()
        publishMiddleSent = false
        newVideoIsReady.value = false
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (val result = videoRepositoryUseCase.registerVideoForStream(
                entityId,
                BuildConfig.FLAVOR
            ).also { newVideoIsReady.value = true }) {
                is Result.Success -> {
                    if (secondRegister) {
                        isAdVideo = false
                        hlsStream.value = result.data
                    } else {
                        needRegisterVideoPremiumService.postValue(false)
                        needRegisterAgain.value = false



                        result.data.advertisement?.let {
                            isAdVideo = true
                            videoStream = result.data
                        } ?: kotlin.run {
                            isAdVideo = false
                        }
                        hlsStream.value = result.data

                        if (videoModel.type == ProductType.Film)
                            startPremiumTimer()

                        startPlayerWatchTimeTimer()

                        sendPlayVideoEvent(getVideoTitle())
                    }

                }

                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                            pauseVideo()
                            val needDialog: Boolean =
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                            needRegisterVideoPremiumService.value = true

                        }

                        Error.FinishedEpisodeFreemium -> {
                            pauseVideo()
                            needRegisterAgain.postValue(true)
                            finishedFreemiumStatus.value = FinishedFreemiumState.FINISHED_EPISODE
                        }

                        Error.FinishedMovieFreemium -> {
                            pauseVideo()
                            needRegisterAgain.postValue(true)
                            finishedFreemiumStatus.value = FinishedFreemiumState.FINISHED_MOVIE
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

    private fun startPremiumTimer() {
        premiumTimerJob?.cancel()
        premiumTimerJob = premiumTimer(1000, getFilmWatchTimeInterval() * 60000) {
            Logger.d(
                "javad",
                "startPremiumTimer is trig , watch is : $totalWatchedTime and hlsWatchTime is :  $sentWatchTime"
            )
            saveWatchTime(totalWatchedTime - sentWatchTime)
        }
    }

    private inline fun premiumTimer(
        delayMillis: Long = 0,
        repeatMillis: Long = 20000,
        crossinline action: () -> Unit
    ) = viewModelScope.launch {
        delay(delayMillis)
        if (repeatMillis > 0) {
            while (true) {
                action()
                delay(repeatMillis)
            }
        } else {
            action()
        }
    }

    private inline fun startPlayerWatchTimeTimer(
        delayMillis: Long = 0,
        repeatMillis: Long = 1000
    ) = viewModelScope.launch {
        delay(delayMillis)
        if (repeatMillis > 0) {
            while (true) {
                hlsVideoPlayer?.let {
                    Logger.d("javad", "player is counting ... ")
                    if (it.isPlaying) {
                        totalWatchedTime += 1

                        halfDurationOfVideo?.let { halfDurationOfVideo ->
                            hlsVideoPlayer?.currentPosition?.let { currentPosition ->
                                if (!isAdVideo && currentPosition / 1000 > halfDurationOfVideo) {
                                    publishMiddleViewEvent()
                                }

                                if (isAdVideo && currentPosition > 10000) {
                                    // active skipp ads button
                                    if (activeSkippAdsButton.value == false)
                                        activeSkippAdsButton.value = true
                                }

                                //firebase events
                                if (!isAdVideo) {
                                    Logger.d(
                                        "durationEvents",
                                        "currentPosition is : ${currentPosition / 1000} and halfDurationOfVideo is : $halfDurationOfVideo"
                                    )
                                    if (halfDurationOfVideo / 2 == currentPosition / 1000) {
                                        send25PercentIsWatched(videoModel.title)
                                    }

                                    if (halfDurationOfVideo == currentPosition / 1000) {
                                        send50PercentIsWatched(videoModel.title)
                                    }

                                    if ((halfDurationOfVideo * 1.5).toLong() == currentPosition / 1000) {
                                        send75PercentIsWatched(videoModel.title)
                                    }
                                }

                            }

                        }
                    }
                }

                delay(repeatMillis)
            }
        }
    }


    private fun getFilmWatchTimeInterval() = videoRepositoryUseCase.getFilmWatchTimeInterval()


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
                favouriteRepositoryUseCase.addToFavourites(
                    videoModel.entityId,
                    videoModel.postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.insertFav(videoModel.postId)
                    sendClickOnFave(title = getVideoTitle())
                    messageEvent.value =
                        MessageEvent(textRes = R.string.video_added_to_favourite)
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

    fun sendStartDownloadVideo() {
        if (::videoModel.isInitialized) {
            eventManager.sendDownloadStart(videoModel.title)
        }
    }

    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)
        viewModelScope.launch {
            videoRepositoryUseCase.createPlayEvent(videoModel.entityId, videoModel.postId)
        }
    }

    fun publishMiddleViewEvent() {
        if (!publishMiddleSent) {
            publishMiddleSent = true
            publishMiddleJob = viewModelScope.launch {
                delay(2000)
                Log.d("playertest", "publishMiddleViewEvent: ")
                videoRepositoryUseCase.publishMiddleViewEvent(videoModel.entityId)
            }
        }
    }

    fun sendOpenSubscriptionFromSinglePage() {
        eventManager.openSubscriptionFromSinglePage()

    }

    private fun sendClickOnFave(title: String) {
        eventManager.clickOnFave(title)
    }

    fun sendEndVideoEvent() {
        eventManager.videoEndEvent()
    }

    fun sendEndAdsEvent(videoHash: String) {
        eventManager.endAdsSinglePage(videoHash)
    }

    fun sendClickOnShare() {
        eventManager.clickOnShare(getVideoTitle())
    }

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }

    fun sendClickOnDownloadIcon(name: String) {
        eventManager.clickOnDownloadIconSinglePage(name)
    }

    fun sendClickOnInternalDownloadIcon(name: String) {
        eventManager.clickOnInternalDownloadIconSinglePage(name)
    }

    fun sendClickOnSkippIcon(videoHash: String) {
        eventManager.clickOnSkippAdsSinglePage(videoHash)
    }

    fun sendClickOnAdsLink(link: String) {
        eventManager.clickOnAdsLinkSinglePage(link)
    }

    fun sendClickOnYesPremiumTimeDialog() {
        eventManager.clickOnYesPremiumTimeDialog()
    }

    fun sendClickOnNoPremiumTimeDialog() {
        eventManager.clickOnNoPremiumTimeDialog()
    }

    fun sendClickOnYesPremiumDownloadDialog() {
        eventManager.clickOnYesPremiumDownloadDialog()
    }

    fun sendClickOnNoPremiumDownloadDialog() {
        eventManager.clickOnNoPremiumDownloadDialog()
    }

    fun sendClickOnRelatedVideo() {
        eventManager.clickOnRelatedVideo()
    }

    fun sendClickOnPlayButtonEvent() {
        eventManager.clickOnPlayButtonEvent(videoModel.title)
    }

    fun clickOnCollectionFreemiumDialog() {
        eventManager.clickOnCollectionFreemiumDialog()
    }

    fun clickOnBuySubFreemiumDialogFilmFinished() {
        eventManager.clickOnBuySubFreemiumDialogFilmFinished()
    }

    fun clickOnFilmFreemiumDialog() {
        eventManager.clickOnFilmFreemiumDialog()
    }

    fun clickOnBuySubFreemiumDialogEpisodeFinished() {
        eventManager.clickOnBuySubFreemiumDialogEpisodeFinished()
    }

    private fun send25PercentIsWatched(title: String) {
        eventManager.percent25IsWatched(title)
    }

    private fun send50PercentIsWatched(title: String) {
        eventManager.percent50IsWatched(title)
    }

    private fun send75PercentIsWatched(title: String) {
        eventManager.percent75IsWatched(title)
    }


    fun releaseExo() {
        hlsVideoPlayer?.release()
    }

    fun getDownloadDetail() {
        viewModelScope.launch(Dispatchers.IO) {

            videoIsLoading.postValue(true)
            when (val result =
                videoRepositoryUseCase.downloadRequest(videoModel.entityId, BuildConfig.FLAVOR)
                    .also {
                        videoIsLoading.postValue(false)
                    }) {
                is Result.Success -> {
                    result.data.let {
                        isPermitToDownload.postValue(it)
                    }
                }

                is Result.Error -> {
                    Log.d("DownloadHelper", "getDownloadDetail  : msg ${result.error}")
                    isPermitToDownload.postValue(false)
                    when (result.error) {
                        Error.AccessDenied -> {
                            needDownloadPremiumService.postValue(true)
                        }

                        else -> {
                            errorEvent.postValue(result.error.toEvent())
                        }
                    }

                }
            }
        }
    }


    fun isDownloaded(videoHash: String, fetch: Fetch?) {
        var isDownloaded = false
        fetch?.getDownloadsWithStatus(Status.COMPLETED) { downloads ->
            for (download in downloads) {
                if (download.extras.getString("videoHash", "") == videoHash) {
                    isDownloaded = true
                }
            }
            isDownloadedVideo.postValue(isDownloaded)
        }
    }

    fun getSavedMobileNumber() = profileRepositoryUseCase.getSavedMobileNumber()

    /**
     * update subscription status each time main opens
     */

    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data > 0
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }

    fun getNextVideo(context: Context) {
        when (activityType) {
            SingleActivityType.ONLINE -> {
                if (isAdVideo) {
                    if (isVideoStreamInitialized) {
                        hlsStream?.value?.advertisement?.videoHash?.let {
                            sendEndAdsEvent(it)
                        }
                        viewModelScope.launch {
//                            delay(1500)
                            isAdVideo = false
                        }
                        hlsStream.value = videoStream

                    }
                } else {
                    // play next video
                    sendEndVideoEvent()
                    getNextVideoData(videoModel.entityId)
                }
            }

            SingleActivityType.OFFLINE -> {
                val fetchConfiguration: FetchConfiguration =
                    FetchConfiguration.Builder(context)
                        .setDownloadConcurrentLimit(0)
                        .enableLogging(BuildConfig.DEBUG)
                        .build()

                val fetch = Fetch.getInstance(fetchConfiguration)
                fetch.getDownloadsWithStatus(Status.COMPLETED) { downloads ->
                    for (download in downloads) {
                        if (download.extras.getString("videoHash", "") != videoModel.videoHash) {
                            setVideo(download.toDomain().toPresentation())
                            break
                        }
                    }
                }

            }
        }
    }

    fun setSkippTimer() {
        if (::videoStream.isInitialized && videoStream.advertisement!!.isSkippable) {
            var spendTime = 0
            val skipAfterInSeconds = videoStream.advertisement!!.skipAfterInSeconds
            remainedSkippTime.value = skipAfterInSeconds
            Logger.d("setSkippTimer_javad", "skipAfterInSeconds $skipAfterInSeconds")
            skippTimer =
                premiumTimer(1500, 1000) {
                    spendTime += 1
                    if (videoStream.advertisement!!.skipAfterInSeconds.toLong() > 0) {
                        Logger.d("setSkippTimer_javad", "spendTime $spendTime")
                        remainedSkippTime.value = skipAfterInSeconds - spendTime
                        if (skipAfterInSeconds == spendTime)
                            skippTimer?.cancel()
                    }
                }
        }

    }

    override fun onCleared() {
        super.onCleared()
        skippTimer?.cancel()
    }

}