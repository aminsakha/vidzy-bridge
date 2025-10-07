package ir.kidzyland.story.util.services

import android.app.ActivityManager
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.ResultReceiver
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media.MediaBrowserServiceCompat
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.hls.HlsMediaSource
import com.google.android.exoplayer2.ui.PlayerNotificationManager
import com.google.android.exoplayer2.util.Util
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result.Success
import ir.kidzyland.domain.usecases.MediaPlayBackRepositoryUseCase
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.util.CustomHttpDataSource
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.services.MediaPlaybackConstants.CUSTOM_EVENT_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.EXTRA_ENTITY_ID
import ir.kidzyland.story.util.services.MediaPlaybackConstants.META_DATA_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_STORY_MODEL
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_NOT_FOUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_ENDED
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_INTERNET_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_UNKNOWN_ERROR
import ir.kidzyland.story.view.utils.extension.getParcelableCompat
import ir.kidzyland.story.view.utils.extension.millisToTimeString
import ir.kidzyland.story.view.utils.extension.serializableExtra
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


/**
 * Managing audio or video playback (using MediaPlayer, ExoPlayer, etc.).
 *
 * Handling play, pause, stop, next, previous commands.
 *
 * Maintaining a MediaSessionCompat so that the system (lock screen, notification, Android Auto, Wear OS) can control playback.
 *
 * Exposing a browsable media library if combined with MediaBrowserServiceCompat.
 */

@AndroidEntryPoint
class MediaPlaybackService : MediaBrowserServiceCompat() {

    companion object {


        private const val TAG = "PLAY_BACK"


        fun playStoryInBackground(
            context: Context,
            storyType: StoryType,
            storyModel: StoryModel
        ) {

            val playStoryInBackgroundIntent =
                Intent(
                    context,
                    MediaPlaybackService::class.java
                )

            playStoryInBackgroundIntent.putExtra(
                PLAYBACK_COMMAND_KEY,
                storyType
            )

            playStoryInBackgroundIntent.putExtra(
                PLAYBACK_STORY_STORY_MODEL,
                storyModel
            )

            ContextCompat.startForegroundService(
                context,
                playStoryInBackgroundIntent
            )

        }

        fun replayStoryInBackground(
            context: Context,
            storyType: StoryType,
            storyModel: StoryModel,
            retryPosition: Long
        ) {
            val intent = Intent(context, MediaPlaybackService::class.java).apply {
                putExtra(
                    PLAYBACK_COMMAND_KEY,
                    storyType
                )
                putExtra(PLAYBACK_STORY_STORY_MODEL, storyModel)
                putExtra(MediaPlaybackConstants.PLAYBACK_LAST_POSITION, retryPosition)
            }
            ContextCompat.startForegroundService(context, intent)
        }

    }

    @Inject
    lateinit var mediaPlayBackRepositoryUseCase: MediaPlayBackRepositoryUseCase

    @Inject
    lateinit var refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase

    @Inject
    lateinit var tokenRefresher: TokenRefresher

    @Inject
    lateinit var eventManager: EventManager

    @Inject
    lateinit var notificationManager: NotificationManager

    private lateinit var mediaNotificationManager: MediaNotificationManager
    private lateinit var mediaSession: MediaSessionCompat
    private var storyPlayer: ExoPlayer? = null
    private var mediaSessionConnector: MediaSessionConnector? = null
    private var currentPlaylistItems: List<MediaMetadataCompat> = emptyList()
    private var currentMediaItemIndex: Int = 0
    private var startPlayingTime: Long = 0
    private var storyRegisterStartTime: Long = 0

    private val serviceScope = CoroutineScope(Dispatchers.Main)

    private var storyType: StoryType? = null
    private var storyModel: StoryModel? = null
    private var duration = 0L
    private var currentPlayingAudioHash = ""
    private var isForegroundService = false
    private val metadataBuilder = MediaMetadataCompat.Builder()


    private var lastKnownPosition: Long = 0L

    /**
     * life cycles
     */
    override fun onCreate() {
        super.onCreate()
        Logger.d(TAG, "onCreate is called ")

        // Initialize your ExoPlayer and other components here
        initialPlayer(applicationContext)

        // Start the service in the foreground with the placeholder notification
        startForeground(NotificationManager.DAILY_NOTIFICATION_ID, createPlaceholderNotification())

        // Build a PendingIntent that can be used to launch the UI.
        //Starting from Android 12, you need to specify one of the flags FLAG_IMMUTABLE or FLAG_MUTABLE when creating a PendingIntent.
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_IMMUTABLE or currentMediaItemIndex
        } else {
            currentMediaItemIndex
        }

