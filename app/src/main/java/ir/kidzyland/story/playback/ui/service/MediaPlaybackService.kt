package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.OptIn
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.*
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.domain.usecases.base_info.ReportClientMessageUseCase
import ir.kidzyland.domain.usecases.story.SendStoryListenProgressUseCase
import ir.kidzyland.story.playback.data.Media3AuthHttpDataSourceFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@UnstableApi
abstract class MediaPlaybackService : MediaLibraryService() {

    companion object {
        private const val STORY_ID_EXTRA = "STORY_ID_EXTRA"
        private var activeService: MediaPlaybackService? = null

        fun getCurrentStoryPlaybackTimesSeconds(): Pair<Long, Int> {
            val service = activeService ?: return 0L to 0
            val durationMs = service.player.duration.takeIf { it > 0 } ?: 0
            return TimeUnit.MILLISECONDS.toSeconds(durationMs) to
                (service.getListenTimeSeconds(service.currentStatsListener) ?: 0)
        }
    }

    private lateinit var player: ExoPlayer
    private var mediaLibrarySession: MediaLibrarySession? = null
    private val serviceScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentStatsListener: PlaybackStatsListener? = null
    private var currentStoryId: Long? = null
    private var currentPlaybackSessionId: String? = null
    private var currentPlaybackSessionReported = false
    private var lastReportedPlaybackError: PlaybackException? = null
    private val sentSecondsByStoryId = ConcurrentHashMap<Long, Int>()
    private val storySendMutexes = ConcurrentHashMap<Long, Mutex>()

    @Inject lateinit var getTokenUseCase: GetTokenUseCase

    @Inject lateinit var downloadCache: SimpleCache

    @Inject lateinit var reportClientMessageUseCase: ReportClientMessageUseCase

    @Inject lateinit var sendStoryListenProgressUseCase: SendStoryListenProgressUseCase

    abstract fun getSessionSingleTopActivity(): PendingIntent?

    abstract fun getBackStackedActivity(): PendingIntent?

    @UnstableApi
    override fun onCreate() {
        super.onCreate()

        initializePlayer()
        initializeSession()
        setListener(MediaSessionServiceListener(this))
        setMediaNotificationProvider(DefaultMediaNotificationProvider.Builder(this).build())
        activeService = this
    }

    private fun initializeSession() {
        mediaLibrarySession =
            MediaLibrarySession.Builder(
                    this,
                    player,
                    MediaLibrarySessionCallback(this@MediaPlaybackService),
                )
                .also { builder ->
                    getSessionSingleTopActivity()?.let { builder.setSessionActivity(it) }
                }
                .build()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayer() {
        val upstreamFactory = Media3AuthHttpDataSourceFactory { getTokenUseCase() ?: "" }
        val dataSourceFactory =
            CacheDataSource.Factory()
                .setCache(downloadCache)
                .setUpstreamDataSourceFactory(upstreamFactory)
        player =
            ExoPlayer.Builder(this)
                .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
                .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus= */ true)
                .build()
        player.addAnalyticsListener(EventLogger())
        player.addListener(
            object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val newStoryId = extractStoryId(mediaItem)
                    sendListenTimeIfNeeded(
                        currentStoryId,
                        getListenTimeSeconds(currentStatsListener),
                    )
                    reportPlaybackStatsIfNeeded()
                    initializePlaybackStats(mediaItem, newStoryId)
                    if (newStoryId != currentStoryId) {
                        sendListenProgressIfNeeded(
                            storyId = currentStoryId,
                            listenDurationSeconds = getListenTimeSeconds(currentStatsListener),
                            playbackPositionSeconds = getPlaybackPositionSeconds(),
                            totalDurationSeconds = getTotalDurationSeconds(),
                        )
                        initializePlaybackStats(mediaItem, newStoryId)
                    } else if (currentStatsListener == null) {
                        initializePlaybackStats(mediaItem, newStoryId)
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        sendListenProgressIfNeeded(
                            storyId = currentStoryId,
                            listenDurationSeconds = getListenTimeSeconds(currentStatsListener),
                            playbackPositionSeconds = getPlaybackPositionSeconds(),
                            totalDurationSeconds = getTotalDurationSeconds(),
                        )
                        reportPlaybackStatsIfNeeded()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    reportPlaybackErrorIfNeeded(error)
                }
            }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
        reportPlaybackStatsIfNeeded()
        if (activeService === this) activeService = null
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStatsListener = null

        mediaLibrarySession?.release()
        mediaLibrarySession = null

        player.release()

        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        sendListenProgressIfNeeded(
            storyId = currentStoryId,
            listenDurationSeconds = getListenTimeSeconds(currentStatsListener),
            playbackPositionSeconds = getPlaybackPositionSeconds(),
            totalDurationSeconds = getTotalDurationSeconds(),
        )
        reportPlaybackStatsIfNeeded()
        pauseAllPlayersAndStopSelf()
    }

