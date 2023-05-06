package ir.kidzyland.story.util.downloader

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MIN
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import ir.kidzy.logger.Logger
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_RANGE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_download_Link
import ir.kidzyland.story.util.downloader.DownloadConstants.LINK_NOT_FOUND
import ir.kidzyland.story.util.downloader.DownloadConstants.NOTHING_FETCH_DATA_ERROR_CODE
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class DownloadForegroundService : Service(), DownloadListener {


    var offset = 0
    var range = DOWNLOAD_RANGE
    var resultArrays: ByteArray = byteArrayOf()

    //    var storySize: Long = 0
    var downloadingStory: SingleStory? = null

    lateinit var downloadListener: DownloadListener
    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification

    var downloadJob: Disposable? = null

    @Inject
    lateinit var storyRepositoryUseCase: StoryRepositoryUseCase

    private var downloadRetryCounter = 0

    override fun onCreate() {
        super.onCreate()
        Logger.d("OFFLINE", "onCreate is called ")

        downloadListener = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d("OFFLINE", "onStartCommand is called ")

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)
            val tempStoryModel = it.getParcelableExtra(DOWNLOAD_STORY_MODEL_KEY) as StoryModel?
            val size = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOAD_SIZE, 0)
            val link = it.getStringExtra(DOWNLOAD_STORY_MODEL_download_Link)
            val bytes = it.getLongExtra(DOWNLOAD_STORY_MODEL_DOWNLOADED_BYTES, 0)
            val state = DownloadState.IS_DOWNLOADING

            var tempSingleStory: SingleStory? = null

            tempStoryModel?.apply {
                tempSingleStory = SingleStory(
                    id,
                    entityId,
                    postId,
                    imagesGallery,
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
                    episode
                )
            }

            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                if (downloadingStory != null) {
                    updateAsIsDownloadingStory(tempSingleStory!!)

                } else {
                    downloadingStory = tempSingleStory

                    notificationBuilder =
                        ir.kidzyland.story.notification.NotificationManager.getDownloadNotification(
                            applicationContext, NotificationModel(
                                NotificationType.ALERT,
                                12,
                                1,
                                "",
                                "",
                                null,
                                null,
                                123
                            )
                        )

                    notificationBuilder.setOnlyAlertOnce(true)

                    downloadNotification = notificationBuilder.setOngoing(true)
                        .setSmallIcon(R.drawable.ic_parande_square)
                        .setContentTitle("در حال دانلود ...")
                        .setPriority(PRIORITY_MIN)
                        .setCategory(Notification.CATEGORY_SERVICE)
                        .build()

                    startForeground(1, downloadNotification)
                    downloadStoryFile(applicationContext, downloadingStory!!)
                }
            } else {

//                val story = it.getSerializableExtra(DOWNLOAD_STORY_MODEL_KEY) as SingleStory
                if (downloadingStory != null && tempSingleStory?.entityId == downloadingStory!!.entityId)
                    saveFile(applicationContext, DownloadState.IS_PAUSED)
                else
                    updateAsPausedStory(tempSingleStory!!)
            }
        }

        return START_NOT_STICKY
    }


    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("onBind is called ")
        return null
    }

    override fun onError(errorCode: Int, errorMessage: String) {
        Logger.d("OFFLINE", "onError ,  errorCode is  :  $errorCode")
        Logger.d("OFFLINE", "onError ,  errorMessage is  :  $errorMessage")

        if (errorCode == LINK_NOT_FOUND || errorCode == NOTHING_FETCH_DATA_ERROR_CODE) {
            Toaster.message(applicationContext, errorMessage, Toast.LENGTH_LONG)
        }

        CoroutineScope(Dispatchers.IO).launch {
            delay(100)
            stopSelf()
        }
    }

    override fun onDownloadCompleted(story: SingleStory) {
        Logger.d("OFFLINE", "onDownloadCompleted , story model is :   ${story.persianName}")
    }

    override fun onProgress(story: SingleStory, downloadedPercent: Int) {
        Logger.d(
            "OFFLINE",
            "onProgress , story model is :   ${story.persianName} and downloadPercent is :   $downloadedPercent"
        )

        ir.kidzyland.story.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            story.size!!,
            downloadedPercent * story.size!! / 100,
            story.persianName!!
        )

