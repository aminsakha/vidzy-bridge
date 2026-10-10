package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.SendStoryListenProgressUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@OptIn(UnstableApi::class)
@AndroidEntryPoint
class StoryPlaybackService : MediaSessionService() {

    companion object {
        internal const val STORY_ID_EXTRA = "STORY_ID_EXTRA"
    }

    @Inject lateinit var downloadCache: SimpleCache

    @Inject lateinit var mediaDataSourceFactory: DataSource.Factory

    @Inject lateinit var sendStoryListenProgressUseCase: SendStoryListenProgressUseCase

    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentStatsListener: PlaybackStatsListener? = null
    private var currentStoryId: Long? = null
    private val sentSecondsByStoryId = ConcurrentHashMap<Long, Int>()
    private val storySendMutexes = ConcurrentHashMap<Long, Mutex>()

    override fun onCreate() {
        super.onCreate()
        initializePlayer()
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

        player =
            ExoPlayer.Builder(this)
                .setMediaSourceFactory(DefaultMediaSourceFactory(playbackDataSourceFactory))
                .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus= */ true)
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
                        launchListenProgress(
                            storyId = currentStoryId,
                            listenDurationSeconds = getListenTimeSeconds(currentStatsListener),
                            playbackPositionSeconds = getPlaybackPositionSeconds(),
                            totalDurationSeconds = getTotalDurationSeconds(),
                        )
                        initializePlaybackStats(newStoryId)
                    } else if (currentStatsListener == null) {
                        initializePlaybackStats(newStoryId)
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        launchListenProgress(
                            storyId = currentStoryId,
                            listenDurationSeconds = getListenTimeSeconds(currentStatsListener),
                            playbackPositionSeconds = getPlaybackPositionSeconds(),
                            totalDurationSeconds = getTotalDurationSeconds(),
                        )
                    }
                }
            }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val storyId = currentStoryId
        val listenDurationSeconds = getListenTimeSeconds(currentStatsListener)
        val playbackPositionSeconds = getPlaybackPositionSeconds()
        val totalDurationSeconds = getTotalDurationSeconds()
        player.pause()
        serviceScope.launch {
            sendListenProgressIfNeeded(
                storyId = storyId,
                listenDurationSeconds = listenDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
            )
            withContext(Dispatchers.Main.immediate) { pauseAllPlayersAndStopSelf() }
        }
    }

    override fun onDestroy() {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStatsListener = null
        mediaSession?.release()
        mediaSession = null
        player.release()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun initializePlaybackStats(storyId: Long?) {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStoryId = storyId
        currentStatsListener =
            storyId?.let { PlaybackStatsListener(/* keepHistory= */ false, /* callback= */ null) }
        currentStatsListener?.let { player.addAnalyticsListener(it) }
    }

    private fun launchListenProgress(
        storyId: Long?,
        listenDurationSeconds: Int?,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ) {
        serviceScope.launch {
            sendListenProgressIfNeeded(
                storyId = storyId,
                listenDurationSeconds = listenDurationSeconds,
                playbackPositionSeconds = playbackPositionSeconds,
                totalDurationSeconds = totalDurationSeconds,
            )
        }
    }

    private suspend fun sendListenProgressIfNeeded(
        storyId: Long?,
        listenDurationSeconds: Int?,
        playbackPositionSeconds: Int,
        totalDurationSeconds: Int,
    ) {
        val resolvedStoryId = storyId?.takeIf { it > 0L } ?: return
        val resolvedListenDuration = listenDurationSeconds?.takeIf { it > 0 } ?: return
        val storyMutex = storySendMutexes.computeIfAbsent(resolvedStoryId) { Mutex() }

        storyMutex.withLock {
            val previouslySentSeconds = sentSecondsByStoryId[resolvedStoryId] ?: 0
            if (resolvedListenDuration <= previouslySentSeconds) return@withLock

            val result =
                runCatching {
                        sendStoryListenProgressUseCase(
                            entityId = resolvedStoryId,
                            listenDurationSeconds = resolvedListenDuration,
                            playbackPositionSeconds = playbackPositionSeconds,
                            totalDurationSeconds = totalDurationSeconds,
                        )
                    }
                    .getOrNull()
            if (result is Result.Success) {
                sentSecondsByStoryId[resolvedStoryId] = resolvedListenDuration
            }
        }
    }

    private fun getListenTimeSeconds(statsListener: PlaybackStatsListener?): Int? {
        val stats = statsListener?.combinedPlaybackStats ?: return null
        return TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs).toInt()
    }

    private fun getPlaybackPositionSeconds(): Int {
        return TimeUnit.MILLISECONDS.toSeconds(player.currentPosition.coerceAtLeast(0L)).toInt()
    }

    private fun getTotalDurationSeconds(): Int {
        val durationMs = player.duration.takeIf { it > 0 } ?: return 0
        return TimeUnit.MILLISECONDS.toSeconds(durationMs).toInt()
    }

    private fun MediaItem?.storyId(): Long? {
        val extras = this?.mediaMetadata?.extras
        return if (extras?.containsKey(STORY_ID_EXTRA) == true) {
            extras.getLong(STORY_ID_EXTRA)
        } else {
            this?.mediaId?.toLongOrNull()
        }
    }

    internal fun createSessionActivityPendingIntent(): PendingIntent {
        return PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
