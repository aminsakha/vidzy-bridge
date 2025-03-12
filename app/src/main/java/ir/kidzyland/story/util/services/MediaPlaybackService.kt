package ir.kidzyland.story.util.services

import android.app.ActivityManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.IBinder
import android.os.ResultReceiver
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.text.TextUtils
import android.util.Log
import androidx.core.app.NotificationCompat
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
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.util.TokenRefresher
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.util.CustomHttpDataSource
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.services.MediaPlaybackConstants.IS_LOADING_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.IS_LOADING_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_ONLINE_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_COVER_IMAGE_URL
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_ENTITY_ID
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_MODEL_HASH
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_MODEL_SUBMITTED
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_NAME
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_NARRATOR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYER_WENT_BACKGROUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_ENDED
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_INTERNET_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR_NOT_FOUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_UNKNOWN_ERROR
import ir.kidzyland.story.view.utils.extension.millisToTimeString
import ir.kidzyland.story.viewmodel.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


@AndroidEntryPoint
class MediaPlaybackService : MediaBrowserServiceCompat() {

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    @Inject
    lateinit var profileRepositoryUseCase: ProfileRepositoryUseCase

    @Inject
    lateinit var storyPreferences: StoryPreferences

    @Inject
    lateinit var tokenRefresher: TokenRefresher

    @Inject
    lateinit var eventManager: EventManager

    private lateinit var notificationManager: UampNotificationManager
    private lateinit var mediaSession: MediaSessionCompat
    private var storyPlayer: ExoPlayer? = null
    private var mediaSessionConnector: MediaSessionConnector? = null
    private var currentPlaylistItems: List<MediaMetadataCompat> = emptyList()
    private var currentMediaItemIndex: Int = 0
    private var startPlayingTime: Long = 0
    private var storyRegisterStartTime: Long = 0

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var countDownTimer: CountDownTimer? = null

    private var submitted = false
    private var storyTypeTemp = ""
    private var storyName = ""
    private var entityId = 0L
    private var duration = 0L
    private var narrator = ""
    private var bigIcon = ""
    private var lastHash = ""
    private var iconUri: Uri? = null
    private var isForegroundService = false
    private val metadataBuilder = MediaMetadataCompat.Builder()


    private var lastKnownPosition: Long = 0L


    companion object {
        private const val TAG = "PLAY_BACK"
    }

    private fun createPlaceholderNotification(): Notification {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = NotificationManager.CHANNEL_NAME
            val descriptionText = NotificationManager.CHANNEL_NAME
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel =
                NotificationChannel(NotificationManager.CHANNEL_ID, name, importance).apply {
                    description = descriptionText
                }
            // Register the channel with the system
            val notificationManager1: android.app.NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager1.createNotificationChannel(channel)
        }

