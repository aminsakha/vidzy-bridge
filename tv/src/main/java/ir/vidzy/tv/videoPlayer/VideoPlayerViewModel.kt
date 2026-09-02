@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.vidzy.tv.videoPlayer

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.subscription.GetSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.video.GetNextVideoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.RegisterVideoForStreamUseCase
import ir.vidzy.domain.usecase.video.SaveWatchTimeUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.createImageUrl
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.model.VideoModel
import ir.vidzy.tv.common.model.toPresentation
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@HiltViewModel
class VideoPlayerViewModel
@Inject
constructor(
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    downloadCache: SimpleCache,
) : BaseViewModel<VideoPlayerViewModel.State, VideoPlayerViewModel.Event>(State(downloadCache)) {

    data class State(
        val downloadCache: SimpleCache,
        val video: VideoModel? = null,
        val offlineVideo: DownloadVideoItemModel? = null,
        var hlsVideoPlayer: ExoPlayer? = null,
        val currentPosition: Long = 0L,
        val videoTitleChanged: String = "",
        val hlsStream: Stream? = null,
        val halfDurationOfVideo: Long? = null,
        val remainedSkippTime: Int = 5,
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
        val newVideoIsReady: Boolean = false,
        val getNextVideoState: UiState<Video> = UiState.NotLoaded,
        val registerVideoState: UiState<Stream> = UiState.NotLoaded,
        val isPlay: Boolean = true,
        val controllerVisible: Boolean = true,
    ) {
        val videoImage = video?.image.createImageUrl()
        val isLoading = !newVideoIsReady
    }

    sealed interface Event {
        data object NotLoggedIn : Event

        data class Toast(val message: VidzyToastModel) : Event
    }

    fun setPlayerStatus(isPlay: Boolean) {
        setState { copy(isPlay = isPlay) }
    }

    fun setControllerStatus(isVisible: Boolean) {
        setState { copy(controllerVisible = isVisible) }
    }

    fun initExo(hlsVideoPlayer: ExoPlayer) {
        clearWatchTimeStatsListener()
        watchTimeStatsListener = PlaybackStatsListener(false, null)
        watchTimeStatsPlayer = hlsVideoPlayer
        hlsVideoPlayer.addAnalyticsListener(watchTimeStatsListener!!)
        setState { copy(hlsVideoPlayer = hlsVideoPlayer) }
    }

    private fun getVideo() = currentState.video!!

    private fun getHlsVideoPlayer() = currentState.hlsVideoPlayer

    // jobs
    private var lastRegisterJob: Job? = null
    var skippTimer: Job? = null
    val newVideoIsReady: MutableLiveData<Boolean> = MutableLiveData()
    private val watchTimeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var watchTimeStatsListener: PlaybackStatsListener? = null
    private var watchTimeStatsPlayer: ExoPlayer? = null
    private var finalWatchTimeSent = false

    enum class PlayerType {
        ONLINE,
        OFFLINE,
    }

    init {
        setState { copy(needRegisterAgain = false, videoIsDownloading = false) }
    }

    /** player type */
    fun setPlayerType(playerType: PlayerType) {
        setState { copy(playerType = playerType) }
    }

    fun isOnlinePlayer(): Boolean = currentState.playerType == PlayerType.ONLINE

    private fun isUsingIranianIp() {
        if (isOnlinePlayer())
            loadResult(
                state = UiState.NotLoaded,
                call = { isUsingIranianIpUseCase() },
                result = { it.onData { data -> setState { copy(isUsingIranianIp = data) } } },
            )
    }

    /** Video player */
    fun setOfflineVideo(videoModel: DownloadVideoItemModel) {
        lastRegisterJob?.cancel()
        setState {
            copy(offlineVideo = videoModel, videoTitleChanged = videoModel.title, hlsStream = null)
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
                            videoTitleChanged = data.name,
                        )
                    }
                    registerVideo(data.toPresentation().entityId)
                }
            },
        )
    }

    private fun getNextVideoData(videoId: Long) {
        setState { copy(newVideoIsReady = false) }
        loadResult(
            state = currentState.getNextVideoState,
            call = { getNextVideoUseCase(videoId) },
            result = {
                setState { copy(getNextVideoState = it) }
                it.onData { data ->
                    setState {
                        copy(
                            video = data.toPresentation(),
                            needRegisterPremiumService = data.videoHash.isNullOrEmpty(),
                            videoTitleChanged = data.name,
                        )
                    }

                    registerVideo(data.entityId, true)
                }
            },
        )
    }

    private fun replayPlayer() {
        getHlsVideoPlayer()?.seekTo(0)
        getHlsVideoPlayer()?.playWhenReady = true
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
        lastRegisterJob =
            loadResult(
                state = currentState.registerVideoState,
                call = { registerVideoForStreamUseCase(entityId, "bazaar") },
                result = {
                    setState { copy(registerVideoState = it) }
                    it.onData { data ->
                        getHlsVideoPlayer()?.release()
                        setState { copy(publishMiddleSent = false, newVideoIsReady = true) }
                        isUsingIranianIp()
                        if (secondRegister) {
                            setState { copy(hlsStream = data, isAdVideo = false) }
                        } else {

                            setState {
                                copy(needRegisterAgain = false, needRegisterPremiumService = false)
                            }

                            data.advertisement?.let {
                                setState { copy(isAdVideo = true, hlsStream = data) }
                                //                            videoStream = result.data
                            } ?: run { setState { copy(isAdVideo = false) } }
                            setState { copy(hlsStream = data) }
                        }
                    }
                    it.onError { e ->
                        setState { copy(needRegisterAgain = true) }

                        when (e.error) {
                            Error.NotFound -> {
                                sendEvent(
                                    Event.Toast(
                                        VidzyToastModel(
                                            textRes = R.string.video_play_source_error_not_found
                                        )
                                    )
                                )
                            }

                            Error.AccessDenied -> {
                                pauseVideo()
                                val needDialog: Boolean =
                                    getSubscriptionTimeEndsUseCase() - System.currentTimeMillis() >
                                            0
                                if (needDialog)
                                    setState {
                                        copy(
                                            needRegisterPremiumService = true,
                                            needInformationDialog = true,
                                        )
                                    }
                            }

                            Error.NotLoggedIn,
                            Error.TokenExpired -> {
                                setState { copy(needRegisterAgain = true) }
                                sendEvent(Event.NotLoggedIn)
                            }

                            else -> {
                                sendEvent(
                                    Event.Toast(
                                        VidzyToastModel(textRes = R.string.video_play_source_error)
                                    )
                                )
                            }
                        }
                    }
                },
            )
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
        return TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs).toInt()
    }

    private fun sendFinalWatchTime() {
        if (finalWatchTimeSent) return

        val entityId = currentState.video?.entityId
        if (entityId == null) return

        val seconds = getListenTimeSeconds(watchTimeStatsListener)
        if (seconds == null || seconds <= 0) return

        finalWatchTimeSent = true
        watchTimeScope.launch { saveWatchTimeUseCase(entityId, seconds.toLong(), "bazaar") }
    }

    private fun clearWatchTimeStatsListener() {
        watchTimeStatsPlayer?.let { player ->
            watchTimeStatsListener?.let { listener -> player.removeAnalyticsListener(listener) }
        }
        watchTimeStatsListener = null
        watchTimeStatsPlayer = null
    }

    fun releaseExo() {
        getHlsVideoPlayer()?.release()
    }

    fun getNextVideo() {
        if (currentState.isAdVideo) {
            if (currentState.hlsStream != null) {
                viewModelScope.launch {
                    //                            delay(1500)
                    setState { copy(isAdVideo = false) }
                }

                setState { copy(hlsStream = currentState.hlsStream) }
            }
        } else {
            // play next video
            getNextVideoData(getVideo().entityId)
        }
    }

    fun setSkippTimer() {
        if (
            currentState.hlsStream != null && currentState.hlsStream!!.advertisement!!.isSkippable
        ) {
            var spendTime = 0
            val skipAfterInSeconds = currentState.hlsStream!!.advertisement!!.skipAfterInSeconds
            setState { copy(remainedSkippTime = skipAfterInSeconds) }
            skippTimer =
                premiumTimer(1500, 1000) {
                    spendTime += 1
                    if (currentState.hlsStream!!.advertisement!!.skipAfterInSeconds.toLong() > 0) {

                        setState { copy(remainedSkippTime = skipAfterInSeconds - spendTime) }
                        if (skipAfterInSeconds == spendTime) skippTimer?.cancel()
                    }
                }
        }
    }

    fun skipAds() {
        setState { copy(isAdVideo = false, hlsStream = currentState.hlsStream) }
    }

    override fun onCleared() {
        super.onCleared()
        sendFinalWatchTime()
        clearWatchTimeStatsListener()
        skippTimer?.cancel()
    }
}
