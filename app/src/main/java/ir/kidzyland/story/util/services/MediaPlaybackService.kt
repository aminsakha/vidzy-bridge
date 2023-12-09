package ir.kidzyland.story.util.services

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.os.ResultReceiver
import android.support.v4.media.MediaBrowserCompat
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.media.MediaBrowserServiceCompat
import com.fanap.android.offlinestream.data.model.ErrorOutPut
import com.fanap.android.offlinestream.data.model.FileSetup
import com.fanap.android.offlinestream.progressivedatasource.EventListenerImp
import com.fanap.android.offlinestream.progressivedatasource.ProgressiveSourceHelper
import com.fanap.android.offlinestream.util.Constants
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.ExoPlayer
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
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_download_Link
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@AndroidEntryPoint
class MediaPlaybackService : MediaBrowserServiceCompat(), EventListenerImp {

//    @Inject
//    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    private var dataSourceManager: ProgressiveSourceHelper? = null
    private var storyPlayer: ExoPlayer? = null


    private lateinit var notificationManager: UampNotificationManager
//    private lateinit var mediaSource: MusicSource
//    private lateinit var packageValidator: PackageValidator

    private lateinit var mediaSession: MediaSessionCompat
    private var mediaSessionConnector: MediaSessionConnector? = null
    private var currentPlaylistItems: List<MediaMetadataCompat> = emptyList()
    private var currentMediaItemIndex: Int = 0

    private var isForegroundService = false


    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)


    companion object {
        private const val SERVER_ADDRESS_PRODUCTION = "http://offline-stream.pod.ir:80/"
        private const val SERVER_ADDRESS_SANDBOX = "http://sandbox-offline-stream.pod.ir"
        private const val REFRESH_TOKEN_MAX_COUNTER = 3
    }


    override fun onCreate() {
        super.onCreate()
        Logger.d("BACK_PLAY", "onCreate is called ")

        // Initialize your ExoPlayer and other components here
        initialPlayer(applicationContext)

        // Create a MediaSessionCompat
        mediaSession = MediaSessionCompat(this, "YourMediaSessionTag")

        // Set the callback for media session actions
        mediaSession.setCallback(MediaSessionCallback())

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


        notificationManager.showNotificationForPlayer(storyPlayer!!)

        mediaSessionConnector?.setPlaybackPreparer( object : MediaSessionConnector.PlaybackPreparer {
            override fun onCommand(
                player: Player,
                command: String,
                extras: Bundle?,
                cb: ResultReceiver?
            ): Boolean {
                TODO("Not yet implemented")
            }

            override fun getSupportedPrepareActions(): Long {
                return PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID or
                        PlaybackStateCompat.ACTION_PREPARE_FROM_MEDIA_ID
            }

            override fun onPrepare(playWhenReady: Boolean) {
                // Implement the logic to prepare the player

                storyPlayer?.prepare()
            }

            override fun onPrepareFromMediaId(mediaId: String, playWhenReady: Boolean, extras: Bundle?) {
                // Implement the logic to prepare the player from a media ID
            }

            override fun onPrepareFromSearch(query: String, playWhenReady: Boolean, extras: Bundle?) {
                // This method is not used in this example
            }

            override fun onPrepareFromUri(uri: Uri, playWhenReady: Boolean, extras: Bundle?) {
                // This method is not used in this example
            }
        })
    }

    // Other methods for ExoPlayer setup, playback control, etc.

    // Inner class for handling media session actions
    private inner class MediaSessionCallback : MediaSessionCompat.Callback() {
        // Override methods to handle play, pause, stop, skip, etc.

        override fun onPlay() {
            // Handle play action here
            storyPlayer?.playWhenReady = true
        }

        override fun onPause() {
            // Handle pause action here
            storyPlayer?.playWhenReady = false
        }
    }

    override fun onGetRoot(
        clientPackageName: String,
        clientUid: Int,
        rootHints: Bundle?
    ): BrowserRoot? {
        Logger.d("BACK_PLAY", "onGetRoot is called ")

        return BrowserRoot(getString(R.string.app_name), null)
    }

    override fun onLoadChildren(
        parentId: String,
        result: Result<MutableList<MediaBrowserCompat.MediaItem>>
    ) {
        Logger.d("BACK_PLAY", "onLoadChildren is called ")

//        val mediaItems = mutableListOf<MediaBrowserCompat.MediaItem>(
//            MediaBrowserCompat.MediaItem(
//                MediaDescriptionCompat.Builder()
//                    .setMediaId("your_media_id")
//                    .setTitle("Your Media Title")
//                    .setSubtitle("Your Media Subtitle")
//                    .build(),
//                MediaBrowserCompat.MediaItem.FLAG_PLAYABLE
//            )
//        )
//        result.sendResult(mediaItems)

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
            stopSelf()
        }
    }


    private inner class PlayerEventListener : Player.Listener {

        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING,
                Player.STATE_READY -> {
                    notificationManager.showNotificationForPlayer(storyPlayer!!)
                    if (playbackState == Player.STATE_READY) {

                        // When playing/paused save the current media item in persistent
                        // storage so that playback can be resumed between device reboots.
                        // Search for "media resumption" for more information.
//                        saveRecentSongToStorage()

                        if (!playWhenReady) {
                            // If playback is paused we remove the foreground state which allows the
                            // notification to be dismissed. An alternative would be to provide a
                            // "close" button in the notification which stops playback and clears
                            // the notification.
                            stopForeground(false)
                            isForegroundService = false
                        }
                    }
                }
                else -> {
                    notificationManager.hideNotification()
                }
            }
        }

        override fun onEvents(player: Player, events: Player.Events) {
            if (events.contains(Player.EVENT_POSITION_DISCONTINUITY)
                || events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
                || events.contains(Player.EVENT_PLAY_WHEN_READY_CHANGED)) {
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
            Log.e("TAG", "Player error: " + error.errorCodeName + " (" + error.errorCode + ")");
            if (error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS
                || error.errorCode == PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND) {
                message = "story not found"
            }
            Toast.makeText(
                applicationContext,
                message,
                Toast.LENGTH_LONG
            ).show()
        }
    }
    override fun onError(error: ErrorOutPut?) {
        super.onError(error)
        when (error?.errorCode?.toInt()) {
            Constants.ERROR_CODE_UNAUTHORIZED -> {
                Logger.d("BACK_PLAY", "onError SDK : refreshTokenAndSetMediaSource()")
//                refreshTokenAndSetMediaSource()
            }

            Constants.ERROR_CODE_NOT_FOUND -> {
                Logger.d("BACK_PLAY", "onError SDK : updateProgressiveLinkAndResume()")
//                resetPlayer = false
//                registerStory(storyModel.entityId, resetPlayer)
            }

            Constants.ERROR_CODE_TIMEOUT -> {
                dataSourceManager?.cancelTimeOutAndContinue()
                Logger.d("SingleStoryViewModel", "get timeout")
                if (CheckConnectivityModule.checkHasConnectionAndInternet() != CheckConnectivityModule.ConnectivityState.HASINTERNET) {
                    Logger.d("SingleStoryViewModel", "no internet")
//                    errorEvent.postValue(ErrorEvent(textRes = R.string.error_no_network_try_again))
                }
            }

            else -> {
//                sendPlayStoryErrorEvent()
//                errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
            }
        }
    }

    override fun onMediaSourcePrepared(mediaSource: MediaSource?) {
        super.onMediaSourcePrepared(mediaSource)
        if (startPlayingTime == 0L) startPlaying()

        GlobalScope.launch {
            withContext(Dispatchers.Main) {
                storyPlayer?.let {
                    mediaSource?.let { it1 ->
                        it.addMediaSource(it1)
                    }

                    mediaSessionConnector?.setPlayer(storyPlayer)
                    it.prepare()
                    it.playWhenReady = true
                }
            }
        }
    }

    var timeStart = 0L
    private var startPlayingTime: Long = 0


    private fun startPlaying() {
        timeStart = System.currentTimeMillis()
        startPlayingTime = System.currentTimeMillis() / 1000
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d("BACK_PLAY", "onStartCommand is called ")

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)
            val size = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE, 0)
            val link = it.getStringExtra(DOWNLOAD_STORY_MODEL_download_Link)

            addStoryToPlayer(link,size)