        // Create a notification with a placeholder message or icon
        // This is just an example; adjust according to your app's design
        return NotificationCompat.Builder(this, NotificationManager.CHANNEL_ID)
            .setContentTitle("Loading...")
            .setSmallIcon(R.drawable.ic_parande_64)
            .build()
    }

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

        notificationManager = UampNotificationManager(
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
                TODO("Not yet implemented")
                Logger.d("BACK_PLAY", "onCommand is called ")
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
                // Implement the logic to prepare the player from a media ID
                serviceScope.launch {
                    withContext(Dispatchers.Main) {
                        storyPlayer?.let { storyPlayer ->

                            mediaSessionConnector?.setPlayer(storyPlayer)
                            storyPlayer.prepare()
                            storyPlayer.playWhenReady = true

                            notificationManager.showNotificationForPlayer(storyPlayer)

                            if (storyName.isNotEmpty()) {
                                metadataBuilder.putString(
                                    MediaMetadataCompat.METADATA_KEY_TITLE,
                                    storyName
                                )
                            }

                            if (narrator.isNotEmpty()) {
                                metadataBuilder.putString(
                                    MediaMetadataCompat.METADATA_KEY_ARTIST,
                                    narrator
                                )
                            }

                            metadataBuilder.putLong(
                                MediaMetadataCompat.METADATA_KEY_DURATION,
                                storyPlayer.duration
                            )

                            duration = storyPlayer.duration
                            Log.d(
                                "DURATION_S",
                                "DURATION is set  onPrepareFromMediaId  ${storyPlayer.duration.millisToTimeString()}"
                            )
                            mediaSession.setMetadata(metadataBuilder.build())
                        }
                    }
                }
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

    private inner class PlayerNotificationListener :
        PlayerNotificationManager.NotificationListener {
        override fun onNotificationPosted(
            notificationId: Int,
            notification: Notification,
            ongoing: Boolean,
        ) {
            if (ongoing && !isForegroundService) {
                ContextCompat.startForegroundService(
                    applicationContext,
                    Intent(applicationContext, this@MediaPlaybackService.javaClass)
                )

                startForeground(notificationId, notification)
                isForegroundService = true
            }
        }

        override fun onNotificationCancelled(notificationId: Int, dismissedByUser: Boolean) {
            stopForeground(true)
            isForegroundService = false
            storyPlayer?.stop(true)
            countDownTimer?.cancel()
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
                    buildCustomMetadata(IS_LOADING_TRUE)

                    serviceScope.launch {
                        withContext(Dispatchers.Main) {
                            storyPlayer?.let { storyPlayer ->

                                if (storyName.isNotEmpty()) {
                                    metadataBuilder.putString(
                                        MediaMetadataCompat.METADATA_KEY_TITLE,
                                        storyName
                                    )
                                }

                                metadataBuilder.putString(
                                    MediaMetadataCompat.METADATA_KEY_ARTIST,
                                    "قصه\u200cهای صوتی پرنده"
                                )

                                metadataBuilder.putLong(
                                    MediaMetadataCompat.METADATA_KEY_DURATION,
                                    storyPlayer.duration
                                )

                                metadataBuilder.putString(
                                    MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON_URI,
                                    iconUri.toString()
                                )

                                mediaSession.setMetadata(metadataBuilder.build())
                                Log.d(
                                    "DURATION_S",
                                    "DURATION is set  onPlayerStateChanged  ${storyPlayer.duration.millisToTimeString()}"
                                )

                                sendStoryPreparationDurationEvent()
                            }
                        }
                    }
                    if (playbackState == Player.STATE_READY) {
                        buildCustomMetadata(IS_LOADING_FALSE)
                        notificationManager.showNotificationForPlayer(storyPlayer!!)
                    }
                }

                else -> {
                    if (playbackState == Player.STATE_ENDED) {
                        createUserStoryInfo()
                        Logger.d(TAG, "playbackState:  Player.STATE_ENDED ")

                        eventManager.storyEndedEvent(entityId, storyName)

                        if (storyTypeTemp == PLAYBACK_COMMAND_KEY_ONLINE_STORY) {

                            MainViewModel.nextStoryModel?.let {
                                buildCustomMetadata(STORY_ENDED)
                                registerStoryHLS(MainViewModel.nextStoryModel!!.entityId)
                                isForegroundService = false
                                notificationManager.hideNotification()
                            } ?: run {
                                MainViewModel.nextStoryModel = null
                                storyPlayer?.pause()
                                storyPlayer?.seekTo(0)
                            }

                        } else {
                            MainViewModel.nextStoryModel = null
                            storyPlayer?.pause()
                            storyPlayer?.seekTo(0)
                        }
                    }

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
                buildCustomMetadata(STORY_PLAY_SOURCE_ERROR)

            } else if (error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED) {
                buildCustomMetadata(STORY_PLAY_INTERNET_ERROR)
//                storyPlayer?.stop()
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                    stopForeground(STOP_FOREGROUND_REMOVE)
//                } else {
//                    stopForeground(true)
//                }

                // ذخیره موقعیت فعلی و pause کردن
                lastKnownPosition = storyPlayer?.currentPosition ?: 0L
                storyPlayer?.pause()
                buildCustomMetadata(STORY_PLAY_INTERNET_ERROR)

            }

            sendPlayStoryErrorEvent(entityId, storyName)

        }
    }

    private fun createUserStoryInfo() {
        CoroutineScope(Dispatchers.IO).launch {
            storyRepositoryUseCase.createUserStoryInfo(
                entityId,
                storyName,
                startPlayingTime,
                System.currentTimeMillis(),
                duration
            )
        }
    }

    private fun sendPlayStoryScreenTimeEvent() {
        val timeEnd = System.currentTimeMillis()
        eventManager.playStoryScreenTimeEvent(entityId, storyName, timeEnd - startPlayingTime)
    }

    private fun isServiceRunning(): Boolean {
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Integer.MAX_VALUE)) {
            if (MediaPlaybackService::class.java.name.equals(service.service.className)) {
                return true
            }
        }
        return false
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        // Start the service in the foreground with the placeholder notification
        if (!isServiceRunning()) {
            startForeground(
                NotificationManager.DAILY_NOTIFICATION_ID,
                createPlaceholderNotification()
            )
        }

        intent?.let {
            if (it.getBooleanExtra(PLAYER_WENT_BACKGROUND, false)) {
                startWentBackgroundTimer()
            }

            if (it.getStringExtra(PLAYBACK_STORY_NAME).toString() != "null") {
                storyName = it.getStringExtra(PLAYBACK_STORY_NAME).toString()
                entityId = it.getLongExtra(PLAYBACK_STORY_ENTITY_ID, 0)
                narrator = it.getStringExtra(PLAYBACK_STORY_NARRATOR).toString()
                bigIcon = it.getStringExtra(PLAYBACK_STORY_COVER_IMAGE_URL).toString()
                iconUri = bigIcon.let { url -> Uri.parse(url) }
            }
        }

        intent?.let {
            submitted = it.getBooleanExtra(PLAYBACK_STORY_MODEL_SUBMITTED, false)
            val storyType = it.getStringExtra(PLAYBACK_COMMAND_KEY)
            val audioFile = it.getStringExtra(PLAYBACK_STORY_MODEL_HASH)
            storyType?.let {
                storyTypeTemp = storyType
            }
            if (storyType == PLAYBACK_COMMAND_KEY_ONLINE_STORY)
                registerStoryHLS(entityId)
            else
                audioFile?.let { hash ->
                    if (lastHash != hash) {
                        lastHash = hash
                        addStoryToPlayer(storyType, null, hash)
                    }
                }
        }

        intent?.getLongExtra(MediaPlaybackConstants.PLAYBACK_LAST_POSITION, 0L)?.let { pos ->
            Logger.d(TAG, "onStartCommand() -> getLongExtra() = $pos ")
            if (pos > 0) {
                lastKnownPosition = pos
                preparePlayer()
            }
        }
        return START_STICKY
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


    private fun startWentBackgroundTimer() {
        countDownTimer?.cancel()
        Log.i("TIMER", "Starting timer...")
        countDownTimer = object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                Log.i("TIMER", "Countdown seconds remaining: " + millisUntilFinished / 1000)
            }

            override fun onFinish() {
                Log.i("TIMER", "Timer finished")
                if (storyPlayer?.isPlaying == true)
                    eventManager.sendPlayerWentBackgroundEvent(storyName!!)
                else
                    Log.i("TIMER", "Player is not Playing")

                countDownTimer?.cancel()
            }
        }
        countDownTimer?.start()
    }

    override fun onBind(intent: Intent?): IBinder? {
        super.onBind(intent)
        Logger.d("BACK_PLAY", "onBind is called ")
        return super.onBind(intent)
    }

    private fun addStoryToPlayer(storyType: String?, linkHLS: String?, hash: String?) {
        if (storyPlayer?.isPlaying == true) {
            sendPlayStoryScreenTimeEvent()
        }
        startPlayingTime = System.currentTimeMillis()

        if (storyType == PLAYBACK_COMMAND_KEY_ONLINE_STORY) {
            serviceScope.launch {
                withContext(Dispatchers.Main) {

                    storyPlayer?.apply {

                        linkHLS?.let {
                            val headersMap = HashMap<String, String>()
                            headersMap["Authorization"] =
                                "Bearer ${storyRepositoryUseCase.getToken()}"

                            val defaultHttpDataSourceFactory =
                                CustomHttpDataSource.Factory(tokenRefresher)
                            defaultHttpDataSourceFactory.setDefaultRequestProperties(headersMap)
                            val mediaItem =
                                MediaItem.fromUri(linkHLS)
                            val mediaSource =
                                HlsMediaSource.Factory(defaultHttpDataSourceFactory)
                                    .createMediaSource(mediaItem)

                            preparePlayer(mediaSource)
                            mediaSessionConnector?.setPlayer(storyPlayer)
                            addOneToGuestPlayedStoryCount()
                        }
                    }
                    mediaSession.setCallback(MediaSessionCallback())
                }
            }

        } else if (storyType == PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY) {
            hash?.let {
                serviceScope.launch {
                    withContext(Dispatchers.Main) {
                        val file = File(baseContext.filesDir.path)
                        val mediaItem: MediaItem =
                            MediaItem.fromUri("${file.path}/${it}")

                        storyPlayer?.apply {
                            setMediaItem(mediaItem)
                        }
                    }
                }
            }
        }
    }

    private fun initialPlayer(context: Context) {
        if (storyPlayer == null) {
            val builder = DefaultLoadControl.Builder()
            builder.setBackBuffer(1000, true)
            storyPlayer = ExoPlayer.Builder(context).setLoadControl(builder.build()).build()
        }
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

    fun registerStoryHLS(entityId: Long) {
        Log.d(TAG, "registerStoryHLS -> $entityId")

        serviceScope.launch {
            buildCustomMetadata(IS_LOADING_TRUE)
            buildCustomMetadata(REGISTER_ERROR_FALSE)
            buildCustomMetadata(REGISTER_NO_LINK_FALSE)

            storyRegisterStartTime = System.currentTimeMillis()


            when (val result = storyRepositoryUseCase.registerStoryHLS(entityId)) {
                is ir.kidzyland.domain.base.Result.Success -> {
                    if (profileRepositoryUseCase.isLoggedIn() && !submitted) {
                        getSuggestedStories(entityId.toInt())
                    } else {
                        MainViewModel.nextStoryModel = null
                    }

                    sendStoryRegisterDurationEvent()
                    Log.d("HLS", result.data.toString())

                    result.data.let { hlsItem ->
                        Log.d("NEW_TEST", "registerStoryHLS -> $hlsItem")

                        if (TextUtils.isEmpty(hlsItem.m3U8Link)) {
                            buildCustomMetadata(REGISTER_NO_LINK_TRUE)
                            buildCustomMetadata(REGISTER_NO_LINK_TRUE)
                            Log.d(
                                "NEW_TEST",
                                "registerStoryHLS -> buildCustomMetadata(REGISTER_NO_LINK_TRUE)"
                            )
                            return@launch
                        }

                        hlsItem.m3U8Link?.let {
                            addStoryToPlayer(
                                PLAYBACK_COMMAND_KEY_ONLINE_STORY,
                                linkHLS = hlsItem.m3U8Link!!,
                                null
                            )
                        }
                    }
                }

                is ir.kidzyland.domain.base.Result.Error -> {
                    registerStoryErrorEvent(entityId, storyName)

                    Log.d("HLS", result.error.toString())

                    when (result.error) {
                        Error.NotFound -> {
                            buildCustomMetadata(STORY_PLAY_SOURCE_ERROR_NOT_FOUND)
                        }

                        Error.AccessDenied -> {
                        }

                        Error.Internet -> {
                            buildCustomMetadata(STORY_PLAY_SOURCE_ERROR)
                            buildCustomMetadata(REGISTER_ERROR_TRUE)
                        }

                        else -> {
                            buildCustomMetadata(STORY_PLAY_UNKNOWN_ERROR)
                            buildCustomMetadata(REGISTER_ERROR_TRUE)
                        }
                    }
                }
            }
        }
    }

    private var getNextStoryCounter = 3
    private fun getSuggestedStories(storyId: Int) {
        serviceScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories(
                storyId,
                profileRepositoryUseCase.isLoggedIn()
            )) {
                is ir.kidzyland.domain.base.Result.Success -> {
                    if (result.data.isNotEmpty()) {
                        MainViewModel.nextStoryModel = result.data.first().toPresentation()
                        Log.d(
                            "NEXTSTORY",
                            " set Next Story === ${MainViewModel.nextStoryModel!!.persianName}"
                        )
                        getNextStoryCounter = 3
                    }
                }

                is ir.kidzyland.domain.base.Result.Error -> {
                    if (getNextStoryCounter > 0) {
                        getSuggestedStories(storyId)
                        getNextStoryCounter--
                    }
                }
            }
        }
    }

    private fun addOneToGuestPlayedStoryCount() {
        val advertisingId = profileRepositoryUseCase.getAdvertisingId()
        advertisingId?.let {
            serviceScope.launch {
                profileRepositoryUseCase.addGuestPlayedStory(advertisingId)
            }
        }
    }

    private fun buildCustomMetadata(event: Long) {
        //we use METADATA_KEY_YEAR for mediaSource error and event
        metadataBuilder.putLong(
            MediaMetadataCompat.METADATA_KEY_YEAR,
            event
        )
        mediaSession.setMetadata(metadataBuilder.build())

        metadataBuilder.putLong(
            MediaMetadataCompat.METADATA_KEY_YEAR,
            0
        )
        mediaSession.setMetadata(metadataBuilder.build())
    }

    override fun onDestroy() {
        Log.e(TAG, "Service - onDestroy called")

        cleanUpResources()
        CoroutineScope(Dispatchers.IO).launch {
            delay(100)
            stopSelf()
        }
    }

    private fun cleanUpResources() {
        Log.e(TAG, "Service - cleanUpResources called")

        mediaSession.release()
        storyPlayer?.stop(true)
        storyPlayer?.release()
        countDownTimer?.cancel()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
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
}