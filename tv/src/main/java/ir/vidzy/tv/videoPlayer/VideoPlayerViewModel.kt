@file:OptIn(UnstableApi::class)

package ir.vidzy.tv.videoPlayer

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.general.IsUsingIranianIpUseCase
import ir.vidzy.domain.usecase.general.ReportClientMessageUseCase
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
import ir.vidzy.tv.videoPlayer.playercore.PlaybackClientMessageReporter
import ir.vidzy.tv.videoPlayer.playercore.PlaybackIdentity
import ir.vidzy.tv.videoPlayer.playercore.playbackIdentity
import ir.vidzy.tv.videoPlayer.playercore.toPlaybackIdentity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class VideoPlayerViewModel
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val saveWatchTimeUseCase: SaveWatchTimeUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getNextVideoUseCase: GetNextVideoUseCase,
    private val registerVideoForStreamUseCase: RegisterVideoForStreamUseCase,
    private val getSubscriptionTimeEndsUseCase: GetSubscriptionTimeEndsUseCase,
    private val isUsingIranianIpUseCase: IsUsingIranianIpUseCase,
    private val reportClientMessageUseCase: ReportClientMessageUseCase,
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
        val sourceKey: Long = 0L,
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
        clearClientMessageListeners()

        watchTimeStatsListener = PlaybackStatsListener(false, null)
        watchTimeStatsPlayer = hlsVideoPlayer
        hlsVideoPlayer.addAnalyticsListener(watchTimeStatsListener!!)

        val statsListener = PlaybackStatsListener(true) { eventTime, playbackStats ->
            val identity =
                eventTime.playbackIdentity()?.takeIf(PlaybackIdentity::isPlaylistItem)
                    ?: return@PlaybackStatsListener
            clientMessageReporter.reportStats(identity, playbackStats)
        }
        clientMessageStatsListener = statsListener
        hlsVideoPlayer.addAnalyticsListener(statsListener)

        val playerListener =
            object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val identity = mediaItem?.mediaId?.toPlaybackIdentity() ?: return
                    if (identity.isPlaylistItem) {
                        clientMessageReporter.onMediaItemTransition(identity)
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    clientMessageReporter.reportError(hlsVideoPlayer, error)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        flushActiveItemClientMessageStats(hlsVideoPlayer)
                    }
                }
            }
        clientMessagePlayerListener = playerListener
        hlsVideoPlayer.addListener(playerListener)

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

    private var sourceSequence = 0L
    private fun nextSourceKey(): Long = ++sourceSequence

    private val clientMessageScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val clientMessageReporter by lazy {
        PlaybackClientMessageReporter(context) { type, metadata ->
            clientMessageScope.launch {
                reportClientMessageUseCase(type, metadata)
            }
        }
    }
    private var clientMessageStatsListener: PlaybackStatsListener? = null
    private var clientMessagePlayerListener: Player.Listener? = null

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
            copy(
                sourceKey = nextSourceKey(),
                offlineVideo = videoModel,
                videoTitleChanged = videoModel.title,
                hlsStream = null,
            )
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
                call = { registerVideoForStreamUseCase(entityId, BuildConfig.FLAVOR) },
                result = {
                    setState { copy(registerVideoState = it) }
                    it.onData { data ->
                        getHlsVideoPlayer()?.release()
                        val nextKey = nextSourceKey()
                        setState { copy(publishMiddleSent = false, newVideoIsReady = true) }
                        isUsingIranianIp()
                        if (secondRegister) {
                            setState {
                                copy(
                                    sourceKey = nextKey,
                                    hlsStream = data,
                                    isAdVideo = false
                                )
                            }
                        } else {
                            setState {
                                copy(needRegisterAgain = false, needRegisterPremiumService = false)
                            }

                            data.advertisement?.let {
                                setState {
                                    copy(
                                        sourceKey = nextKey,
                                        isAdVideo = true,
                                        hlsStream = data
                                    )
                                }
                            } ?: run { setState { copy(sourceKey = nextKey, isAdVideo = false) } }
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

    private fun getListenTimeSeconds(statsListener: PlaybackStatsListener?): Long? {
        val stats = statsListener?.combinedPlaybackStats ?: return null
        return TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs)
    }

    private fun sendFinalWatchTime() {
        if (finalWatchTimeSent) return

        val entityId = currentState.video?.entityId ?: return

        val watchDurationSeconds = getListenTimeSeconds(watchTimeStatsListener)
        if (watchDurationSeconds == null || watchDurationSeconds <= 0) return
        val player = watchTimeStatsPlayer ?: return
        val playbackPositionSeconds =
            TimeUnit.MILLISECONDS.toSeconds(player.currentPosition.coerceAtLeast(0))
        val totalDurationSeconds =
            TimeUnit.MILLISECONDS.toSeconds(player.duration.coerceAtLeast(0))

        finalWatchTimeSent = true
        watchTimeScope.launch {
            saveWatchTimeUseCase(
                entityId = entityId,
                watchDurationSeconds = watchDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
                marketType = BuildConfig.FLAVOR,
            )
        }
    }

    private fun clearWatchTimeStatsListener() {
        watchTimeStatsPlayer?.let { player ->
            watchTimeStatsListener?.let { listener -> player.removeAnalyticsListener(listener) }
        }
        watchTimeStatsListener = null
        watchTimeStatsPlayer = null
    }

    private fun flushActiveItemClientMessageStats(player: ExoPlayer) {
        val identity =
            player.currentMediaItem
                ?.mediaId
                ?.toPlaybackIdentity()
                ?.takeIf(PlaybackIdentity::isPlaylistItem)
                ?: return
        val statsListener = clientMessageStatsListener ?: return
        val playbackStats = statsListener.playbackStats ?: return
        clientMessageReporter.reportStats(identity, playbackStats)
    }

    private fun clearClientMessageListeners() {
        val player = watchTimeStatsPlayer ?: currentState.hlsVideoPlayer
        if (player != null) {
            flushActiveItemClientMessageStats(player)
            clientMessageStatsListener?.let { player.removeAnalyticsListener(it) }
            clientMessagePlayerListener?.let { player.removeListener(it) }
        }
        clientMessageStatsListener = null
        clientMessagePlayerListener = null
    }

    fun releaseExo() {
        clearClientMessageListeners()
        getHlsVideoPlayer()?.release()
    }

    fun getNextVideo() {
        if (currentState.isAdVideo) {
            if (currentState.hlsStream != null) {
                viewModelScope.launch {
                    setState { copy(sourceKey = nextSourceKey(), isAdVideo = false) }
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
        setState {
            copy(
                sourceKey = nextSourceKey(),
                isAdVideo = false,
                hlsStream = currentState.hlsStream
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        clearClientMessageListeners()
        clientMessageReporter.clear()
        sendFinalWatchTime()
        clearWatchTimeStatsListener()
        skippTimer?.cancel()
    }
}