    private fun initializePlaybackStats(
        mediaItem: MediaItem?,
        storyId: Long? = extractStoryId(mediaItem),
    ) {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStoryId = storyId
        currentPlaybackSessionId = storyId?.takeIf { it > 0L }?.let { UUID.randomUUID().toString() }
        currentPlaybackSessionReported = false
        lastReportedPlaybackError = null
        if (currentStoryId == null) {
            currentStatsListener = null
            return
        }
        currentStatsListener = PlaybackStatsListener(false, null)
        currentStatsListener?.let { player.addAnalyticsListener(it) }
    }

    private fun extractStoryId(mediaItem: MediaItem?): Long? {
        return mediaItem?.mediaMetadata?.extras?.let { extras ->
            if (extras.containsKey(STORY_ID_EXTRA)) extras.getLong(STORY_ID_EXTRA) else null
        } ?: mediaItem?.mediaId?.toLongOrNull()
    }

    private fun sendListenProgressIfNeeded(
        storyId: Long?,
        listenDurationSeconds: Int?,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ) {

        val resolvedStoryId = storyId ?: return
        if (resolvedStoryId <= 0L) {
            return
        }

        if (listenDurationSeconds == null || listenDurationSeconds <= 0) {
            return
        }

        serviceScope.launch {
            val storyMutex =
                storySendMutexes[resolvedStoryId]
                    ?: run {
                        val newMutex = Mutex()
                        val existingMutex = storySendMutexes.putIfAbsent(resolvedStoryId, newMutex)
                        existingMutex ?: newMutex
                    }
            storyMutex.withLock {
                val hasSentBefore = sentSecondsByStoryId.containsKey(resolvedStoryId)
                val previouslySentSeconds =
                    if (hasSentBefore) sentSecondsByStoryId[resolvedStoryId] ?: 0 else 0
                if (listenDurationSeconds <= previouslySentSeconds) {
                    return@withLock
                }
                runCatching {
                    sendStoryListenProgressUseCase(
                        entityId = resolvedStoryId,
                        listenDurationSeconds = listenDurationSeconds,
                        playbackPositionSeconds = playbackPositionSeconds,
                        totalDurationSeconds = totalDurationSeconds,
                    )
                }
                    .onSuccess {
                        sentSecondsByStoryId[resolvedStoryId] = listenDurationSeconds
                    }
                    .onFailure {}
            }
        }
    }

    private fun reportPlaybackStatsIfNeeded() {
        val storyId = currentStoryId?.takeIf { it > 0L } ?: return
        val sessionId = currentPlaybackSessionId ?: return
        val playbackStats = currentStatsListener?.combinedPlaybackStats ?: return
        if (currentPlaybackSessionReported) return
        currentPlaybackSessionReported = true

        val metadata =
            mapOf(
                "story_id" to storyId,
                "session_id" to sessionId,
                "total_play_time_ms" to playbackStats.totalPlayTimeMs,
                "abandoned_before_ready" to (playbackStats.abandonedBeforeReadyCount > 0),
                "mean_join_time_ms" to
                    playbackStats.meanJoinTimeMs.takeUnless { it == C.TIME_UNSET },
                "wait_time_ratio" to playbackStats.waitTimeRatio,
                "total_rebuffer_count" to playbackStats.totalRebufferCount,
                "total_rebuffer_time_ms" to playbackStats.totalRebufferTimeMs,
                "max_rebuffer_time_ms" to
                    playbackStats.maxRebufferTimeMs.takeUnless { it == C.TIME_UNSET },
                "rebuffer_time_ratio" to playbackStats.rebufferTimeRatio,
                "total_seek_count" to playbackStats.totalSeekCount,
                "total_audio_underruns" to playbackStats.totalAudioUnderruns,
                "mean_bandwidth_bps" to
                    playbackStats.meanBandwidth.takeUnless { it == C.LENGTH_UNSET },
                "fatal_error_count" to playbackStats.fatalErrorCount,
                "non_fatal_error_count" to playbackStats.nonFatalErrorCount,
                "total_join_time_ms" to playbackStats.totalJoinTimeMs,
                "total_paused_time_ms" to playbackStats.totalPausedTimeMs,
                "total_seek_time_ms" to playbackStats.totalSeekTimeMs,
                "total_pause_count" to playbackStats.totalPauseCount,
            )
        serviceScope.launch {
            runCatching {
                    reportClientMessageUseCase(
                        type = ReportClientMessageUseCase.PLAYBACK_STATS,
                        metadata = metadata,
                    )
                }
                .onFailure {}
        }
    }

