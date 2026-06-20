package ir.vidzy.app.viewmodel

import androidx.annotation.OptIn
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.CreatePlayEventUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@UnstableApi
@HiltViewModel
class PlayVideoViewModel
@Inject
constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val createPlayEventUseCase: CreatePlayEventUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null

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
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()

    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchTimeStatsListener: PlaybackStatsListener? = null
    private var watchTimeStatsPlayer: ExoPlayer? = null
    private var finalWatchTimeSent = false

    var isAdVideo: Boolean = false
    lateinit var videoStream: Stream
    val isVideoStreamInitialized
        get() = this::videoStream.isInitialized

    var skippTimer: Job? = null
    val remainedSkippTime: MutableLiveData<Int> = MutableLiveData()
    val newVideoIsReady: MutableLiveData<Boolean> = MutableLiveData()

    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    val playerType: MutableLiveData<PlayerType> = MutableLiveData()

    var challengeVideoId: Long? = null

    val isVideoModelInitialized
        get() = ::videoUiModel.isInitialized

    enum class PlayerType {
        ONLINE,
        OFFLINE,
    }

    fun setChallengeVideoId(challengeVideoId: Long) {
        this.challengeVideoId = challengeVideoId
        registerVideo(challengeVideoId)
    }

    init {
        videoIsDownloading.value = false
        needRegisterAgain.value = false
    }

    /** player type */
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

                    is Result.Error -> {}
                }
            }
    }

    fun getVideoTitle(): String = if (isVideoModelInitialized) videoUiModel.title else ""

    fun getVideoImage(): String? = if (isVideoModelInitialized) videoUiModel.image else ""

    /** Video player */
    fun setVideo(videoUiModel: VideoUiModel) {
        lastRegisterJob?.cancel()
        stopLoading()
        videoIsLoading.value = false

        hlsStream.value = null

        this.videoUiModel = videoUiModel

        videoTitleChanged.value = videoUiModel.title
        if (isOnlinePlayer()) registerVideo(videoUiModel.entityId)
        else {
            // play offline video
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
                    sendVideoPlayFailEvent(result.error.message ?: "")
                    handleError(result.error)
                }
            }
        }
    }

    private fun getNextVideoData(videoId: Long) {
        startLoading()
        viewModelScope.launch {
            when (val result = getNextVideoUseCase(videoId).also { stopLoading() }) {
                is Result.Success -> {
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {}
            }
        }
    }

    fun pauseVideo() {
        lastRegisterJob?.cancel()
        videoIsPlaying.postValue(false)
        hlsVideoPlayer?.pause()
    }

    fun resumeVideo() {
        val needSubscribe = needRegisterPremiumService.value?.let { it } ?: kotlin.run { false }
        lastRegisterJob?.let {
            if (isVideoModelInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoUiModel.entityId)
            }
        }

        if (isAdVideo) hlsVideoPlayer?.play()
    }

    fun attachWatchTimeStatsListener(player: ExoPlayer?) {
        clearWatchTimeStatsListener()
        if (!isOnlinePlayer() || player !is ExoPlayer) return

        watchTimeStatsListener = PlaybackStatsListener(false, null)
        watchTimeStatsPlayer = player
        player.addAnalyticsListener(watchTimeStatsListener!!)
    }

    fun registerVideo(entityId: Long, secondRegister: Boolean = false) {
        startLoading()
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (
                val result =
                    registerVideoForStreamUseCase(entityId, BuildConfig.FLAVOR).also {
                        newVideoIsReady.value = true
                        stopLoading()
                    }
            ) {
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
                        } ?: kotlin.run { isAdVideo = false }
                        hlsStream.value = result.data

                        sendVideoStartPlayEvent()
                    }
                }

                is Result.Error -> {
                    needRegisterAgain.postValue(true)
                    when (result.error) {
                        Error.NotFound -> {
                            sendVideoPlayFailEvent("Story Not Found")
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.video_play_source_error_not_found)
                            )
                        }

                        Error.AccessDenied -> {
                            pauseVideo()
                            val needDialog: Boolean =
                                getSubscriptionTimeEndsUseCase() - System.currentTimeMillis() > 0
                            if (needDialog) needInformationDialog.value = true

                            needRegisterPremiumService.value = true
                        }

                        Error.NotLoggedIn,
                        Error.TokenExpired -> {
                            stopLoading()
                            videoIsLoading.value = false
                            needRegisterAgain.postValue(true)
                        }

                        else -> {
                            sendVideoPlayFailEvent(result.error.message ?: "")
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.video_play_source_error)
                            )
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
        crossinline action: () -> Unit,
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
        if (finalWatchTimeSent) return

        val entityId = if (isVideoModelInitialized) videoUiModel.entityId else challengeVideoId
        if (entityId == null) return

        val seconds = getListenTimeSeconds(watchTimeStatsListener)
        if (seconds == null || seconds <= 0) return

        finalWatchTimeSent = true
        watchTimeScope.launch {
            when (
                val result = saveWatchTimeUseCase(entityId, seconds.toLong(), BuildConfig.FLAVOR)
            ) {
                is Result.Success -> Unit
                is Result.Error -> Unit
            }
        }
    }

    @OptIn(UnstableApi::class)
    private fun clearWatchTimeStatsListener() {
        watchTimeStatsPlayer?.let { player ->
            watchTimeStatsListener?.let { listener -> player.removeAnalyticsListener(listener) }
        }
        watchTimeStatsListener = null
        watchTimeStatsPlayer = null
    }

    fun startTrackingPlayerProgress(player: Player) = flow {
        while (true) {
            val duration = player.duration.takeIf { it > 0 } ?: 0L
            val position = player.currentPosition
            emit(position to duration)
            delay(1000)
        }
    }

    /** send events */
    fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.PLAY_VIDEO))
    }

    fun sendVideoPlayEvent(videoProgress: AppAnalyticsEvents.PlayVideoProgress) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoPlay(
                contentTitle = video.value?.title ?: "",
                contentType = video.value?.type?.name?.lowercase() ?: "",
                videoProgress = videoProgress,
            )
        )
    }

    fun sendVideoCompleteEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.VideoComplete(
                contentTitle = video.value?.title ?: "",
                contentType = video.value?.type?.name?.lowercase() ?: "",
            )
        )
    }

    private fun sendVideoPlayFailEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.VideoPlayError(error = errorMessage))
    }

    private fun sendVideoStartPlayEvent() {
        val entityId = if (isVideoModelInitialized) videoUiModel.entityId else challengeVideoId ?: 0
        val postId = if (isVideoModelInitialized) videoUiModel.postId else 0
        viewModelScope.launch { createPlayEventUseCase(entityId = entityId, postId = postId) }
    }

    fun getNextVideo() {
        if (isAdVideo) {
            playMainVideoAfterAd()
        } else {
            // play next video
            getNextVideoData(videoUiModel.entityId)
        }
    }

    fun playMainVideoAfterAd() {
        if (!isVideoStreamInitialized) return

        skippTimer?.cancel()
        isAdVideo = false
        hlsStream.value = videoStream
    }

    fun updateAdSkipStateFromPlayerPosition(positionMs: Long) {
        val advertisement = if (isVideoStreamInitialized) videoStream.advertisement else null
        if (!isAdVideo || advertisement?.isSkippable != true) return

        val skipAfterMs = advertisement.skipAfterInSeconds.coerceAtLeast(0).toLong() * 1000L
        val remainingSeconds = ((skipAfterMs - positionMs).coerceAtLeast(0L) + 999L) / 1000L
        val remaining = remainingSeconds.toInt()

        if (remainedSkippTime.value != remaining) {
            remainedSkippTime.value = remaining
        }
    }

    fun setSkippTimer() {
        skippTimer?.cancel()
        val advertisement = if (isVideoStreamInitialized) videoStream.advertisement else null
        if (isAdVideo && advertisement?.isSkippable == true) {
            var spendTime = 0
            val skipAfterInSeconds = advertisement.skipAfterInSeconds.coerceAtLeast(0)
            remainedSkippTime.value = skipAfterInSeconds
            if (skipAfterInSeconds == 0) return
            skippTimer =
                premiumTimer(1500, 1000) {
                    spendTime += 1
                    if (advertisement.skipAfterInSeconds.toLong() > 0) {
                        remainedSkippTime.value = skipAfterInSeconds - spendTime
                        if (skipAfterInSeconds == spendTime) skippTimer?.cancel()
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
