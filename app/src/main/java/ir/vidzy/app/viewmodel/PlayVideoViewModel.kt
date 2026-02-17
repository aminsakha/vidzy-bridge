package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.ExoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.CreatePlayEventUseCase
import ir.vidzy.domain.usecase.video.GetFilmWatchTimeIntervalUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PlayVideoViewModel @Inject constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val createPlayEventUseCase: CreatePlayEventUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getFilmWatchTimeIntervalUseCase: GetFilmWatchTimeIntervalUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val saveSubscriptionTimeEndsUseCase: SaveSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val eventManager: EventManager,
    val tokenRefresher: TokenRefresher
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    private val ACTIVE_SKIP_ADS_INTERVAL = 10000

    lateinit var videoUiModel: VideoUiModel
    val video: MutableLiveData<VideoUiModel> = MutableLiveData()
    var offlineVideo: MutableLiveData<VideoUiModel> = MutableLiveData()

    val videoIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()
    var needRegisterAgain: MutableLiveData<Boolean> = MutableLiveData()


    val needWatchingPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needRegisterPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val isUsingIranianIp: MutableLiveData<Boolean> = MutableLiveData()


    val hlsControllerIsVisible: MutableLiveData<Boolean> = MutableLiveData()
    var hlsVideoPlayer: ExoPlayer? = null


    var hlsStream: MutableLiveData<Stream?> = MutableLiveData()
    var adsActionLink: MutableLiveData<String?> = MutableLiveData()
    var activeSkippAdsButton: MutableLiveData<Boolean> = MutableLiveData()
    var halfDurationOfVideo: Long? = null
    private var publishMiddleSent = false
    private var publishMiddleJob: Job? = null


    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()

    val finishedFreemiumStatus: MutableLiveData<Boolean> = MutableLiveData()


    /*    private enum class SingleActivityType { ONLINE, OFFLINE }

        private var activityType: SingleActivityType = SingleActivityType.ONLINE*/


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


    val playerType: MutableLiveData<PlayerType> = MutableLiveData()

    var challengeVideoId: Long? = null

    val isVideoModelInitialized get() = ::videoUiModel.isInitialized

    enum class PlayerType {
        ONLINE, OFFLINE
    }

    fun setChallengeVideoId(challengeVideoId: Long) {
        this.challengeVideoId = challengeVideoId
        registerVideo(challengeVideoId)
    }

    init {
        videoIsDownloading.value = false
        needRegisterAgain.value = false
    }


    /**
     * player type
     */
    fun setPlayerType(playerType: PlayerType) {
        this.playerType.value = playerType
    }

    fun isOnlinePlayer(): Boolean =
        this.playerType.value?.let { it == PlayerType.ONLINE } ?: run { true }

    private fun isUsingIranianIp() {
        if (isOnlinePlayer())
            viewModelScope.launch {
                when (val result = isUsingIranianIpUseCase()) {
                    is Result.Success -> {
                        isUsingIranianIp.value = result.data
                    }

                    is Result.Error -> {

                    }
                }
            }
    }

    fun setSingleActivityType(activityType: String) {
        /*        when (activityType) {
                    SingleVideoActivity.ONLINE_PLAYER_TYPE -> {
                        this.activityType = SingleActivityType.ONLINE
                    }

                    SingleVideoActivity.OFFLINE_PLAYER_TYPE -> {
                        this.activityType = SingleActivityType.OFFLINE
                    }
                }*/
    }


    fun getVideoTitle(): String = if (isVideoModelInitialized) videoUiModel.title else ""

    fun getVideoImage(): String? = if (isVideoModelInitialized) videoUiModel.image else ""

    fun isVideoLocked(): Boolean = videoUiModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoUiModel.isFaved

    /**
     * Video player
     */
    fun setVideo(videoUiModel: VideoUiModel) {
        lastRegisterJob?.cancel()
        stopLoading()
        videoIsLoading.value = false

        hlsStream.value = null

        this.videoUiModel = videoUiModel

        videoTitleChanged.value = videoUiModel.title
        if (isOnlinePlayer())
            registerVideo(videoUiModel.entityId)
        else {
            //play offline video
            offlineVideo.value = videoUiModel
        }


    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = getVideoUseCase(videoId)) {
                is Result.Success -> {
                    needRegisterPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun getNextVideoData(videoId: Long) {
        startLoading()
        viewModelScope.launch {
            when (val result =
                getNextVideoUseCase(videoId).also { stopLoading() }) {
                is Result.Success -> {
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {
                }
            }
        }
    }


    private fun replayPlayer() {
        hlsVideoPlayer?.seekTo(0);
        hlsVideoPlayer?.playWhenReady = true;
    }

    private fun playNextVideo(videoUiModel: VideoUiModel) {
        Logger.d("update video model, title is: ${videoUiModel.title}")
        this.videoUiModel = videoUiModel
        videoTitleChanged.postValue(videoUiModel.title)
    }

    private fun saveWatchTime(desiredWatchTime: Long) {
        Logger.d("javad", "desiredWatchTime is $desiredWatchTime")
        viewModelScope.launch {
            when (val result = saveWatchTimeUseCase(
                if (isVideoModelInitialized) videoUiModel.entityId else challengeVideoId ?: 0,
                desiredWatchTime, BuildConfig.FLAVOR
            )
            ) {
                is Result.Success -> {
                    Logger.d("javad", "result.data is ${result.data}")
                    sentWatchTime = totalWatchedTime
                    needWatchingPremiumService.value = !result.data
                    needRegisterAgain.value = !result.data
                    if (!result.data) {
                        premiumTimerJob?.cancel()

                    }

                }

                is Result.Error -> {
                    Logger.d("javad", "error message is : ${result.error}")
                }
            }

        }

    }


    fun pauseVideo() {
        lastRegisterJob?.cancel()
        videoIsPlaying.postValue(false)
        hlsVideoPlayer?.pause()
    }

    fun resumeVideo() {
        val needSubscribe = needRegisterPremiumService.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (isVideoModelInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoUiModel.entityId)
            }
        }

        if (isAdVideo)
            hlsVideoPlayer?.play()
    }

    fun isVideoLoading(): Boolean = videoIsLoading.value == true


    fun registerVideo(entityId: Long, secondRegister: Boolean = false) {
        startLoading()
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (val result = registerVideoForStreamUseCase(
                entityId,
                BuildConfig.FLAVOR
            ).also {
                newVideoIsReady.value = true
                stopLoading()
            }) {
                is Result.Success -> {
                    hlsVideoPlayer?.release()
                    publishMiddleSent = false
                    newVideoIsReady.value = false
                    isUsingIranianIp()
                    if (secondRegister) {
                        isAdVideo = false
                        hlsStream.value = result.data
                    } else {
                        needRegisterPremiumService.postValue(false)
                        needRegisterAgain.value = false


                        result.data.advertisement?.let {
                            isAdVideo = true
                            videoStream = result.data
                        } ?: kotlin.run {
                            isAdVideo = false
                        }
                        hlsStream.value = result.data

                        startPremiumWatchTimeTimer()

                        startPlayerWatchTimeTimer()

                        sendPlayVideoEvent(getVideoTitle())
                    }

                }

                is Result.Error -> {
                    needRegisterAgain.postValue(true)
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                            pauseVideo()
                            val needDialog: Boolean =
                                getSubscriptionTimeEndsUseCase() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                            needRegisterPremiumService.value = true

                        }

                        Error.NotLoggedIn, Error.TokenExpired -> {
                            stopLoading()
                            videoIsLoading.value = false
                            needRegisterAgain.postValue(true)
                        }

                        else -> {
                            eventManager.videoErrorEvent()
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
                        }
                    }
                }
            }
            videoIsLoading.postValue(false)
        }
    }

    private fun startPremiumWatchTimeTimer() {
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

                                if (isAdVideo && currentPosition > ACTIVE_SKIP_ADS_INTERVAL) {
                                    // active skipp ads button
                                    if (activeSkippAdsButton.value == false)
                                        activeSkippAdsButton.value = true
                                }

                                if (!isAdVideo) {
                                    Logger.d(
                                        "durationEvents",
                                        "currentPosition is : ${currentPosition / 1000} and halfDurationOfVideo is : $halfDurationOfVideo"
                                    )
                                    if (halfDurationOfVideo / 2 == currentPosition / 1000 && isVideoModelInitialized) {
                                        send25PercentIsWatched(videoUiModel.title)
                                    }

                                    if (halfDurationOfVideo == currentPosition / 1000 && isVideoModelInitialized) {
                                        send50PercentIsWatched(videoUiModel.title)
                                    }

                                    if ((halfDurationOfVideo * 1.5).toLong() == currentPosition / 1000 && isVideoModelInitialized) {
                                        send75PercentIsWatched(videoUiModel.title)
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

    private fun getFilmWatchTimeInterval() = getFilmWatchTimeIntervalUseCase()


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
                saveSubscriptionTimeEndsUseCase(it.toInt() * 1000L)
            }
            sendIsBoughtSubscription()
            if (isVideoModelInitialized) {
                setVideo(videoUiModel)
                setVideo(videoUiModel)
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
     * send events
     */


    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)

        val entityId = if (isVideoModelInitialized) videoUiModel.entityId
        else challengeVideoId ?: 0

        val postId = if (isVideoModelInitialized) videoUiModel.postId
        else 0

        viewModelScope.launch {
            createPlayEventUseCase(
                entityId = entityId,
                postId = postId
            )
        }
    }

    fun sendEndVideoEvent() {
        eventManager.videoEndEvent()
    }

    fun sendEndAdsEvent(videoHash: String) {
        eventManager.endAdsSinglePage(videoHash)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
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

    fun send25PercentIsWatched(title: String) {
        eventManager.percent25IsWatched(title)
    }

    fun send50PercentIsWatched(title: String) {
        eventManager.percent50IsWatched(title)
    }

    fun send75PercentIsWatched(title: String) {
        eventManager.percent75IsWatched(title)
    }


    fun releaseExo() {
        hlsVideoPlayer?.release()
    }

    fun getNextVideo(context: Context) {
        if (isAdVideo) {
            if (isVideoStreamInitialized) {
                hlsStream?.value?.advertisement?.videoHash?.let {
                    sendEndAdsEvent(it)
                }
                viewModelScope.launch {
                    isAdVideo = false
                }
                hlsStream.value = videoStream

            }
        } else {
            // play next video
            sendEndVideoEvent()
            getNextVideoData(videoUiModel.entityId)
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