        val sessionActivityPendingIntent =
            packageManager?.getLaunchIntentForPackage(packageName)?.let { sessionIntent ->
                PendingIntent.getActivity(this, 0, sessionIntent, flags)
            }

        // Create a MediaSessionCompat
        mediaSession = MediaSessionCompat(this, "YourMediaSessionTag")

        mediaSession.setSessionActivity(sessionActivityPendingIntent)

        // Set flags for media session
        mediaSession.setFlags(
            MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or
                    MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS
        )

        // Set the session's token so that client activities can communicate with it
        sessionToken = mediaSession.sessionToken

        mediaNotificationManager = MediaNotificationManager(
            this,
            mediaSession.sessionToken,
            PlayerNotificationListener()
        )

        mediaSessionConnector = MediaSessionConnector(mediaSession)
        mediaSession.isActive = true

        mediaSessionConnector?.setPlaybackPreparer(object : MediaSessionConnector.PlaybackPreparer {
            override fun onCommand(
                player: Player,
                command: String,
                extras: Bundle?,
                cb: ResultReceiver?,
            ): Boolean {
                Logger.d("BACK_PLAY", "onCommand is called ")
                return false
            }

            override fun getSupportedPrepareActions(): Long {
                return PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID or
                        PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID
            }

            override fun onPrepare(playWhenReady: Boolean) {
                // Implement the logic to prepare the player
            }

            override fun onPrepareFromMediaId(
                mediaId: String,
                playWhenReady: Boolean,
                extras: Bundle?,
            ) {
                handleOnPrepareFromMediaId()
            }

            override fun onPrepareFromSearch(
                query: String,
                playWhenReady: Boolean,
                extras: Bundle?,
            ) {
                // This method is not used in this example
            }

            override fun onPrepareFromUri(uri: Uri, playWhenReady: Boolean, extras: Bundle?) {
                // This method is not used in this example
            }
        })

        storyPlayer?.addListener(PlayerEventListener())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        // Start the service in the foreground with the placeholder notification
        if (!isServiceRunning()) {
            startForeground(
                NotificationManager.DAILY_NOTIFICATION_ID,
                createPlaceholderNotification()
            )
        }

        // Handle intent data
        val storyModel = intent?.getParcelableCompat<StoryModel>(PLAYBACK_STORY_STORY_MODEL)
        val storyType = intent?.serializableExtra(PLAYBACK_COMMAND_KEY) as? StoryType
        val audioFile = storyModel?.audioFile

        // Handle invalid data
        if (storyModel == null || storyType == null) {
            Logger.d(TAG, "Invalid storyModel or storyType -> stopping service")
            sendSessionEvent(STORY_PLAY_SOURCE_ERROR)
            stopSelf()
            return START_NOT_STICKY
        }

        this.storyModel = storyModel
        this.storyType = storyType

        when (storyType) {
            StoryType.DOWNLOADED -> {
                if (audioFile.isNullOrEmpty()) {
                    Logger.d(TAG, "Downloaded story has no audio file -> stopping service")
                    sendSessionEvent(STORY_PLAY_SOURCE_ERROR)

                    stopSelf()
                    return START_NOT_STICKY
                }

                if (currentPlayingAudioHash == audioFile) {
                    Logger.d(TAG, "Audio file is already loaded, continuing playback")
                    return START_STICKY
                }
                currentPlayingAudioHash = audioFile
                addStoryToPlayer(isOffline = true, null, audioFile)
            }

            StoryType.ONLINE -> {
                registerStoryHLS(entityId = storyModel.entityId)
            }
        }

        // Restore last known position if provided
        intent.getLongExtra(MediaPlaybackConstants.PLAYBACK_LAST_POSITION, 0L).takeIf { it > 0 }
            ?.let { pos ->
                Logger.d(TAG, "Restoring last known position = $pos")
                lastKnownPosition = pos
                preparePlayer()
            }

