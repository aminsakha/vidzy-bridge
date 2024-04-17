package ir.kidzyland.story.util.services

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
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.media.MediaBrowserServiceCompat
import com.fanap.android.offlinestream.data.model.ErrorOutPut
import com.fanap.android.offlinestream.data.model.FileSetup
import com.fanap.android.offlinestream.progressivedatasource.EventListenerImp
import com.fanap.android.offlinestream.progressivedatasource.ProgressiveSourceHelper
import com.fanap.android.offlinestream.util.Constants
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ext.mediasession.MediaSessionConnector
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.ui.PlayerNotificationManager
import com.google.android.exoplayer2.util.Util
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.connectivitymanager.CheckConnectivityModule
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_DOWNLOADED_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_COMMAND_KEY_ONLINE_STORY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_COVER_IMAGE_URL
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_ENTITY_ID
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_MODEL_HASH
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_MODEL_Link
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_MODEL_SIZE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_NAME
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYBACK_STORY_NARRATOR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.PLAYER_WENT_BACKGROUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_ENDED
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
class MediaPlaybackService : MediaBrowserServiceCompat(), EventListenerImp {

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    private var dataSourceManager: ProgressiveSourceHelper? = null
    private var storyPlayer: ExoPlayer? = null

    private lateinit var notificationManager: UampNotificationManager
    private lateinit var mediaSession: MediaSessionCompat
    private var mediaSessionConnector: MediaSessionConnector? = null
    private var currentPlaylistItems: List<MediaMetadataCompat> = emptyList()
    private var currentMediaItemIndex: Int = 0
    private var startPlayingTime: Long = 0

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var countDownTimer: CountDownTimer? = null

    private var storyName = ""
    private var entityId = 0L
    private var duration = 0L
    private var narrator = ""
    private var bigIcon = ""
    private var lastHash = ""
    private var iconUri: Uri? = null
    private var isForegroundService = false
    private var refreshTokenCounter = 0
    private val metadataBuilder = MediaMetadataCompat.Builder()

    companion object {
        private const val SERVER_ADDRESS_PRODUCTION = "https://offline-stream.pod.ir:80/"
        private const val SERVER_ADDRESS_SANDBOX = "https://sandbox-offline-stream.pod.ir"
        private const val REFRESH_TOKEN_MAX_COUNTER = 3
        private const val TAG = "MediaPlaybackService"
    }

