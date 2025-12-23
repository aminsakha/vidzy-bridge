package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.os.bundleOf
import androidx.media3.common.AudioAttributes
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.listen
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaConstants
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import ir.kidzyland.story.playback.data.AuthHttpDataSourceFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject


abstract class MediaPlaybackService : MediaLibraryService() {
    private var player: ExoPlayer? = null
    private var mediaLibrarySession: MediaLibrarySession? = null

    @Inject
    lateinit var refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase

    abstract fun getSessionSingleTopActivity(): PendingIntent?

    abstract fun getBackStackedActivity(): PendingIntent?

    @UnstableApi
    override fun onCreate() {
        super.onCreate()
        initializeSessionAndPlayer()
        setListener(MediaSessionServiceListener(this))
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .build()
        )
    }

    @OptIn(UnstableApi::class)
    private fun initializeSessionAndPlayer() {
        // TODO: implement auth 401 during the hls
        val httpFactory =
            AuthHttpDataSourceFactory { refreshUserTokenRepositoryUseCase.getToken() ?: "" }
        val dataSourceFactory = DefaultDataSource.Factory(this, httpFactory)

        val player = ExoPlayer.Builder(this)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(AudioAttributes.DEFAULT, /* handleAudioFocus= */ true)
            .build()
        player.addAnalyticsListener(EventLogger())
        CoroutineScope(Dispatchers.Unconfined).launch {
            player.addListener(object : Player.Listener {
                override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                    Log.d(
                        TAG,
                        "onTimelineChanged() called with: timeline = $timeline., reason = $reason"
                    )
                    super.onTimelineChanged(timeline, reason)
                }

                override fun onEvents(player: Player, events: Player.Events) {
                    Log.d(TAG, "onEvents() called with: player = $player, events = $events")
                    super.onEvents(player, events)
                }
            })
            player.listen { events ->
                if (
                    events.containsAny(
                        Player.EVENT_IS_PLAYING_CHANGED, Player.EVENT_MEDIA_ITEM_TRANSITION
                    )
                ) {
//                    storeCurrentMediaItem()
                    val mediaID = mediaLibrarySession?.player?.currentMediaItem?.mediaId

                    val artworkUri =
                        mediaLibrarySession?.player?.currentMediaItem?.mediaMetadata?.artworkUri
                    val positionMs = mediaLibrarySession?.player?.currentPosition
                    val durationMs = mediaLibrarySession?.player?.duration
                    Log.d(
                        TAG,
                        "initializeSessionAndPlayer: mediaId = $mediaID, artworkUri = $artworkUri, position = $positionMs, durationMs=$durationMs"
                    )
                }
            }
        }

        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            player,
            MediaLibrarySessionCallback(this@MediaPlaybackService),
        )
            .also { builder ->
                getSessionSingleTopActivity()?.let {
                    builder.setSessionActivity(it)
                }
            }
            .build()
            .also { mediaLibrarySession ->
                // The media session always supports skip, except at the start and end of the playlist.
                // Reserve the space for the skip action in these cases to avoid custom actions jumping
                // around when the user skips.
                mediaLibrarySession.sessionExtras =
                    bundleOf(
                        MediaConstants.EXTRAS_KEY_SLOT_RESERVATION_SEEK_TO_PREV to true,
                        MediaConstants.EXTRAS_KEY_SLOT_RESERVATION_SEEK_TO_NEXT to true,
                    )
            }
    }


    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        Log.d(TAG, "onGetSession() called with: controllerInfo = $controllerInfo")
        return mediaLibrarySession
    }

    override fun onDestroy() {
        mediaLibrarySession?.release()
        player?.release()
        super.onDestroy()
    }


    companion object {
        private const val TAG = "MediaPlaybackService"
        const val MEDIA_SESSION_ID = "HLS_MEDIA_SESSION"


    }
}
