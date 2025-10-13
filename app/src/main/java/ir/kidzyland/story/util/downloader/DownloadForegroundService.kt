package ir.kidzyland.story.util.downloader

import android.app.Activity
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadedItem
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.notification.NotificationManager.Companion.DOWNLOAD_NOTIFICATION_ID
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_RANGE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER
import ir.kidzyland.story.view.utils.extension.getParcelableCompat
import ir.kidzyland.story.view.utils.extension.isMyServiceRunning
import ir.kidzyland.story.view.utils.extension.saveFile
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import toDomain
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class DownloadForegroundService : Service(),
    CoroutineScope {


    companion object {

        fun resumeDownloadingStory(activity: Activity, storyModel: StoryModel) {

            if (activity.isMyServiceRunning(DownloadForegroundService::class.java)) {
                Toaster.message(activity, messageRes = R.string.OTHER_STORY_IS_DOWNLOADING)

            } else {

                val downloadIntent =
                    Intent(
                        activity,
                        DownloadForegroundService::class.java
                    )

                downloadIntent.putExtra(
                    DOWNLOAD_COMMAND_KEY,
                    DOWNLOAD_COMMAND_RESUME
                )
                downloadIntent.putExtra(
                    DOWNLOAD_STORY_MODEL_KEY,
                    storyModel
                )

                // Specify the service type for android 14
                downloadIntent.putExtra("service_type", "generic");

                ContextCompat.startForegroundService(
                    activity,
                    downloadIntent
                )
            }
        }

        fun pauseStoryDownloading(activity: Activity, storyModel: StoryModel) {
            val downloadIntent =
                Intent(
                    activity,
                    DownloadForegroundService::class.java
                )

            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_PAUSE
            )
            downloadIntent.putExtra(
                DOWNLOAD_STORY_MODEL_KEY,
                storyModel
            )

            // Specify the service type for android 14
            downloadIntent.putExtra("service_type", "generic")

            ContextCompat.startForegroundService(
                activity,
                downloadIntent
            )
        }
    }

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var downloadRepositoryUseCase: DownloadRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    private var downloadingStory: StoryModel? = null

    private var downloadStartTime: Long? = null

    private val downloadJob = Job()
    override val coroutineContext = Dispatchers.IO + downloadJob

    private var command = DOWNLOAD_COMMAND_START

    private val TAG = "download_service"

    override fun onCreate() {
        super.onCreate()
        Logger.d(TAG, "onCreate is called ")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d(TAG, "onStartCommand is called ")

        if (intent == null) return START_NOT_STICKY

        command = intent.getStringExtra(DOWNLOAD_COMMAND_KEY) ?: DOWNLOAD_COMMAND_START

        val storyModel =
            intent.getParcelableCompat(DOWNLOAD_STORY_MODEL_KEY) as? StoryModel
                ?: return START_NOT_STICKY
        storyModel.downloadState = DownloadState.IS_DOWNLOADING

        when (command) {
            DOWNLOAD_COMMAND_PAUSE -> handlePauseCommand(storyModel)
            DOWNLOAD_COMMAND_START, DOWNLOAD_COMMAND_RESUME -> handleStartOrResumeCommand(
                storyModel,
                command
            )
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d(TAG, "onBind is called ")
        return null
    }

    override fun onDestroy() {
        Logger.d("DOWNLOAD", "onDestroy is called ")
        super.onDestroy()
    }

    private fun handlePauseCommand(story: StoryModel) {
        Logger.d(TAG, "handlePauseCommand , story model is :   ${story.persianName}")

        // Cancel the notification here
        notificationManager.cancelNotification(DOWNLOAD_NOTIFICATION_ID)
        updateAsPausedStory(story)
    }

    private fun handleStartOrResumeCommand(story: StoryModel, command: String) {

        if (downloadingStory != null && command != DOWNLOAD_COMMAND_RESUME) {
            updateAsIsDownloadingStory(story)
            return
        }

        showDownloadNotification()

        getDownloadDetail(story)
    }

    private fun getDownloadDetail(story: StoryModel) {
        launch {
            when (val result = downloadRepositoryUseCase.getDownloadDetail(story.entityId)) {
                is Result.Success -> {

                    val downloadLink = result.data.link
                    val storySize = result.data.size
                    if (downloadLink == null) {
                        handleError()
                        return@launch
                    }

                    story.apply {
                        this.downloadLink = downloadLink
                        this.size = storySize
                    }
                    startDownload(story)
                }

                is Result.Error -> handleError()
            }
        }

    }

    private fun showDownloadNotification() {
        val notificationModel = NotificationModel(
            type = NotificationType.DOWNLOAD,
            notificationId = DOWNLOAD_NOTIFICATION_ID.toLong(),
            1,
            title = getString(R.string.story_is_downloading),
            message = "",
            null,
            null,
            123
        )

        val notification = notificationManager.buildNotification(notificationModel)
        startForeground(DOWNLOAD_NOTIFICATION_ID, notification)
    }


    private fun handleError() {

        sendDownloadStoryErrorEvent()
        launch(Dispatchers.Main) {
            Toaster.message(
                this@DownloadForegroundService,
                message = getString(R.string.download_story_error)
            )
            delay(100)
            stopSelf()
        }

    }

    private fun startDownload(story: StoryModel) {
        downloadStartTime = System.currentTimeMillis()
        downloadingStory = story
        val totalSize = story.size ?: return
        story.downloadedBytes =
            getAllDownloadedBytes(getFile(downloadingStory?.audioFile)).size.toLong()

        launch {
            downloadRepositoryUseCase.downloadStoryProgressively(
                story.toDomain(),
                DOWNLOAD_RANGE,
                DOWNLOAD_TRY_AGAIN_MAX_COUNTER
            ).collect { result ->
                when (result) {
                    is Result.Success -> handleDownloadSuccess(result, totalSize)
                    else -> handleDownloadFailure()
                }
            }
        }
    }

    private fun handleDownloadSuccess(result: Result.Success<DownloadedItem>, totalSize: Long) {
        val file = getFile(downloadingStory!!.audioFile)
        val downloadedBytes = getAllDownloadedBytes(file) + result.data.downloadedByteArray

        if (!applicationContext.saveFile(downloadedBytes, file)) {
            handleError()
            return
        }

        val updatedStory = result.data.downloadingStory
        if (updatedStory.downloadState == DownloadState.DOWNLOAD_COMPLETED) {
            handleCompletedDownload(updatedStory)
        } else {
            showProgress(updatedStory, calculateProgress(downloadedBytes.size, totalSize))
        }

        logDownloadProgress(updatedStory)
    }

    private fun handleDownloadFailure() {
        Logger.d(TAG, "Unsuccessful result")
        handleError()
    }

    private fun calculateProgress(downloaded: Int, total: Long): Int {
        return ((downloaded.toFloat() / total.toFloat()) * 100).toInt()
    }

    private fun logDownloadProgress(story: SingleStory) {
        val percent = calculateProgress(story.downloadedBytes.toInt(), story.size ?: 0)
        Logger.d(TAG, "Downloaded Percent: $percent")
        Logger.d(TAG, "Downloaded State: ${story.downloadState}")
    }

    private fun getAllDownloadedBytes(file: File): ByteArray {
        return try {
            file.readBytes()
        } catch (e: java.lang.Exception) {
            byteArrayOf()
        }
    }

    private fun getFile(audioFile: String?): File {
        return File("${applicationContext.filesDir.path}/$audioFile")
    }

    private fun handleCompletedDownload(story: SingleStory) {
        Logger.d(TAG, "onDownloadCompleted , story model is :   ${story.persianName}")
        sendDownloadStoryDoneEvent()
        sendStoryDownloadDurationEvent()

        launch {
            delay(100)
            stopSelf()
        }
    }


    private fun showProgress(story: SingleStory, downloadedPercent: Int) {
        Logger.d(
            TAG,
            "onProgress , story model is :   ${story.persianName} and downloadPercent is :   $downloadedPercent"
        )

        notificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            story.size!!,
            downloadedPercent * story.size!! / 100,
            story.persianName!!
        )
    }

    private fun updateAsIsDownloadingStory(story: StoryModel) {
        resumeDownloadedStoryEvent(story)
        launch {
            downloadRepositoryUseCase.updateAsIsDownloadingStory(story.toDomain())
        }
    }

    private fun updateAsPausedStory(singleStory: StoryModel) {
        Logger.d(TAG, "updateAsPausedStory is called in DownloadForegroundService ")

        launch {
            pauseDownloadedStoryEvent(singleStory)
            downloadJob.cancel()
            val isPaused = downloadRepositoryUseCase.updateAsPausedStory(singleStory.toDomain())
            Logger.d(TAG, "updateAsPausedStory $isPaused ")
            stopSelf()
        }
    }

    /**
     * events
     */
    private fun sendDownloadStoryErrorEvent() {
        downloadingStory?.let {
            eventManager.downloadStoryErrorEvent(it.entityId, it.persianName ?: "")
        }
    }

    private fun pauseDownloadedStoryEvent(singleStory: StoryModel) {
        eventManager.pauseDownloadedStoryEvent(
            singleStory.entityId,
            singleStory.persianName ?: ""
        )
    }

    private fun sendStoryDownloadDurationEvent() {
        downloadStartTime?.let {
            eventManager.storyDownloadDurationEvent(
                calculateTimeDifference(
                    it,
                    System.currentTimeMillis()
                )
            )

        }
    }

    private fun sendDownloadStoryDoneEvent() {
        downloadingStory?.let {
            eventManager.downloadStoryDoneEvent(it.entityId, it.persianName ?: "")
        }
    }

    private fun resumeDownloadedStoryEvent(singleStory: StoryModel) {
        eventManager.resumeDownloadedStoryEvent(singleStory.entityId, singleStory.persianName ?: "")
    }
}