    private fun createPlaceholderNotification(): Notification {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = NotificationManager.CHANNEL_NAME
            val descriptionText = NotificationManager.CHANNEL_NAME
            val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(NotificationManager.CHANNEL_ID, name, importance).apply {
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
        Logger.d("BACK_PLAY", "onCreate is called ")

        // Initialize your ExoPlayer and other components here
        initialPlayer(applicationContext)

        // Create a placeholder notification
        val placeholderNotification = createPlaceholderNotification()

        // Start the service in the foreground with the placeholder notification
        startForeground(NotificationManager.DAILY_NOTIFICATION_ID, placeholderNotification)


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
                cb: ResultReceiver?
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
                extras: Bundle?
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
                            mediaSession.setMetadata(metadataBuilder.build())
                        }
                    }
                }
            }

            override fun onPrepareFromSearch(
                query: String,
                playWhenReady: Boolean,
                extras: Bundle?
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
            storyPlayer?.playWhenReady = true
            Log.d("PLAYS_TATE", "onPlay()")
        }

        override fun onPause() {
            // Handle pause action here
            storyPlayer?.playWhenReady = false
            Log.d("PLAYS_TATE", "onPause()")
        }

        override fun onSeekTo(pos: Long) {
            // Seek your media player to the specified position
            storyPlayer?.seekTo(pos)
            Log.d("PLAYS_TATE", "onSeekTo()")
        }

        override fun onStop() {
            super.onStop()
            // Seek your media player to the specified position
            storyPlayer?.stop(true)
            Log.d("PLAYS_TATE", "onSeekTo()")
        }
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?
    ): BrowserRoot {
        Logger.d("BACK_PLAY", "onGetRoot is called ")

        return BrowserRoot(getString(R.string.app_name), null)
    }

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>
    ) {
        Logger.d("BACK_PLAY", "onLoadChildren is called ")
        result.sendResult(null)
    }

    private inner class PlayerNotificationListener :
        PlayerNotificationManager.NotificationListener {
        override fun onNotificationPosted(
            notificationId: Int,
            notification: Notification,
            ongoing: Boolean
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
                Player.STATE_READY -> {
                    Log.d("PLAYS_TATE", "STATE_READY STATE_BUFFERING")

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
                            }
                        }
                    }
                    if (playbackState == Player.STATE_READY)
                        notificationManager.showNotificationForPlayer(storyPlayer!!)
                }

                else -> {
                    if (playbackState == Player.STATE_ENDED) {
                        createUserStoryInfo()

                        Logger.d(TAG, "playbackState:  Player.STATE_ENDED ")


                        nextStory?.let {
                            registerStory(nextStory!!.entityId)
                        }

                        eventManager.storyEndedEvent(entityId, storyName)


                        //we use METADATA_KEY_YEAR for mediaSource error and end event
                        metadataBuilder.putLong(
                            MediaMetadataCompat.METADATA_KEY_YEAR,
                            STORY_ENDED
                        )
                        mediaSession.setMetadata(metadataBuilder.build())

                        metadataBuilder.putLong(
                            MediaMetadataCompat.METADATA_KEY_YEAR,
                            0
                        )
                        mediaSession.setMetadata(metadataBuilder.build())
                    }
                    isForegroundService = false
                    notificationManager.hideNotification()
                }
            }
        }

        override fun onEvents(player: Player, events: Player.Events) {

            if (events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                && events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
                && !events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)
            ) {
//                createUserStoryInfo()

                Logger.d(TAG, "playbackState:  Player.STATE_ENDED 2222222222222222 ")





                notificationManager.hideNotification()
                nextStory?.let {
                    registerStory(nextStory!!.entityId)
                }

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
            var message = "R.string.generic_error;"
            Log.e("TAG", "Player error: " + error.errorCodeName + " (" + error.errorCode + ")")
            if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                || error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND
            ) {
                message = "story not found"
            }
            Toast.makeText(
                applicationContext,
                message,
                Toast.LENGTH_LONG
            ).show()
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

    private fun updateTokenAndResume(userToken: String) {
//        storyIsLoading.value = true
        dataSourceManager?.let {
            Logger.d("BACK_PLAY", "updateTokenAndResume() New Token = $userToken")
            it.updateTokenAndContinue(userToken)
        }
    }

    private fun refreshTokenAndSetMediaSource() {
        serviceScope.launch {
//            storyIsLoading.value = true
//            slideIsLoading.value = true
            when (val result = storyRepositoryUseCase.refreshToken().also {
//                slideIsLoading.value = false
            }) {
                is ir.kidzyland.domain.base.Result.Success -> {
                    refreshTokenCounter = 0
                    storyRepositoryUseCase.getToken()?.let {
                        Logger.d("BACK_PLAY", "refreshToken() NewToken = $it")
                        updateTokenAndResume(it)
                    }
                }

                is ir.kidzyland.domain.base.Result.Error -> {
                    Logger.d("BACK_PLAY", "refreshToken() Error = ${result.error}")
                    refreshTokenCounter++
                    if (refreshTokenCounter <= REFRESH_TOKEN_MAX_COUNTER) {
                        refreshTokenAndSetMediaSource()
                    } else {
//                        handleError(result.error)
                    }
                }
            }
        }
    }

    override fun onError(error: ErrorOutPut?) {
        super.onError(error)
//        eventManager.playStoryErrorEvent(entityId, storyName)

        when (error?.errorCode?.toInt()) {
            Constants.ERROR_CODE_UNAUTHORIZED -> {
                Logger.d("BACK_PLAY", "onError SDK : refreshTokenAndSetMediaSource()")
                refreshTokenAndSetMediaSource()

                eventManager.playStoryErrorEvent(entityId, storyName)
            }

            Constants.ERROR_CODE_NOT_FOUND -> {
                Logger.d("BACK_PLAY", "onError SDK : updateProgressiveLinkAndResume()")
                // we handle this in Single story viewModel and register story again

                eventManager.playStoryErrorEvent(entityId, storyName)
            }

            Constants.ERROR_CODE_TIMEOUT -> {
                dataSourceManager?.cancelTimeOutAndContinue()
                Logger.d("SingleStoryViewModel", "get timeout")
                if (CheckConnectivityModule.checkHasConnectionAndInternet() != CheckConnectivityModule.ConnectivityState.HASINTERNET) {
                    Logger.d("SingleStoryViewModel", "no internet")
//                    errorEvent.postValue(ErrorEvent(textRes = R.string.error_no_network_try_again))

                    //we use METADATA_KEY_YEAR for mediaSource error
                    metadataBuilder.putLong(
                        MediaMetadataCompat.METADATA_KEY_YEAR,
                        Constants.ERROR_CODE_TIMEOUT.toLong()
                    )
                    mediaSession.setMetadata(metadataBuilder.build())
                }
                eventManager.playStoryErrorEvent(entityId, storyName)
            }

            Constants.ERROR_CODE_NOTING_FETCH -> {
                //we use METADATA_KEY_YEAR for mediaSource error
                metadataBuilder.putLong(
                    MediaMetadataCompat.METADATA_KEY_YEAR,
                    Constants.ERROR_CODE_NOTING_FETCH.toLong()
                )
                mediaSession.setMetadata(metadataBuilder.build())
            }

            else -> {
                //we use METADATA_KEY_YEAR for mediaSource error
                metadataBuilder.putLong(
                    MediaMetadataCompat.METADATA_KEY_YEAR,
                    0
                )
                mediaSession.setMetadata(metadataBuilder.build())
                eventManager.playStoryErrorEvent(entityId, storyName)
            }
        }
    }

    override fun onMediaSourcePrepared(mediaSource: MediaSource?) {
        super.onMediaSourcePrepared(mediaSource)

        serviceScope.launch {
            withContext(Dispatchers.Main) {
                storyPlayer?.let { storyPlayer ->
                    mediaSource?.let { mediaSource ->
                        storyPlayer.addMediaSource(mediaSource)
                    }
                    mediaSessionConnector?.setPlayer(storyPlayer)
                    storyPlayer.prepare()
                    storyPlayer.playWhenReady = true

                    metadataBuilder.putLong(
                        MediaMetadataCompat.METADATA_KEY_DURATION,
                        storyPlayer.duration
                    )
                    mediaSession.setMetadata(metadataBuilder.build())
                }

                getSuggestedStories(entityId.toInt())
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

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
            val storyType = it.getStringExtra(PLAYBACK_COMMAND_KEY)
            val size = it.getLongExtra(PLAYBACK_STORY_MODEL_SIZE, 0)
            val link = it.getStringExtra(PLAYBACK_STORY_MODEL_Link)
            val hash = it.getStringExtra(PLAYBACK_STORY_MODEL_HASH)

            hash?.let {
                if (lastHash != hash) {
                    lastHash = hash
                    addStoryToPlayer(storyType, link, size, hash)
                }
            }
        }

        return START_NOT_STICKY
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

    private fun addStoryToPlayer(storyType: String?, link: String?, size: Long, hash: String?) {
        if (storyPlayer?.isPlaying == true) {
            sendPlayStoryScreenTimeEvent()
        }
        startPlayingTime = System.currentTimeMillis()

        if (storyType == PLAYBACK_COMMAND_KEY_ONLINE_STORY) {
            serviceScope.launch {
                withContext(Dispatchers.Main) {
                    storyPlayer?.apply {
                        dataSourceManager?.prepareStreaming(
                            FileSetup.Builder().setProgressiveLink(link).setSize(size).build()
                        )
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
        if (dataSourceManager == null) {
            dataSourceManager = ProgressiveSourceHelper.Factory(
                if (BuildConfig.DEBUG) SERVER_ADDRESS_SANDBOX
                else SERVER_ADDRESS_PRODUCTION
            ).setListener(this@MediaPlaybackService)
                .setToken(storyRepositoryUseCase.getToken()).createProgressiveDataSource()
        }
        dataSourceManager?.let {
            if (BuildConfig.DEBUG) it.activeLog()
        }

        if (storyPlayer == null) {
            val builder = DefaultLoadControl.Builder()
            builder.setBackBuffer(1000, true)
            storyPlayer = ExoPlayer.Builder(context).setLoadControl(builder.build()).build()
        }
    }

    fun registerStory(entityId: Long) {
//        sendPlayStoryErrorEventsOnce = true
        serviceScope.launch {
//            storyIsLoading.value = true
//            registerError.value = false

//            SingleStoryViewModel.storyRegisterStartTime = System.currentTimeMillis()
//            SingleStoryViewModel.newStoryPreparation = true

//            Logger.d("SingleStoryViewModel", "entityId = ${storyModel.entityId}")
            when (val result = storyRepositoryUseCase.registerStory(entityId)) {
                is ir.kidzyland.domain.base.Result.Success -> {
//                    getSuggestedStories(storyModel.entityId.toInt())
//                    sendStoryRegisterDurationEvent()

                    result.data.let { streamItem ->
                        if (TextUtils.isEmpty(streamItem.link)) {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                            return@launch
                        }
//                        downloadLinkLiveData.value = streamItem.link
//                        downloadSizeLiveData.value = streamItem.size
//                        downloadSize = streamItem.size

                        val storyType = PLAYBACK_COMMAND_KEY_ONLINE_STORY
                        val size = streamItem.size
                        val link = streamItem.link
                        val hash = storyModel.audioFile

//                        addOneToGuestPlayedStory()

                        val playStoryInBackgroundIntent =
                            Intent(
                                this@MediaPlaybackService,
                                MediaPlaybackService::class.java
                            )
                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_COMMAND_KEY,
                            storyType
                        )
                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_ENTITY_ID,
                            entityId
                        )
                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_MODEL_SIZE,
                            size
                        )
                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_MODEL_Link,
                            link
                        )

                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_MODEL_HASH,
                            hash
                        )

                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_NAME,
                            nextStory?.persianName
                        )
                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_NARRATOR,
                            nextStory?.narrators
                        )

                        playStoryInBackgroundIntent.putExtra(
                            PLAYBACK_STORY_COVER_IMAGE_URL,
                            BuildConfig.IMAGE_BASE_URL + nextStory?.coverImage
                        )

                        onStartCommand(playStoryInBackgroundIntent, 0, 1)
                        MainViewModel.selectedStoryModel = nextStory

//                        ContextCompat.startForegroundService(
//                            this@MediaPlaybackService,
//                            playStoryInBackgroundIntent
//                        )
                    }
                }

                is ir.kidzyland.domain.base.Result.Error -> {
//                    storyIsLoading.value = false
//                    registerStoryErrorEvent()

                    when (result.error) {
                        Error.NotFound -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                        }

                        Error.Internet -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
//                            registerError.value = true
                        }

                        else -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
//                            registerError.value = true
                        }
                    }
                }
            }
        }
    }

    //    val suggestedStories: MutableList<StoryModel> = arrayListOf()
    private var nextStory: StoryModel? = null
    private fun getSuggestedStories(storyId: Int) {
//        suggestedStories.clear()
        serviceScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories(
                storyId,
                true
//                profileRepositoryUseCase.isLoggedIn()
            )
            ) {
                is ir.kidzyland.domain.base.Result.Success -> {
                    if (result.data.isNotEmpty()) {
//                        suggestedStories.addAll(result.data.map { it.toPresentation() })

//                       if (nextStory!=null)  {
//                            if (nextStory!!.persianName==result.data.first().toPresentation().persianName)
//                                nextStory = result.data[1].toPresentation()
//                        }else{
                        nextStory = result.data.first().toPresentation()
                        MainViewModel.nextStoryModel = nextStory
//                       }

                        Logger.d(TAG, "nextStory:  ${nextStory!!.persianName}")
                    }
                }

                is ir.kidzyland.domain.base.Result.Error -> {
//                    handleError(result.error)
                }
            }
        }
    }

    override fun onDestroy() {
        mediaSession.release()
        storyPlayer?.stop(true)
        storyPlayer?.release()
        countDownTimer?.cancel()

        CoroutineScope(Dispatchers.IO).launch {
            delay(100)
            stopSelf()
        }
    }
}