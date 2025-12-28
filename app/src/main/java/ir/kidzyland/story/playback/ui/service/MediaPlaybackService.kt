package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.util.EventLogger
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import ir.kidzyland.story.playback.data.AuthHttpDataSourceFactory
import javax.inject.Inject


abstract class MediaPlaybackService : MediaLibraryService() {

    private lateinit var player: ExoPlayer
    private var mediaLibrarySession: MediaLibrarySession? = null

    @Inject
    lateinit var refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase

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
    }


    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        Log.d(TAG, "onGetSession() called with: controllerInfo = $controllerInfo")
        return mediaLibrarySession
    }

    override fun onDestroy() {
        mediaLibrarySession?.release()
        player.release()
        super.onDestroy()
    }


    companion object {
        private const val TAG = "MediaPlaybackService"
    }
}
