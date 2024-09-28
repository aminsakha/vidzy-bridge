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
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.IpAddressRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PlayVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val ipAddressRepositoryUseCase: IpAddressRepositoryUseCase,
    private val eventManager: EventManager,
    val tokenRefresher: TokenRefresher
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    private val ACTIVE_SKIP_ADS_INTERVAL = 10000

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()
    var offlineVideo: MutableLiveData<VideoModel> = MutableLiveData()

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


    var hlsStream: MutableLiveData<Stream> = MutableLiveData()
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

    enum class PlayerType {
        ONLINE, OFFLINE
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
                when (val result = ipAddressRepositoryUseCase.isUsingIranianIp()) {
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

        this.videoModel = videoModel

        videoTitleChanged.value = videoModel.title
        if (isOnlinePlayer())
            registerVideo(videoModel.entityId)
        else {
            //play offline video
            offlineVideo.value = videoModel
        }


    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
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
                videoRepositoryUseCase.getNextVideo(videoId).also { stopLoading() }) {
                is Result.Success -> {
//                    needRegisterPremiumService.value = result.data.videoHash.isNullOrEmpty()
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

    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")
        this.videoModel = videoModel
        videoTitleChanged.postValue(videoModel.title)
    }

    private fun saveWatchTime(desiredWatchTime: Long) {
        Logger.d("javad", "desiredWatchTime is $desiredWatchTime")
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.saveWatchTime(
                videoModel.entityId,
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
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoModel.entityId)
            }
        }

        if (isAdVideo)
            hlsVideoPlayer?.play()
    }

    fun isVideoLoading(): Boolean = videoIsLoading.value == true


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
        startLoading()
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (val result = videoRepositoryUseCase.registerVideoForStream(
                entityId,
                BuildConfig.FLAVOR
            ).also {
                newVideoIsReady.value = true
                stopLoading()
            }) {
                is Result.Success -> {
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
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                            needRegisterPremiumService.value = true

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


    fun getSavedMobileNumber() = profileRepositoryUseCase.getSavedMobileNumber()


    fun getNextVideo(context: Context) {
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