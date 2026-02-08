package ir.vidzy.tv.videoPlayer

import android.net.Uri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.ExoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.CreatePlayEventUseCase
import ir.vidzy.domain.usecase.video.GetFilmWatchTimeIntervalUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoPlayerViewModel @Inject constructor(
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
) : BaseViewModel<VideoPlayerViewModel.State, VideoPlayerViewModel.Event>(State()) {

    data class State(
        val video: VideoModel? = null,
        val offlineVideo: VideoModel? = null,
        var hlsVideoPlayer: ExoPlayer? = null,
        val currentPosition: Long = 0L,
        val videoTitleChanged: String = "",
        val hlsStream: Stream? = null,
        val halfDurationOfVideo: Long? = null,
        val totalWatchedTime: Long = 0,
        val sentWatchTime: Long = 0,
        val remainedSkippTime: Int? = null,
        val playerType: PlayerType = PlayerType.ONLINE,
        val videoIsPlaying: Boolean = false,
        val needRegisterAgain: Boolean = false,
        val needWatchingPremiumService: Boolean = false,
        val needRegisterPremiumService: Boolean = false,
        val needInformationDialog: Boolean = false,
        val isUsingIranianIp: Boolean = false,
        val activeSkippAdsButton: Boolean = false,
        val publishMiddleSent: Boolean = false,
        val videoIsDownloading: Boolean = false,
        val isAdVideo: Boolean = false,
        val getNextVideoState: UiState<Video> = UiState.NotLoaded,
        val registerVideoState: UiState<Stream> = UiState.NotLoaded
    )

    sealed interface Event {
        data object NotLoggedIn : Event
        data class Toast(val message: KidzyToastModel) : Event
    }

    fun initExo(hlsVideoPlayer: ExoPlayer) {
        setState {
            copy(
                hlsVideoPlayer = hlsVideoPlayer
            )
        }
    }

    private fun getVideo() = currentState.video!!

    private fun getHlsVideoPlayer() = currentState.hlsVideoPlayer


    // jobs
    private var lastRegisterJob: Job? = null
    private var premiumTimerJob: Job? = null
    var skippTimer: Job? = null

    private val ACTIVE_SKIP_ADS_INTERVAL = 10000

    val newVideoIsReady: MutableLiveData<Boolean> = MutableLiveData()

    enum class PlayerType {
        ONLINE, OFFLINE
    }


    init {
        setState {
            copy(
                needRegisterAgain = false,
                videoIsDownloading = false
            )
        }
    }


    /**
     * player type
     */
    fun setPlayerType(playerType: PlayerType) {
        setState { copy(playerType = playerType) }
    }

    fun isOnlinePlayer(): Boolean =
        currentState.playerType.let { it == PlayerType.ONLINE }

    private fun isUsingIranianIp() {
        if (isOnlinePlayer())
            loadResult(
                state = UiState.NotLoaded,
                call = { isUsingIranianIpUseCase() },
                result = {
                    it.onData { data ->
                        setState {
                            copy(
                                isUsingIranianIp = data
                            )
                        }
                    }
                }
            )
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


    fun getVideoTitle(): String = getVideo().title

    fun getVideoImage(): String? = getVideo().image

    fun isVideoLocked(): Boolean = getVideo().videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = getVideo().isFaved

    /**
     * Video player
     */
    private fun setVideo(videoModel: VideoModel) {
        lastRegisterJob?.cancel()

        setState {
            copy(
                video = videoModel,
                videoTitleChanged = videoModel.title,
                hlsStream = null
            )
        }

        if (isOnlinePlayer())
            registerVideo(videoModel.entityId)
        else {
            //play offline video
            setState { copy(offlineVideo = videoModel) }
        }
    }

    fun getVideoData(videoId: Long) {
        loadResult(
            state = UiState.NotLoaded,
            call = { getVideoUseCase(videoId) },
            result = {
                it.onData { data ->
                    setState {
                        copy(
                            video = data.toPresentation(),
                            needRegisterPremiumService = data.videoHash.isNullOrEmpty(),
                            videoTitleChanged = data.name
                        )
                    }
                    registerVideo(data.toPresentation().entityId)
                }
            }
        )
    }

    private fun getNextVideoData(videoId: Long) {
        loadResult(
            state = currentState.getNextVideoState,
            call = { getNextVideoUseCase(videoId) },
            result = {
                setState { copy(getNextVideoState = it) }
                it.onData { data ->
//                    needRegisterPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    setState {
                        copy(
                            video = data.toPresentation()
                        )
                    }
                }
            }
        )
    }

    private fun replayPlayer() {
        getHlsVideoPlayer()?.seekTo(0);
        getHlsVideoPlayer()?.playWhenReady = true;
    }

    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")

        setState {
            copy(
                video = videoModel,
                videoTitleChanged = videoModel.title
            )
        }
    }

    private fun saveWatchTime(desiredWatchTime: Long) {
        Logger.d("javad", "desiredWatchTime is $desiredWatchTime")
        loadResult(
            state = UiState.NotLoaded,
            call = {
                saveWatchTimeUseCase(
                    getVideo().entityId,
                    desiredWatchTime, "bazaar"
                )
            },
            result = {
                it.onData { data ->
                    Logger.d("javad", "result.data is ${data}")

                    setState {
                        copy(
                            needRegisterAgain = !data,
                            needWatchingPremiumService = !data,
                            sentWatchTime = currentState.totalWatchedTime
                        )
                    }

                    if (!data) {
                        premiumTimerJob?.cancel()
                    }
                }
                it.onError { e ->
                    Logger.d("javad", "error message is : ${e.error}")
                }
            }
        )
    }

    fun pauseVideo() {
        lastRegisterJob?.cancel()
        setState { copy(videoIsPlaying = false) }
        getHlsVideoPlayer()?.pause()
    }

    fun resumeVideo() {
        getHlsVideoPlayer()?.play()
    }

    private fun registerVideo(entityId: Long, secondRegister: Boolean = false) {
        lastRegisterJob = loadResult(
            state = currentState.registerVideoState,
            call = {
                registerVideoForStreamUseCase(
                    entityId,
                    "bazaar"
                )
            },
            result = {
                setState { copy(registerVideoState = it) }
                it.onData { data ->
                    getHlsVideoPlayer()?.release()
                    setState { copy(publishMiddleSent = false) }
                    newVideoIsReady.value = false
                    isUsingIranianIp()
                    if (secondRegister) {
                        setState {
                            copy(
                                hlsStream = data,
                                isAdVideo = false
                            )
                        }

                    } else {

                        setState {
                            copy(
                                needRegisterAgain = false,
                                needRegisterPremiumService = false
                            )
                        }

                        data.advertisement?.let {
                            setState {
                                copy(
                                    isAdVideo = true,
                                    hlsStream = data
                                )
                            }
//                            videoStream = result.data
                        } ?: run {
                            setState {
                                copy(
                                    isAdVideo = false
                                )
                            }
                        }
                        setState {
                            copy(
                                hlsStream = data
                            )
                        }
                        startPremiumWatchTimeTimer()

                        startPlayerWatchTimeTimer()

                        sendPlayVideoEvent(getVideoTitle())
                    }

                }
                it.onError { e ->
                    setState {
                        copy(
                            needRegisterAgain = true
                        )
                    }

                    when (e.error) {
                        Error.NotFound -> {
                            sendEvent(
                                Event.Toast(
                                    KidzyToastModel(
                                        textRes = R.string.video_play_source_error_not_found
                                    )
                                )
                            )
                        }

                        Error.AccessDenied -> {
                            pauseVideo()
                            val needDialog: Boolean =
                                getSubscriptionTimeEndsUseCase() - System.currentTimeMillis() > 0
                            if (needDialog)
                                setState {
                                    copy(
                                        needRegisterPremiumService = true,
                                        needInformationDialog = true
                                    )
                                }
                        }

                        Error.NotLoggedIn, Error.TokenExpired -> {
                            setState { copy(needRegisterAgain = true) }
                            sendEvent(Event.NotLoggedIn)
                        }

                        else -> {
                            sendEvent(
                                Event.Toast(
                                    KidzyToastModel(
                                        textRes = R.string.video_play_source_error
                                    )
                                )
                            )
                            eventManager.videoErrorEvent()
                        }
                    }
                }
            }
        )
    }

    private fun startPremiumWatchTimeTimer() {
        premiumTimerJob?.cancel()
        premiumTimerJob = premiumTimer(1000, getFilmWatchTimeInterval() * 60000) {
            Logger.d(
                "javad",
                "startPremiumTimer is trig , watch is : ${currentState.totalWatchedTime} and hlsWatchTime is :  ${currentState.sentWatchTime}"
            )
            saveWatchTime(currentState.totalWatchedTime - currentState.sentWatchTime)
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

    private fun startPlayerWatchTimeTimer(
        delayMillis: Long = 0,
        repeatMillis: Long = 1000
    ) = viewModelScope.launch {
        delay(delayMillis)
        if (repeatMillis > 0) {
            while (true) {
                getHlsVideoPlayer()?.let {
                    Logger.d("javad", "player is counting ... ")
                    if (it.isPlaying) {
                        setState {
                            copy(totalWatchedTime = totalWatchedTime + 1)
                        }

                        currentState.halfDurationOfVideo?.let { halfDurationOfVideo ->
                            getHlsVideoPlayer()?.currentPosition?.let { currentPosition ->

                                if (currentState.isAdVideo && currentPosition > ACTIVE_SKIP_ADS_INTERVAL) {
                                    // active skipp ads button
                                    if (!currentState.activeSkippAdsButton)
                                        setState { copy(activeSkippAdsButton = true) }
                                }

                                if (!currentState.isAdVideo) {
                                    Logger.d(
                                        "durationEvents",
                                        "currentPosition is : ${currentPosition / 1000} and halfDurationOfVideo is : $halfDurationOfVideo"
                                    )
                                    if (halfDurationOfVideo / 2 == currentPosition / 1000) {
                                        send25PercentIsWatched(getVideo().title)
                                    }

                                    if (halfDurationOfVideo == currentPosition / 1000) {
                                        send50PercentIsWatched(getVideo().title)
                                    }

                                    if ((halfDurationOfVideo * 1.5).toLong() == currentPosition / 1000) {
                                        send75PercentIsWatched(getVideo().title)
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
            if (currentState.video != null) {
                setVideo(getVideo())
            } else {
                entityId?.let {
                    getVideoData(entityId.toLong())
                }
            }
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.subscription_plan_activated
                    )
                )
            )
        } else {
            sendPaymentIsNotSuccessful()
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.subscription_plan_canceled
                    )
                )
            )
        }

    }

    fun releaseExo() {
        getHlsVideoPlayer()?.release()
    }


    fun getNextVideo() {
        if (currentState.isAdVideo) {
            if (currentState.hlsStream != null) {
                currentState.hlsStream?.advertisement?.videoHash?.let {
                    sendEndAdsEvent(it)
                }
                viewModelScope.launch {
//                            delay(1500)
                    setState { copy(isAdVideo = false) }
                }

                setState {
                    copy(
                        hlsStream = currentState.hlsStream
                    )
                }

            }
        } else {
            // play next video
            sendEndVideoEvent()
            getNextVideoData(getVideo().entityId)
        }
    }

    fun setSkippTimer() {
        if (currentState.hlsStream != null && currentState.hlsStream!!.advertisement!!.isSkippable) {
            var spendTime = 0
            val skipAfterInSeconds = currentState.hlsStream!!.advertisement!!.skipAfterInSeconds
            setState {
                copy(
                    remainedSkippTime = skipAfterInSeconds
                )
            }
            Logger.d("setSkippTimer_javad", "skipAfterInSeconds $skipAfterInSeconds")
            skippTimer =
                premiumTimer(1500, 1000) {
                    spendTime += 1
                    if (currentState.hlsStream!!.advertisement!!.skipAfterInSeconds.toLong() > 0) {
                        Logger.d("setSkippTimer_javad", "spendTime $spendTime")

                        setState {
                            copy(
                                remainedSkippTime = skipAfterInSeconds - spendTime
                            )
                        }
                        if (skipAfterInSeconds == spendTime)
                            skippTimer?.cancel()
                    }
                }
        }

    }

    fun skipAds() {
        setState {
            copy(
                isAdVideo = false,
                hlsStream = currentState.hlsStream
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        skippTimer?.cancel()
    }


    /**
     * send events
     */

    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)
        viewModelScope.launch {
            createPlayEventUseCase(getVideo().entityId, getVideo().postId)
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

}