//            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {
//
//                val notificationModel = NotificationModel(
//                    NotificationType.DOWNLOAD,
//                    DOWNLOAD_NOTIFICATION_ID.toLong(),
//                    1,
////                    getString(R.string.story_is_downloading),
//                    "پخش در پس زمینه",
//                    "",
//                    null,
//                    null,
//                    123
//                )
//
//                val notification = notificationManager.buildNotification(notificationModel)
//                startForeground(DOWNLOAD_NOTIFICATION_ID, notification)
//
//            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("BACK_PLAY", "onBind is called ")
        return null
    }

    private fun addStoryToPlayer( link: String?, size: Long) {
        storyPlayer?.apply {
//            stop()
//            storyIsLoading.value = true
            dataSourceManager?.let {
                it.prepareStreaming(
                    FileSetup.Builder().setProgressiveLink(link).setSize(size).build()
                )
            }
        }
    }

    fun initialPlayer(activity: Context) {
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
            storyPlayer = ExoPlayer.Builder(activity).setLoadControl(builder.build()).build()
            storyPlayer?.addListener(PlayerEventListener())
        }
    }


//    private fun handleError() {
//        Logger.d("DOWNLOAD", "onError ,  دانلود قصه با خطا مواجه شد ")
//        downloadingStory?.let {
//            sendDownloadStoryErrorEvent(it)
//        }
//
//        CoroutineScope(Dispatchers.IO).launch {
//            delay(100)
//            stopSelf()
//        }
//    }

//    private fun onDownloadCompleted(story: SingleStory) {
//        Logger.d("DOWNLOAD", "onDownloadCompleted , story model is :   ${story.persianName}")
//        sendDownloadStoryDoneEvent(story)
//
//        CoroutineScope(Dispatchers.IO).launch {
//            delay(100)
//            stopSelf()
//        }
//    }


//    private fun showProgress(story: SingleStory, downloadedPercent: Int) {
//        Logger.d(
//            "DOWNLOAD",
//            "onProgress , story model is :   ${story.persianName} and downloadPercent is :   $downloadedPercent"
//        )
//
//        notificationManager.updateDownloadNotificationProgressBar(
//            downloadedPercent,
//            story.size!!,
//            downloadedPercent * story.size!! / 100,
//            story.persianName!!
//        )
//    }

    override fun onDestroy() {
        mediaSession?.release()
        storyPlayer?.stop()
        storyPlayer?.release()

        CoroutineScope(Dispatchers.IO).launch {
            delay(100)
            stopSelf()

        }.also {
//            MainViewModel.isDownloadTableChanged = true
//            super.onDestroy()
//            Logger.d("DOWNLOAD", "onDestroy is called ")
        }
    }

}