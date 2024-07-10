package ir.kidzyland.story.util.downloader

import android.app.Service
import android.content.Intent
import android.os.IBinder
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.ImageGalleryModel
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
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
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_download_Link
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER
import ir.kidzyland.story.view.utils.extension.saveFile
import ir.kidzyland.story.viewmodel.SingleStoryViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class DownloadForegroundService() : Service(),
    CoroutineScope {

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    private var downloadingStory: SingleStory? = null

    private val downloadJob = Job()
    override val coroutineContext = Dispatchers.IO + downloadJob

    private var command = DOWNLOAD_COMMAND_START

    override fun onCreate() {
        super.onCreate()
        Logger.d("DOWNLOAD", "onCreate is called ")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d("DOWNLOAD", "onStartCommand is called ")

            intent?.let {

                command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)?: DOWNLOAD_COMMAND_START
                val tempStoryModel = it.getParcelableExtra(DOWNLOAD_STORY_MODEL_KEY) as StoryModel?
                val size = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE, 0)
                val link = it.getStringExtra(DOWNLOAD_STORY_MODEL_download_Link)
                val bytes = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES, 0L)
                val state = DownloadState.IS_DOWNLOADING

                var tempSingleStory: SingleStory? = null

                tempStoryModel?.apply {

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


                if (command == DOWNLOAD_COMMAND_PAUSE) {
                    onDownloadPaused(tempSingleStory!!)

                } else if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                    if (downloadingStory != null) {
                        updateAsIsDownloadingStory(tempSingleStory!!)

                    } else {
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

                        launch {

                            Logger.d("DOWNLOAD", "downloadJob initialized $downloadJob")

                            storyRepositoryUseCase.downloadStoryFile(
                                downloadingStory!!,
                                DOWNLOAD_RANGE,
                                DOWNLOAD_TRY_AGAIN_MAX_COUNTER
                            ).onStart {
                                Logger.d("DOWNLOAD", "DownloadFlowStarted")
                            }.onEach { result ->
                                when (result) {
                                    is Result.Success -> {

                                        Logger.d(
                                            "DOWNLOAD",
                                            "byte array size is : ${result.data.resultArray.size}"
                                        )

                                        val file =
                                            File("${applicationContext.filesDir.path}/${downloadingStory!!.audioFile}")
                                        val allByteArrays = try {
                                            file.readBytes()
                                        } catch (e: java.lang.Exception) {
                                            byteArrayOf()
                                        }

                                        val lastResultArrays =
                                            allByteArrays.plus(result.data.resultArray)
                                        Logger.d(
                                            "DOWNLOAD",
                                            "All Byte Array Size is: ${lastResultArrays.size}"
                                        )

                                        Logger.d(
                                            "DOWNLOAD",
                                            "Downloaded Byte Array Size is:  ${result.data.resultArray.size}"
                                        )


                                        if (applicationContext.saveFile(lastResultArrays, file)) {

                                            if (result.data.downloadingStory.downloadState == DownloadState.DOWNLOAD_COMPLETED) {
                                                onDownloadCompleted(result.data.downloadingStory)

                                            } else {
                                                showProgress(
                                                    result.data.downloadingStory,
                                                    (lastResultArrays.size.toFloat()
                                                        .div(size.toFloat()) * 100).toInt()
                                                )
                                            }

                                            Logger.d(
                                                "DOWNLOAD",
                                                "Downloaded Percent is:  ${
                                                    (lastResultArrays.size.toFloat()
                                                        .div(size.toFloat()) * 100).toInt()
                                                }"
                                            )

                                            Logger.d(
                                                "DOWNLOAD",
                                                "Downloaded State is:  ${result.data.downloadingStory.downloadState}"
                                            )
                                        } else {
                                            handleError()
                                        }
                                    }

                                    else -> {
                                        Logger.d("DOWNLOAD", "UnSuccess result")
                                        handleError()
                                    }
                                }
                            }.onCompletion {
                            }.launchIn(CoroutineScope(Dispatchers.IO))
                        }
                    }
                }
            }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("onBind is called ")
        return null
    }

    private fun handleError() {
        Logger.d("DOWNLOAD", "onError ,  دانلود قصه با خطا مواجه شد ")
        downloadingStory?.let {
            sendDownloadStoryErrorEvent(it)
        }

        launch {
//            storyRepositoryUseCase.cleanDownloadData()

            delay(100)
            stopSelf()
        }
    }

    private fun onDownloadCompleted(story: SingleStory) {
        Logger.d("DOWNLOAD", "onDownloadCompleted , story model is :   ${story.persianName}")
        sendDownloadStoryDoneEvent(story)
        sendStoryDownloadDurationEvent()

        launch {
            delay(100)
            stopSelf()
        }
    }

    private fun onDownloadPaused(story: SingleStory) {
        Logger.d("DOWNLOAD", "onDownloadCompleted , story model is :   ${story.persianName}")


        // Cancel the notification here
        notificationManager.cancelNotification(DOWNLOAD_NOTIFICATION_ID)
        updateAsPausedStory(story)


        CoroutineScope(Dispatchers.IO).launch {
            Logger.d("DOWNLOAD", "downloadJob?.cancel() is called by   ${downloadJob.toString()}")

            delay(100)
            stopSelf()
        }
    }


    private fun showProgress(story: SingleStory, downloadedPercent: Int) {
        Logger.d(
            "DOWNLOAD",
            "onProgress , story model is :   ${story.persianName} and downloadPercent is :   $downloadedPercent"
        )

        notificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            story.size!!,
            downloadedPercent * story.size!! / 100,
            story.persianName!!
        )
    }

//    override fun onDestroy() {
//        downloadJob.cancel()
//        super.onDestroy()
//        launch {
//            storyRepositoryUseCase.cleanDownloadData()
//        }.also {
////            MainViewModel.isDownloadTableChanged = true
//            super.onDestroy()
//            Logger.d("DOWNLOAD", "onDestroy is called ")
//        }
//    }

    private fun updateAsIsDownloadingStory(singleStory: SingleStory) {
       launch {
            storyRepositoryUseCase.updateAsIsDownloadingStory(singleStory)
        }
    }

    private fun updateAsPausedStory(singleStory: SingleStory) {
        Logger.d("DOWNLOAD", "updateAsPausedStory is called ")

        launch {
            storyRepositoryUseCase.updateAsPausedStory(singleStory)
        }
    }

    private fun sendDownloadStoryErrorEvent(story: SingleStory) {
        story.persianName?.let {
            eventManager.downloadStoryErrorEvent(story.entityId, it)
        }
    }

    private fun sendStoryDownloadDurationEvent() {
        eventManager.storyDownloadDurationEvent(
            calculateTimeDifference(
                SingleStoryViewModel.downloadStartTime,
                System.currentTimeMillis()
            )
        )
    }

    private fun sendDownloadStoryDoneEvent(story: SingleStory) {
        story.persianName?.let {
            eventManager.downloadStoryDoneEvent(story.entityId, it)
        }
    }
}