    private fun reportPlaybackErrorIfNeeded(error: PlaybackException) {
        if (lastReportedPlaybackError === error) return
        lastReportedPlaybackError = error

        val storyId = currentStoryId ?: extractStoryId(player.currentMediaItem)
        val sessionId =
            currentPlaybackSessionId
                ?: storyId?.takeIf { it > 0L }?.let {
                    UUID.randomUUID().toString().also { currentPlaybackSessionId = it }
                }
        val cause = error.cause
        val exoPlaybackException = error as? ExoPlaybackException
        val rendererError =
            exoPlaybackException?.takeIf { it.type == ExoPlaybackException.TYPE_RENDERER }
        val metadata =
            mutableMapOf<String, Any?>(
                "story_id" to storyId,
                "session_id" to sessionId,
                "error_code" to error.errorCode,
                "error_code_name" to error.errorCodeName,
                "message" to error.message,
                "cause_type" to cause?.javaClass?.name,
                "cause_message" to cause?.message,
                "type" to exoPlaybackException?.type,
                "renderer_name" to rendererError?.rendererName,
                "renderer_format" to rendererError?.rendererFormat?.let(Format::toLogString),
                "renderer_format_support" to
                    rendererError?.rendererFormat?.let { rendererError.rendererFormatSupport },
                "playback_position_ms" to player.currentPosition.takeIf { it >= 0L },
                "duration_ms" to player.duration.takeIf { it >= 0L },
                "network_type" to getNetworkType(),
            )
        findHttpStatusCode(error)?.let { metadata["http_status_code"] = it }

        serviceScope.launch {
            runCatching {
                    reportClientMessageUseCase(
                        type = ReportClientMessageUseCase.PLAYBACK_ERROR,
                        metadata = metadata,
                    )
                }
                .onFailure {}
        }
    }

    private fun findHttpStatusCode(error: Throwable): Int? {
        var currentError: Throwable? = error
        while (currentError != null) {
            if (currentError is HttpDataSource.InvalidResponseCodeException) {
                return currentError.responseCode
            }
            currentError = currentError.cause
        }
        return null
    }

    private fun getNetworkType(): String? {
        return runCatching {
                val connectivityManager =
                    getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = connectivityManager.activeNetwork ?: return@runCatching "none"
                val capabilities =
                    connectivityManager.getNetworkCapabilities(network)
                        ?: return@runCatching null
                when {
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "vpn"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
                    else -> "other"
                }
            }
            .getOrNull()
    }

    private fun getListenTimeSeconds(statsListener: PlaybackStatsListener?): Int? {
        val stats = statsListener?.combinedPlaybackStats ?: return null
        val seconds = TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs)
        return seconds.toInt()
    }

    private fun getPlaybackPositionSeconds(): Int {
        return TimeUnit.MILLISECONDS.toSeconds(player.currentPosition.coerceAtLeast(0L)).toInt()
    }

    private fun getTotalDurationSeconds(): Int {
        val durationMs = player.duration.takeIf { it > 0 } ?: return 0
        return TimeUnit.MILLISECONDS.toSeconds(durationMs).toInt()
    }
}
