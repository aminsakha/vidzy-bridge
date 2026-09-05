package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.*
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.domain.usecases.story.SendStoryListenProgressUseCase
import ir.kidzyland.story.playback.data.Media3AuthHttpDataSourceFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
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
    private val sentSecondsByStoryId = ConcurrentHashMap<Long, Int>()
    private val storySendMutexes = ConcurrentHashMap<Long, Mutex>()

    @Inject lateinit var getTokenUseCase: GetTokenUseCase

    @Inject lateinit var downloadCache: SimpleCache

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
                    }
                }
            }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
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
        pauseAllPlayersAndStopSelf()
    }

    private fun initializePlaybackStats(
        mediaItem: MediaItem?,
        storyId: Long? = extractStoryId(mediaItem),
    ) {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStoryId = storyId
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