//        EventBus.getDefault()
//            .post(story.persianName?.let { EventBusModel(it, downloadedPercent, story.entityId) })
    }

    override fun onDestroy() {
        downloadingStory?.let {
            updateAsPausedStory(it)
        }
        super.onDestroy()
        Logger.d("OFFLINE", "onDestroy is called ")
    }

    private fun downloadStoryFile(
        context: Context,
        story: SingleStory
    ) {
        CoroutineScope(Dispatchers.IO).launch {

            val preferences = StoryPreferences(
                context.getSharedPreferences(
                    "parentPreferences",
                    MODE_PRIVATE
                )
            )
            Logger.d("OFFLINE", "token is : ${preferences.userToken}")
            Logger.d("OFFLINE", "link is :   ${story.downloadLink}")


            val api = AppFactory.getApi("http://sandbox-offline-stream.pod.ir:80/")


            resultArrays = getDownloadedBytes(story.audioFile!!)!!
            if (story.size!!.minus(resultArrays.size) > DOWNLOAD_RANGE) {
                offset = resultArrays.size
                range = DOWNLOAD_RANGE
            } else {
                offset = resultArrays.size
                range = story.size!!.minus(resultArrays.size).toInt()
            }

            storyRepositoryUseCase.updateAsIsDownloadingStory(downloadingStory!!)
            getNewChunk(context, api, preferences, story.downloadLink!!, story.size!!.toLong())
        }
    }

    private fun getNewChunk(
        context: Context,
        api: AppApi,
        preferences: StoryPreferences,
        downloadLink: String,
        storySize: Long
    ) {

        Logger.d("OFFLINE", "get file from $offset with range $range ")

        downloadJob = api.progressive(
            downloadLink,
            "$offset-$range",
            preferences.userToken
        )
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.io())
            .subscribe(
                { response: ResponseBody ->

                    downloadRetryCounter = 0
                    resultArrays = resultArrays.plus(response.bytes())

                    Logger.d("OFFLINE", "resultArrays size  is : ${resultArrays.size}")

                    offset += range

                    downloadListener.onProgress(
                        downloadingStory!!,
                        (resultArrays.size.toFloat().div(storySize) * 100).toInt()
                    )

                    downloadingStory!!.downloadedBytes = resultArrays.size.toLong()


                    if (offset >= storySize) {
                        Logger.d(
                            "OFFLINE",
                            "offset is bigger than downloadStorySize and download is finished !"
                        )
                        saveFile(context, DownloadState.DOWNLOAD_COMPLETED)
                    } else if (offset + range >= storySize) {
                        range = storySize.toInt() - offset
                        Logger.d("OFFLINE", "new range is : $range")
                        getNewChunk(context, api, preferences, downloadLink, storySize)
                    } else {
                        getNewChunk(context, api, preferences, downloadLink, storySize)
                    }
                }
            ) { throwable: Throwable ->
                if (throwable is HttpException) {
                    val exception = throwable as HttpException
                    Logger.d("OFFLINE", "exception message is : ${exception.message()}")
                    Logger.d("OFFLINE", "exception code is : ${exception.code()}")
                    when (val code = throwable.code()) {
                        NOTHING_FETCH_DATA_ERROR_CODE -> {
                            if (downloadRetryCounter <= DownloadConstants.DOWNLOAD_TRY_AGAIN_MAX_COUNTER)
                                getNewChunk(context, api, preferences, downloadLink, storySize)
                            else
                                saveFile(context, DownloadState.HAS_ERROR)
                            downloadListener.onError(
                                NOTHING_FETCH_DATA_ERROR_CODE,
                                "دریافت ویدیو با مشکل مواجه شده است "
                            )
                        }
                        DownloadConstants.TOKEN_EXPIRED -> {
                            CoroutineScope(Dispatchers.IO).launch {
                                when (val result = storyRepositoryUseCase.refreshToken()) {
                                    is Result.Success -> {
                                        Logger.d(
                                            "OFFLINE",
                                            "refreshTokenAndContinueDownloading Success , token is :  ${result.data}"
                                        )
                                        getNewChunk(
                                            context,
                                            api,
                                            preferences,
                                            downloadLink,
                                            storySize
                                        )
                                    }
                                    is Result.Error -> {
                                        Logger.d(
                                            "OFFLINE",
                                            "refreshTokenAndContinueDownloading failed , message is :  ${result.error}"
                                        )
                                        downloadListener.onError(
                                            DownloadConstants.TOKEN_EXPIRED,
                                            "token expired !! "
                                        )
                                    }
                                    else -> {

                                    }
                                }
                            }
                        }
//                        LINK_NOT_FOUND -> {
//                            CoroutineScope(Dispatchers.IO).launch {
//                                when (val result = storyRepositoryUseCase.downloadRequest(
//                                    downloadingStory!!.entityId,
//                                    240
//                                )) {
//                                    is Result.Success -> {
//                                        getNewChunk(
//                                            context,
//                                            api,
//                                            preferences,
//                                            result.data.progressiveLink,
//                                            result.data.size.toLong()
//                                        )
//                                    }
//                                    is Result.Error -> {
//                                        Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
//                                        downloadListener.onError(
//                                            LINK_NOT_FOUND,
//                                            "لینک دانلود مورد نظر یافت نشد ! "
//                                        )
//                                    }
//                                }
//                            }
//                        }
                        else -> {
                            saveFile(context, DownloadState.HAS_ERROR)
                        }
                    }
                } else {
                    Logger.d(
                        "OFFLINE",
                        "exception is  not HttpException , message is : ${throwable.message}"
                    )
                    saveFile(context, DownloadState.HAS_ERROR)
                }
            }
    }

    private fun saveFile(context: Context, downloadState: DownloadState) {
        val file = File("${context.filesDir.path}/${downloadingStory!!.audioFile}")
        Logger.d("OFFLINE", "file write pass is :   ${context.filesDir.path} ")

        try {
            if (!file.exists()) {
                file.createNewFile()
                Logger.d("OFFLINE", "file write is created ! ")
            }
            val fos = FileOutputStream(file)
            fos.write(resultArrays)
            Logger.d("OFFLINE", "file write is written  ! ")
            fos.close()
            CoroutineScope(Dispatchers.IO).launch {

                val resul = when (downloadState) {
                    DownloadState.DOWNLOAD_COMPLETED -> {
                        downloadingStory!!.downloadState = DownloadState.DOWNLOAD_COMPLETED
                        storyRepositoryUseCase.updateDownloadStoryAsDownloaded(
                            downloadingStory!!
                        )
                    }
                    DownloadState.IS_PAUSED -> {
                        storyRepositoryUseCase.updateAsPausedStory(downloadingStory!!)
                    }
                    DownloadState.HAS_ERROR -> {
                        storyRepositoryUseCase.updateAsErrorStory(downloadingStory!!)
                    }
                    else -> {
                        true
                    }
                }

                if (resul) {
                    storyRepositoryUseCase.getNextDownloadingStory()?.let {

                        resetDownloadValues()

                        val command = if (it.downloadedBytes!!.equals(0)) {
                            DOWNLOAD_COMMAND_START
                        } else DOWNLOAD_COMMAND_RESUME

                        Logger.d(
                            "OFFLINE",
                            "Next Video command is :   $command and its name is :   ${it.persianName}"
                        )

                        val downloadIntent =
                            Intent(applicationContext, DownloadForegroundService::class.java)
                        downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)

//                        downloadIntent.putExtra(DOWNLOAD_STORY_MODEL_KEY, it)

                        ContextCompat.startForegroundService(
                            this@DownloadForegroundService,
                            downloadIntent
                        )

                    } ?: kotlin.run {
                        Logger.d("OFFLINE", "There is no next video !")
                        downloadingStory = null
                        downloadJob?.dispose()
                        Logger.d(
                            "OFFLINE",
                            "downloadJob is cancelled ?  , : ${downloadJob?.isDisposed}"
                        )
                        delay(100)
                        stopSelf()
                    }

                } else
                    downloadListener.onError(22, "Could not update model as downloaded !")
            }
        } catch (e: Exception) {
            Logger.d("OFFLINE", "file write Exception is :  ${e.message}")
        }
    }

    private fun resetDownloadValues() {
        offset = 0
        range = DOWNLOAD_RANGE
        resultArrays = byteArrayOf()
        downloadingStory = null
    }

    private fun getDownloadedBytes(audioFile: String): ByteArray? {
        return try {
            val file = File("${applicationContext.filesDir.path}/$audioFile")
            file.readBytes()
        } catch (e: java.lang.Exception) {
            byteArrayOf()
        }

    }

    private fun updateAsPausedStory(story: SingleStory) {
        CoroutineScope(Dispatchers.IO).launch {
            storyRepositoryUseCase.updateAsPausedStory(story)
        }
    }

    private fun updateAsIsDownloadingStory(singleStory: SingleStory) {
        CoroutineScope(Dispatchers.IO).launch {
            storyRepositoryUseCase.updateAsIsDownloadingStory(singleStory)
        }
    }
}