        return START_STICKY
    }


    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?,
    ): BrowserRoot {
        Logger.d("BACK_PLAY", "onGetRoot is called ")

        return BrowserRoot(getString(R.string.app_name), null)
    }

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>,
    ) {
        Logger.d("BACK_PLAY", "onLoadChildren is called ")
        result.sendResult(null)
    }

    override fun onBind(intent: Intent?): IBinder? {
        super.onBind(intent)
        Logger.d("BACK_PLAY", "onBind is called ")
        return super.onBind(intent)
    }

    /**
     * service
     */
    private fun isServiceRunning(): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Integer.MAX_VALUE)) {
            if (MediaPlaybackService::class.java.name.equals(service.service.className)) {
                return true
            }
        }
        return false
    }

    private fun handleOnPrepareFromMediaId() {
        val player = storyPlayer ?: return

        // Attach player to media session
        mediaSessionConnector?.setPlayer(player)

        // Prepare and start playback
        player.apply {
            prepare()
            playWhenReady = true
        }

        // Show playback notification
        mediaNotificationManager.showNotificationForPlayer(player)

        // Keep track of duration
        duration = player.duration
        Log.d(
            "DURATION_S",
            "DURATION set in onPrepareFromMediaId: ${player.duration.millisToTimeString()}"
        )

        mediaSession.setMetadata(metadataBuilder.build())

    }

    private fun setStoryMetaData(duration: Long) {

        if (!getStoryName().isNullOrEmpty()) {
            metadataBuilder.putString(
                MediaMetadataCompat.METADATA_KEY_TITLE,
                getStoryName()
            )
        }

        metadataBuilder.putLong(
            MediaMetadataCompat.METADATA_KEY_DURATION,
            duration
        )

        metadataBuilder.putString(
            MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON_URI,
            getStoryCoverUrl()
        )

        metadataBuilder.putString(
            MediaMetadataCompat.METADATA_KEY_ARTIST,
            getString(R.string.media_playback_artist_tittle)
        )

        getEntityId()?.let { metadataBuilder.putLong(EXTRA_ENTITY_ID, it) }

        storyType?.let { metadataBuilder.putString(PLAYBACK_COMMAND_KEY, it.name) }
    }

    /**
     * story model
     */

    fun getStoryName() = storyModel?.persianName

    fun getEntityId() = storyModel?.entityId

    fun getStoryCoverUrl(): String? {
        if (storyModel?.coverImage == null) return null
        return BuildConfig.IMAGE_BASE_URL + storyModel?.coverImage
    }


    /**
     * notification
     */
    private inner class PlayerNotificationListener :
        PlayerNotificationManager.NotificationListener {
        override fun onNotificationPosted(
            notificationId: Int,
            notification: Notification,
            ongoing: Boolean,
        ) {
            if (ongoing && !isForegroundService) {
                startForeground(notificationId, notification)
                isForegroundService = true
            }
        }

        override fun onNotificationCancelled(notificationId: Int, dismissedByUser: Boolean) {
            stopForeground(true)
            isForegroundService = false
            storyPlayer?.stop(true)
        }
    }


    private fun preparePlayer(mediaSource: MediaSource? = null) {
        storyPlayer?.apply {
            mediaSource?.let {
                setMediaSource(mediaSource)
            }
            prepare()
            playWhenReady = true
            seekTo(lastKnownPosition)
            lastKnownPosition = 0 // todo
        }
    }


    private fun createPlaceholderNotification(): Notification {
        return notificationManager.buildLoadingNotification()
    }


    /**
     * player
     */
    private fun initialPlayer(context: Context) {
        if (storyPlayer == null) {
            val builder = DefaultLoadControl.Builder()
            builder.setBackBuffer(1000, true)
            storyPlayer = ExoPlayer.Builder(context).setLoadControl(builder.build()).build()
        }
    }

    private fun addStoryToPlayer(
        isOffline: Boolean,
        linkHLS: String?,
        hash: String?
    ) {
        // Track play time if a story is already running
        if (storyPlayer?.isPlaying == true) {
            sendPlayStoryScreenTimeEvent()
        }
        startPlayingTime = System.currentTimeMillis()

        if (isOffline) {
            addDownloadedStoryToPlayer(hash)
            return
        }

        addOnlineStoryToPlayer(linkHLS)

    }

    private fun addOnlineStoryToPlayer(linkHLS: String?) {
        linkHLS ?: return

        val mediaSource = buildHlsMediaSource(
            linkHLS
        )
        preparePlayer(mediaSource)
        mediaSessionConnector?.setPlayer(storyPlayer)
        mediaSession.setCallback(MediaSessionCallback())
    }

    private fun addDownloadedStoryToPlayer(hash: String?) {
        hash ?: return

        serviceScope.launch(Dispatchers.Main) {
            val file = File(baseContext.filesDir, hash)
            val mediaItem = MediaItem.fromUri(file.absolutePath)

            storyPlayer?.setMediaItem(mediaItem)
        }
    }


    // Other methods for ExoPlayer setup, playback control, etc.
    // Inner class for handling media session actions
    private inner class MediaSessionCallback : MediaSessionCompat.Callback() {
        // Override methods to handle play, pause, stop, skip, etc.

        override fun onPlay() {
            // Handle play action here

            if (lastKnownPosition > 0) {
                preparePlayer()
            } else {
                storyPlayer?.playWhenReady = true
            }

            Log.d(TAG, "MediaSessionCallback onPlay()")
        }

        override fun onPause() {
            // Handle pause action here
            storyPlayer?.playWhenReady = false
            Log.d(TAG, "MediaSessionCallback onPause()")
        }

        override fun onSeekTo(pos: Long) {
            // Seek your media player to the specified position
            storyPlayer?.seekTo(pos)
            Log.d(TAG, "MediaSessionCallback onSeekTo()")
        }

        override fun onStop() {
            super.onStop()
            // Seek your media player to the specified position
            storyPlayer?.stop(true)
            Log.d(TAG, "MediaSessionCallback onStop()")
        }
    }

    private inner class PlayerEventListener : Player.Listener {

        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            Logger.d(TAG, "playbackState:  $playbackState")
            when (playbackState) {
                Player.STATE_BUFFERING,
                Player.STATE_READY,
                    -> {
                    Log.d(TAG, "STATE_READY STATE_BUFFERING")

                    storyPlayer?.let { storyPlayer ->

                        // Set metadata
                        setStoryMetaData(storyPlayer.duration)

                        mediaSession.setMetadata(metadataBuilder.build())
                        Log.d(
                            "DURATION_S",
                            "DURATION is set  onPlayerStateChanged  ${storyPlayer.duration.millisToTimeString()}"
                        )

                        sendStoryPreparationDurationEvent()
                    }

                    if (playbackState == Player.STATE_READY) {
                        mediaNotificationManager.showNotificationForPlayer(storyPlayer!!)
                    }
                }

                Player.STATE_ENDED -> {
                    Logger.d(TAG, "playbackState:  Player.STATE_ENDED ")

                    storyEndedEvent()

                    sendSessionEvent(STORY_ENDED)
                }

                else -> {

                }
            }
        }

        override fun onEvents(player: Player, events: Player.Events) {

            // we check this to recognize Player.STATE_ENDED
            if (events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                && events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
                && !events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)
            ) {
                Logger.d(
                    TAG,
                    "playbackState:  Player.STATE_ENDED or playing ended in middle og story "
                )
            }

            if (events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                || events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
                || events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)
            ) {
                currentMediaItemIndex = if (currentPlaylistItems.isNotEmpty()) {
                    Util.constrainValue(
                        player.currentMediaItemIndex,
                        /* min= */ 0,
                        /* max= */ currentPlaylistItems.size - 1
                    )
                } else 0
            }
        }

        override fun onPlayerError(error: PlaybackException) {

            Log.e(
                "PLAY_BACK",
                "Service - onPlayerError : " + error.errorCodeName + " (" + error.errorCode + ")"
            )

            if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                || error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND
            ) {
                sendSessionEvent(STORY_PLAY_SOURCE_ERROR)

            } else if (error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED) {
                sendSessionEvent(STORY_PLAY_INTERNET_ERROR)
//                storyPlayer?.stop()
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                    stopForeground(STOP_FOREGROUND_REMOVE)
//                } else {
//                    stopForeground(true)
//                }

                // ذخیره موقعیت فعلی و pause کردن
                lastKnownPosition = storyPlayer?.currentPosition ?: 0L
                storyPlayer?.pause()

            }

            sendPlayStoryErrorEvent(storyModel?.entityId ?: 0, getStoryName() ?: "")

        }
    }


    /**
     * register story
     */
    private fun registerStoryHLS(entityId: Long) {
        Log.d(TAG, "registerStoryHLS -> $entityId")

        serviceScope.launch {
            sendSessionEvent(REGISTER_ERROR_FALSE)
            sendSessionEvent(REGISTER_NO_LINK_FALSE)

            storyRegisterStartTime = System.currentTimeMillis()


            when (val result = mediaPlayBackRepositoryUseCase.registerStoryHLS(entityId)) {
                is Success -> {
                    sendStoryRegisterDurationEvent()
                    Log.d("HLS", result.data.toString())

                    addStoryToPlayer(
                        isOffline = false,
                        linkHLS = result.data.m3U8Link,
                        null
                    )
                }

                is ir.kidzyland.domain.base.Result.Error -> {
                    registerStoryErrorEvent(entityId, getStoryName() ?: "")

                    Log.d("HLS", result.error.toString())

                    when (result.error) {
                        Error.EmptyResult -> {
                            sendSessionEvent(REGISTER_NO_LINK_TRUE)
                        }

                        Error.NotFound -> {
                            sendSessionEvent(REGISTER_ERROR_NOT_FOUND)
                            sendSessionEvent(REGISTER_ERROR_TRUE)
                        }

                        Error.Internet -> {
                            sendSessionEvent(STORY_PLAY_SOURCE_ERROR)
                            sendSessionEvent(REGISTER_ERROR_TRUE)
                        }

                        else -> {
                            sendSessionEvent(STORY_PLAY_UNKNOWN_ERROR)
                            sendSessionEvent(REGISTER_ERROR_TRUE)
                        }
                    }
                }
            }
        }
    }

    private fun registerStoryErrorEvent(entityId: Long, persianName: String) {
        storyRegisterStartTime = 0
        eventManager.registerStoryErrorEvent(entityId, persianName)
    }

    private fun sendPlayStoryErrorEvent(entityId: Long, persianName: String) {
        eventManager.playStoryErrorEvent(
            entityId, persianName
        )
    }

    private fun sendStoryRegisterDurationEvent() {
        if (storyRegisterStartTime != 0L) {
            eventManager.storyRegisterDurationEvent(
                calculateTimeDifference(
                    storyRegisterStartTime,
                    System.currentTimeMillis()
                )
            )
        }
    }

    private fun sendStoryPreparationDurationEvent() {
        if (storyRegisterStartTime != 0L) {
            eventManager.storyPreparationDurationEvent(
                calculateTimeDifference(storyRegisterStartTime, System.currentTimeMillis())
            )
            storyRegisterStartTime = 0L
        }
    }


    /**
     * meta data
     */
    private fun sendSessionEvent(event: Int) {
        //we use META_DATA_KEY for mediaSource error and event
        val extras = Bundle().apply {
            putInt(META_DATA_KEY, event)
        }

        mediaSession.sendSessionEvent(CUSTOM_EVENT_KEY, extras)
    }

    /**
     * hls media source
     */
    private fun buildHlsMediaSource(
        linkHls: String
    ): MediaSource {
        val headers = mapOf(
            "Authorization" to "Bearer ${refreshUserTokenRepositoryUseCase.getToken()}"
        )

        val httpDataSourceFactory =
            CustomHttpDataSource.Factory(refreshUserTokenRepositoryUseCase).apply {
                setDefaultRequestProperties(headers)
            }

        val mediaItem = MediaItem.fromUri(linkHls)

        return HlsMediaSource.Factory(httpDataSourceFactory)
            .createMediaSource(mediaItem)
    }


    /**
     * destroy
     */
    override fun onDestroy() {
        Log.e(TAG, "Service - onDestroy called")

        cleanUpResources()
        CoroutineScope(Dispatchers.Main).launch {
            delay(100)
            stopSelf()
        }

        serviceScope.cancel()
        mediaNotificationManager.release()
    }

    private fun cleanUpResources() {
        Log.e(TAG, "Service - cleanUpResources called")

        mediaSession.release()
        storyPlayer?.stop(true)
        storyPlayer?.release()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
    }

    /**
     * events
     */
    private fun storyEndedEvent() {
        eventManager.storyEndedEvent(
            storyModel?.entityId ?: 0,
            getStoryName() ?: ""
        )
    }

    private fun sendPlayStoryScreenTimeEvent() {
        val timeEnd = System.currentTimeMillis()
        eventManager.playStoryScreenTimeEvent(
            storyModel?.entityId ?: 0,
            getStoryName() ?: "",
            timeEnd - startPlayingTime
        )
    }

}