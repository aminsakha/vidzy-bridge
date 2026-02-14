package ir.vidzy.app.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.analytics.PlaybackStatsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.CreatePlayEventUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject


@HiltViewModel
class PlayVideoViewModel @Inject constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val createPlayEventUseCase: CreatePlayEventUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val saveSubscriptionTimeEndsUseCase: SaveSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val eventManager: EventManager,
    val tokenRefresher: TokenRefresher
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null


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


    var hlsStream: MutableLiveData<Stream?> = MutableLiveData()
    var adsActionLink: MutableLiveData<String?> = MutableLiveData()
    var activeSkippAdsButton: MutableLiveData<Boolean> = MutableLiveData()
    var halfDurationOfVideo: Long? = null
    private var publishMiddleSent = false
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()

    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchTimeStatsListener: PlaybackStatsListener? = null
    private var watchTimeStatsPlayer: SimpleExoPlayer? = null
    private var finalWatchTimeSent = false

    var isAdVideo: Boolean = false
    lateinit var videoStream: Stream
    val isVideoStreamInitialized get() = this::videoStream.isInitialized

    var skippTimer: Job? = null
    val remainedSkippTime: MutableLiveData<Int> = MutableLiveData()
    val newVideoIsReady: MutableLiveData<Boolean> = MutableLiveData()


    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    val playerType: MutableLiveData<PlayerType> = MutableLiveData()

    var challengeVideoId: Long? = null

    val isVideoModelInitialized get() = ::videoModel.isInitialized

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


    fun getVideoTitle(): String = if (isVideoModelInitialized) videoModel.title else ""

    fun getVideoImage(): String? = if (isVideoModelInitialized) videoModel.image else ""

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
                registerVideo(videoModel.entityId)
            }
        }

        if (isAdVideo)
            hlsVideoPlayer?.play()
    }

    fun attachWatchTimeStatsListener(player: ExoPlayer?) {
        clearWatchTimeStatsListener()
        if (!isOnlinePlayer() || player !is SimpleExoPlayer) return

        watchTimeStatsListener = PlaybackStatsListener(false, null)
        watchTimeStatsPlayer = player
        player.addAnalyticsListener(watchTimeStatsListener!!)
    }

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

    private fun getListenTimeSeconds(statsListener: PlaybackStatsListener?): Int? {
        val stats = statsListener?.combinedPlaybackStats ?: return null
        val seconds = TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs)
        return seconds.toInt()
    }

    private fun sendFinalWatchTime() {
        Log.d("sendFinalWatchTime", "sendFinalWatchTime: $finalWatchTimeSent ")
        if (finalWatchTimeSent) return

        val entityId = if (isVideoModelInitialized) videoModel.entityId else challengeVideoId
        if (entityId == null) return

        val seconds = getListenTimeSeconds(watchTimeStatsListener)
        if (seconds == null || seconds <= 0) return

        finalWatchTimeSent = true
        watchTimeScope.launch {
            when (val result = saveWatchTimeUseCase(entityId, seconds.toLong(), BuildConfig.FLAVOR)) {
                is Result.Success -> Logger.d("javad", "final watch time sent: ${result.data}")
                is Result.Error -> Logger.d("javad", "final watch time send failed: ${result.error}")
            }
        }
    }

    private fun clearWatchTimeStatsListener() {
        watchTimeStatsPlayer?.let { player ->
            watchTimeStatsListener?.let { listener ->
                player.removeAnalyticsListener(listener)
            }
        }
        watchTimeStatsListener = null
        watchTimeStatsPlayer = null
    }


    /**
     * send events
     */


    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)

        val entityId = if (isVideoModelInitialized) videoModel.entityId
        else challengeVideoId ?: 0

        val postId = if (isVideoModelInitialized) videoModel.postId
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

    fun getNextVideo() {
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
        sendFinalWatchTime()
        clearWatchTimeStatsListener()
        skippTimer?.cancel()
    }
}
