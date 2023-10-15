package ir.kidzyland.story.util.downloader

import android.app.Activity
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.text.TextUtils
import androidx.lifecycle.viewModelScope
import com.fanap.android.offlinestream.data.model.ErrorOutPut
import com.fanap.android.offlinestream.data.model.FileSetup
import com.fanap.android.offlinestream.progressivedatasource.EventListenerImp
import com.fanap.android.offlinestream.progressivedatasource.ProgressiveSourceHelper
import com.fanap.android.offlinestream.util.Constants
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.upstream.HttpDataSource
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.connectivitymanager.CheckConnectivityModule
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.ImageGalleryModel
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.notification.NotificationManager.Companion.DOWNLOAD_NOTIFICATION_ID
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_RANGE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_download_Link
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.view.activity.SingleStoryActivity
import ir.kidzyland.story.view.utils.extension.saveFile
import ir.kidzyland.story.viewmodel.MainViewModel
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import toDomain
import java.io.File
import java.net.HttpURLConnection
import javax.inject.Inject

@AndroidEntryPoint
class PlayForegroundService : Service() , EventListenerImp {

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    private var downloadingStory: SingleStory? = null

    private var dataSourceManager: ProgressiveSourceHelper? = null
    private var storyPlayer: ExoPlayer? = null

    companion object {
        private const val SERVER_ADDRESS_PRODUCTION = "http://offline-stream.pod.ir:80/"
        private const val SERVER_ADDRESS_SANDBOX = "http://sandbox-offline-stream.pod.ir"
        private const val REFRESH_TOKEN_MAX_COUNTER = 3
    }



    override fun onCreate() {
        super.onCreate()
        Logger.d("BACK_PLAY", "onCreate is called ")
    }

    override fun onError(error: ErrorOutPut?) {
        super.onError(error)
        when (error?.errorCode?.toInt()) {
            Constants.ERROR_CODE_UNAUTHORIZED -> {
                Logger.d("Mehdi", "onError SDK : refreshTokenAndSetMediaSource()")
//                refreshTokenAndSetMediaSource()
            }

            Constants.ERROR_CODE_NOT_FOUND -> {
                Logger.d("Mehdi", "onError SDK : updateProgressiveLinkAndResume()")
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
            withContext(Dispatchers.Main){
                storyPlayer?.let {
                    mediaSource?.let { it1 ->
                        it.addMediaSource(it1)
                    }
                    it.playWhenReady = true
                    it.prepare()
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


        GlobalScope.launch {
            withContext(Dispatchers.Main){
                initialPlayer(applicationContext)
            }
        }

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)
            val tempStoryModel = it.getParcelableExtra(DOWNLOAD_STORY_MODEL_KEY) as StoryModel?
            val size = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE, 0)
            val link = it.getStringExtra(DOWNLOAD_STORY_MODEL_download_Link)
            val bytes = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES, 0L)
            val state = DownloadState.IS_DOWNLOADING

            var tempSingleStory: SingleStory? = null

            tempStoryModel?.apply {

                registerStory(entityId,true)

                var imagesGalleryModels: List<ImageGalleryModel>? = null
                imagesGalleryTimes?.let {
                    imagesGalleryModels = mutableListOf()
                    imagesGalleryTimes.forEachIndexed { index, time ->
                        (imagesGalleryModels as MutableList<ImageGalleryModel>).add(
                            ImageGalleryModel(imagesGallery!![index], imagesGalleryTimes[index])
                        )
                    }
                }

                tempSingleStory = SingleStory(
                    id,
                    entityId,
                    postId,
                    imagesGalleryModels = imagesGalleryModels,
                    storyCollectionId,
                    tags,
                    timelineId,
                    hasSubscription,
                    audioFile,
                    audioTitle,
                    persianName,
                    coverImage,
                    displayMode,
                    englishName,
                    narrators,
                    persianName,
                    coverImage,
                    price,
                    studio,
                    summaryFile,
                    text,
                    type,
                    isFaved,
                    durationTime,
                    size,
                    link,
                    bytes,
                    state,
                    category,
                    episode,
                    aboutStory,
                    author,
                    editor,
                    translator,
                    illustrator,
                    soundDesigner
                )
            }



            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                    downloadingStory = tempSingleStory

                    val notificationModel = NotificationModel(
                        NotificationType.DOWNLOAD,
                        DOWNLOAD_NOTIFICATION_ID.toLong(),
                        1,
                        getString(R.string.story_is_downloading),
                        "",
                        null,
                        null,
                        123
                    )

                    val notification = notificationManager.buildNotification(notificationModel)
                    startForeground(DOWNLOAD_NOTIFICATION_ID, notification)

                }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("BACK_PLAY","onBind is called ")
        return null
    }

