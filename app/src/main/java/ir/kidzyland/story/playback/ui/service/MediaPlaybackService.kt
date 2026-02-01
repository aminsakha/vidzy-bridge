package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.PlaybackStatsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.*
import ir.kidzyland.domain.usecases.MediaPlayBackRepositoryUseCase
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import ir.kidzyland.story.playback.data.AuthHttpDataSourceFactory
import kotlinx.coroutines.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject


@UnstableApi
abstract class MediaPlaybackService : MediaLibraryService() {

    private companion object {
        private const val STORY_ID_EXTRA = "STORY_ID_EXTRA"
    }

    private lateinit var player: ExoPlayer
    private var mediaLibrarySession: MediaLibrarySession? = null
    private val serviceScope: CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentStatsListener: PlaybackStatsListener? = null
    private var currentStoryId: Long? = null
    private var sendListenTimeJob: Job? = null

    @Inject
    lateinit var refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase

    @Inject
    lateinit var mediaPlayBackRepositoryUseCase: MediaPlayBackRepositoryUseCase

    abstract fun getSessionSingleTopActivity(): PendingIntent?

    abstract fun getBackStackedActivity(): PendingIntent?

    @UnstableApi
    override fun onCreate() {
        super.onCreate()

        initializePlayer()
        initializeSession()
        setListener(MediaSessionServiceListener(this))
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .build()
        )
    }

    private fun initializeSession() {
        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            player,
            MediaLibrarySessionCallback(this@MediaPlaybackService),
        ).also { builder ->
            getSessionSingleTopActivity()?.let {
                builder.setSessionActivity(it)
            }
        }.build()
    }

    @OptIn(UnstableApi::class)
    private fun initializePlayer() {
        val dataSourceFactory = DefaultDataSource.Factory(
            this,
            AuthHttpDataSourceFactory { refreshUserTokenRepositoryUseCase.getToken() ?: "" },
        )
        player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus= */ true)
            .build()
        player.addAnalyticsListener(EventLogger())
        player.addListener(
            object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    initializePlaybackStats(mediaItem)
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        sendListenTime()
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (!isPlaying && player.playbackState == Player.STATE_READY) {
                        sendListenTime()
                    }
                }
            }
        )
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStatsListener = null

        mediaLibrarySession?.release()
        mediaLibrarySession = null

        player.release()

        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        sendListenTime()
        pauseAllPlayersAndStopSelf()
    }

    private fun initializePlaybackStats(mediaItem: MediaItem?) {
        currentStatsListener?.let { player.removeAnalyticsListener(it) }
        currentStoryId = extractStoryId(mediaItem)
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

    private fun sendListenTime() {
        if (sendListenTimeJob?.isActive == true) {
            return
        }
        val listenTimeSeconds = getListenTimeSeconds()
        if (listenTimeSeconds == null)
            return

        val storyId = currentStoryId
        if (storyId == null)
            return

        if (storyId <= 0L)
            return

        if (listenTimeSeconds <= 0)

            return
        sendListenTimeJob = serviceScope.launch {
            runCatching {
                mediaPlayBackRepositoryUseCase.sendListenTime(storyId, listenTimeSeconds)
            }.onSuccess {
            }.onFailure { error ->
            }
            sendListenTimeJob = null
        }
    }

    private fun getListenTimeSeconds(): Int? {
        val stats = currentStatsListener?.combinedPlaybackStats ?: return null
        val seconds = TimeUnit.MILLISECONDS.toSeconds(stats.totalPlayTimeMs)
        return seconds.toInt()
    }
}
