@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.base_info.ReportClientMessageUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.domain.usecases.story.SendStoryListenProgressUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.MainActivity
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.util.getNetworkType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class StoryPlaybackService : MediaSessionService() {

    companion object {
        internal const val STORY_ID_EXTRA = "STORY_ID_EXTRA"
    }

    private class ListenSession(val storyId: Long) {
        var lastReportedSeconds = 0L
        var positionSeconds = 0
        var durationSeconds = 0
    }

    private data class ListenProgress(
        val session: ListenSession,
        val currentSeconds: Long,
        val positionSeconds: Int,
        val durationSeconds: Int,
    )

    @Inject
    lateinit var getUserProfile: GetUserProfileUseCase

    @Inject
    lateinit var downloadCache: SimpleCache

    @Inject
    lateinit var mediaDataSourceFactory: DataSource.Factory

    @Inject
    lateinit var sendStoryListenProgressUseCase: SendStoryListenProgressUseCase

    @Inject
    lateinit var reportClientMessageUseCase: ReportClientMessageUseCase

    @Inject
    @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var currentStatsListener: PlaybackStatsListener? = null
    private var currentStoryId: Long? = null
    private var currentPlaybackSessionId: String? = null
    private var currentPlaybackSessionReported = false
    private var lastReportedPlaybackError: PlaybackException? = null
    private val listenProgressMutex = Mutex()
    private var listenSession: ListenSession? = null

    override fun onCreate() {
        super.onCreate()
        initializePlayer()
        serviceScope.launch {
            var observed = false
            getUserProfile().map { it?.ssoId }.distinctUntilChanged().collect {
                if (observed) {
                    launchListenProgress()
                    initializePlaybackStats(null)
                    player.stop()
                    player.clearMediaItems()
                    updateSessionActivity(null)
                }
                observed = true
            }
        }
        mediaSession =
            MediaSession.Builder(this, player)
                .setSessionActivity(createSessionActivityPendingIntent())
                .build()
    }

    private fun initializePlayer() {
        val playbackDataSourceFactory =
            CacheDataSource.Factory()
                .setCache(downloadCache)
                .setUpstreamDataSourceFactory(mediaDataSourceFactory)
                .setCacheWriteDataSinkFactory(null)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        player =
            ExoPlayer.Builder(this)
                .setMediaSourceFactory(
                    DefaultMediaSourceFactory(playbackDataSourceFactory)
                )
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                        .build(),
                    /* handleAudioFocus = */ true
                )
                .build()
                .also { it.setHandleAudioBecomingNoisy(true) }

        if (BuildConfig.DEBUG) {
            player.addAnalyticsListener(EventLogger())
        }
        player.addListener(
            object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val newStoryId = mediaItem.storyId()
                    if (newStoryId != currentStoryId) {
                        reportPlaybackStatsIfNeeded()
                        launchListenProgress()
                        initializePlaybackStats(newStoryId)
                    } else if (currentStatsListener == null) {
                        initializePlaybackStats(newStoryId)
                    }
                    updateSessionActivity(newStoryId)
                }

                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int,
                ) {
                    val session = listenSession ?: return
                    if (oldPosition.mediaItem.storyId() == session.storyId &&
                        newPosition.mediaItem.storyId() != session.storyId
                    ) {
                        session.positionSeconds = oldPosition.positionMs.toProgressSeconds()
                    }
                }

                override fun onEvents(player: Player, events: Player.Events) {
                    val session = listenSession ?: return
                    if (player.currentMediaItem.storyId() == session.storyId) {
                        session.positionSeconds = player.currentPosition.toProgressSeconds()
                        if (player.duration > 0) session.durationSeconds = player.duration.toProgressSeconds()
                    }
                }

                override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                    if (!playWhenReady) launchListenProgress()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        reportPlaybackStatsIfNeeded()
                        launchListenProgress()
                    } else if (playbackState == Player.STATE_IDLE && player.playerError == null) {
                        launchListenProgress()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    reportPlaybackErrorIfNeeded(error)
                }
            }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val progress = captureListenProgress()
        reportPlaybackStatsIfNeeded()
        player.pause()
        serviceScope.launch {
            if (progress != null) sendListenProgress(progress)
            pauseAllPlayersAndStopSelf()
        }
    }

    override fun onDestroy() {
        reportPlaybackStatsIfNeeded()
        serviceScope.cancel()
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStatsListener = null
        mediaSession?.release()
        mediaSession = null
        player.release()
        super.onDestroy()
    }

    private fun initializePlaybackStats(storyId: Long?) {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStoryId = storyId
        listenSession = storyId?.takeIf { it > 0 }?.let { id ->
            ListenSession(id).apply {
                if (player.currentMediaItem.storyId() == id && player.duration > 0) {
                    durationSeconds = player.duration.toProgressSeconds()
                }
            }
        }
        currentPlaybackSessionId = storyId?.let { UUID.randomUUID().toString() }
        currentPlaybackSessionReported = false
        lastReportedPlaybackError = null
        currentStatsListener = storyId?.let {
            PlaybackStatsListener(/* keepHistory= */ false, /* callback= */ null)
        }
        currentStatsListener?.let { player.addAnalyticsListener(it) }
    }

    private fun launchListenProgress() {
        val progress = captureListenProgress() ?: return
        serviceScope.launch { sendListenProgress(progress) }
    }

    private fun captureListenProgress(): ListenProgress? {
        val session = listenSession ?: return null
        val stats = currentStatsListener?.combinedPlaybackStats ?: return null
        val currentSeconds = TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs)
        if (currentSeconds < 1) return null
        val isCurrentItem = player.currentMediaItem.storyId() == session.storyId
        return ListenProgress(
            session = session,
            currentSeconds = currentSeconds,
            positionSeconds = if (isCurrentItem) player.currentPosition.toProgressSeconds() else session.positionSeconds,
            durationSeconds = session.durationSeconds,
        )
    }

    private suspend fun sendListenProgress(progress: ListenProgress) = listenProgressMutex.withLock {
        val session = progress.session
        val delta = progress.currentSeconds - session.lastReportedSeconds
        if (delta < 1) return@withLock
        val secondsToSend = delta.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

        val result = try {
            sendStoryListenProgressUseCase(
                entityId = session.storyId,
                listenDurationSeconds = secondsToSend,
                playbackPositionSeconds = progress.positionSeconds,
                totalDurationSeconds = progress.durationSeconds,
            )
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            return@withLock
        }
        if (result is Result.Success && result.data) session.lastReportedSeconds += secondsToSend
    }

    private fun reportPlaybackStatsIfNeeded() {
        val storyId = currentStoryId ?: return
        val sessionId = currentPlaybackSessionId ?: return
        val playbackStats = currentStatsListener?.combinedPlaybackStats ?: return
        if (currentPlaybackSessionReported) return
        currentPlaybackSessionReported = true

        val metadata =
            mapOf(
                "story_id" to storyId,
                "session_id" to sessionId,
                "total_play_time_ms" to playbackStats.totalPlayTimeMs,
                "total_duration_seconds" to listenSession?.durationSeconds?.takeIf { it > 0 },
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
        applicationScope.launch {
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

        val storyId = currentStoryId ?: player.currentMediaItem.storyId()
        val sessionId =
            currentPlaybackSessionId
                ?: storyId?.let {
                    UUID.randomUUID().toString().also { currentPlaybackSessionId = it }
                }
        val cause = error.cause
        val exoPlaybackException = error as? ExoPlaybackException
        val rendererError = exoPlaybackException?.takeIf {
            it.type == ExoPlaybackException.TYPE_RENDERER
        }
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
                "network_type" to getNetworkType()?.name,
            )
        findHttpStatusCode(error)?.let { metadata["http_status_code"] = it }

        applicationScope.launch {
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

    private fun Long.toProgressSeconds(): Int =
        TimeUnit.MILLISECONDS.toSeconds(coerceAtLeast(0)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    private fun MediaItem?.storyId(): Long? {
        val extras = this?.mediaMetadata?.extras
        return if (extras?.containsKey(STORY_ID_EXTRA) == true) {
            extras.getLong(STORY_ID_EXTRA)
        } else {
            this?.mediaId?.toLongOrNull()
        }
    }

    private fun updateSessionActivity(storyId: Long?) {
        mediaSession?.setSessionActivity(createSessionActivityPendingIntent(storyId))
    }

    internal fun createSessionActivityPendingIntent(storyId: Long? = null): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        if (storyId != null && storyId > 0L) {
            intent.putExtra(
                MainActivity.NOTIFICATION_LINK_EXTRA,
                "parandeh://web.parandehapp.ir/stories?productId=$storyId",
            )
        }
        return PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