    fun registerStory(entityId: Long, resetPlayer: Boolean) {
//        sendPlayStoryErrorEventsOnce = true
        CoroutineScope(Dispatchers.IO).launch {
//            storyIsLoading.value = true
//            registerError.value = false
            delay(2000)
            Logger.d("BACK_PLAY", "registerStory called ====>   entityId = $entityId")
            when (val result = storyRepositoryUseCase.registerStory(entityId)) {
                is Result.Success -> {
//                    getSuggestedStories()
                    Logger.d("BACK_PLAY", "Success = ${result.data.link}")

                    result.data.let { streamItem ->
                        if (TextUtils.isEmpty(streamItem.link)) {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                            return@launch
                        }
//                        downloadLinkLiveData.value = streamItem.link
//                        downloadSize = streamItem.size
                        if (resetPlayer) {

                            GlobalScope.launch {
                                withContext(Dispatchers.Main){
                                    addStoryToPlayer(
                                        streamItem.userToken, streamItem.link, streamItem.size
                                    )
                                }
                            }


                            Logger.d("BACK_PLAY", "addStoryToPlayer :userToken: ${streamItem.userToken},link:  ${streamItem.link},size:  $streamItem.size")

                        } else {
                            Logger.d("BACK_PLAY", "registerStory : updateProgressiveLinkAndResume()")
                            streamItem.link?.let { dataSourceManager?.updateProgressiveLinkAndContinue(it) }
                        }

//                        addOneToGuestPlayedStory()
                    }
                }

                is Result.Error -> {
                    Logger.d("BACK_PLAY", "Error = ${result.error}")

//                    storyIsLoading.value = false
//                    when (result.error) {
//                        Error.NotFound -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
//                        }
//
//                        Error.AccessDenied -> {
//                            pausePlayer()
//                        }
//
//                        Error.Internet -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
//                            registerError.value = true
//                        }
//
//                        else -> {
//                            registerStoryErrorEvent()
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
//                            registerError.value = true
//                        }
//                    }
                }
            }
        }
    }
    private fun addStoryToPlayer(userToken: String, link: String?, size: Long) {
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
            ).setListener(this@PlayForegroundService)
//                .setActivity(activity)
                .setToken(storyRepositoryUseCase.getToken()).createProgressiveDataSource()
        }
        dataSourceManager?.let {
            if (BuildConfig.DEBUG) it.activeLog()
        }

        if (storyPlayer == null) {
            val builder = DefaultLoadControl.Builder()
            builder.setBackBuffer(1000, true)
            storyPlayer = ExoPlayer.Builder(activity).setLoadControl(builder.build()).build()
            storyPlayer?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    super.onPlaybackStateChanged(state)
                    Logger.d("BACK_PLAY", "player state changed to : $state")
                    when (state) {
                        Player.STATE_READY -> {
//                            if (readyForFirstTime) {
//                                readyForFirstTime = false
//                                sendPlayStoryEvent()
//                                sendPlayStoryPerSSOIDEvent()
//                            }
//                            storyIsLoading.value = false
                        }

                        Player.STATE_BUFFERING -> {}
//                            storyIsLoading.value = true
                        Player.STATE_ENDED -> {
//                            sendStoryEndedEvent(
//                                storyModel.entityId, storyModel.persianName.toString()
//                            )
//                            storyIsPlaying.value = false
//                            showSuggested()
                        }
                    }
                }


                override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
                    super.onPlayerStateChanged(playWhenReady, playbackState)

                    if (playWhenReady) {
//                        storyDuration.value = storyPlayer!!.duration
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    super.onIsPlayingChanged(isPlaying)
//                    storyIsPlaying.value = isPlaying
                }

                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)
//                    storyIsLoading.value = false
                    error.cause?.let { it ->
                        if (it is HttpDataSource.InvalidResponseCodeException) {
                            when (it.responseCode) {
                                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                                    Logger.d(
                                        "Mehdi", "onPlayerError : refreshTokenAndSetMediaSource()"
                                    )
                                }

                                HttpURLConnection.HTTP_NOT_FOUND -> {
//                                    errorEvent.value =
//                                        ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                                }

                                HttpURLConnection.HTTP_FORBIDDEN -> {
//                                    errorEvent.value =
//                                        ErrorEvent(textRes = R.string.story_play_source_error_forbidden)
                                }

                                else -> {
//                                    errorEvent.value =
//                                        ErrorEvent(textRes = R.string.story_play_source_error)
                                    storyPlayer?.retry()
                                }
                            }
                        } else {
                            Logger.d("Mehdi", "onPlayerError : source Error")
                            storyPlayer?.retry()
                        }
                    } ?: kotlin.run {
//                        sendPlayStoryErrorEvent()
//                        errorEvent.value = ErrorEvent(textRes = R.string.story_play_unknown_error)
                    }
                }
            })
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
        CoroutineScope(Dispatchers.IO).launch {
//            storyRepositoryUseCase.cleanDownloadData()
        }.also {
//            MainViewModel.isDownloadTableChanged = true
//            super.onDestroy()
//            Logger.d("DOWNLOAD", "onDestroy is called ")
        }
    }

}