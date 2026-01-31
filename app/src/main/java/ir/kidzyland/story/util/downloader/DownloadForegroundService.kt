package ir.kidzyland.story.util.downloader


import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Error
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2.NetworkType
import com.tonyodev.fetch2.Priority
import com.tonyodev.fetch2.Request
import com.tonyodev.fetch2.Status
import com.tonyodev.fetch2core.DownloadBlock
import com.tonyodev.fetch2core.Extras
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.download.DownloadRepositoryUseCase
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationUiModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.kidzyland.story.util.downloader.DownloadConstants.DOWNLOAD_STORY_MODEL_KEY
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.story.view.utils.extension.getParcelableCompat
import ir.kidzyland.story.view.utils.extension.startDownloadService
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.random.Random


@AndroidEntryPoint
class DownloadForegroundService : Service(), FetchListener {

    companion object {
        const val STORY_HASH = "storyHash"
        const val ENTITY_ID = "entityId"
        const val THUMBNAIL = "thumbnail"
        const val DOWNLOAD_ID = "downloadId"


        fun pauseDownloadingStory(context: Context, storyModel: StoryUiModel) {
            sendCommand(context, DOWNLOAD_COMMAND_PAUSE, storyModel)
        }

        fun resumePausedStory(context: Context, storyModel: StoryUiModel) {
            sendCommand(context, DOWNLOAD_COMMAND_RESUME, storyModel)
        }

        fun startDownloadStory(context: Context, storyModel: StoryUiModel) {
            sendCommand(context, DOWNLOAD_COMMAND_START, storyModel)
        }

        private fun sendCommand(context: Context, command: String, storyModel: StoryUiModel) {
            val downloadIntent = Intent(context, DownloadForegroundService::class.java).apply {
                putExtra(DOWNLOAD_COMMAND_KEY, command)
                putExtra(DOWNLOAD_STORY_MODEL_KEY, storyModel)
            }
            context.startDownloadService(downloadIntent)
        }
    }

    var downloadingStory: StoryUiModel? = null

    private val FORBIDEN_CODE_PODSPACE = 403
    private var errorRetryCounter = 0
    private val MAX_ERROR_RETRY = 1

    private val DOWNLOAD_TAG = "download_tag"

    private val PROGRESS_NOTIFICATION_ID = 1


    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    @Inject
    lateinit var downloadRepositoryUseCase: DownloadRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    @Inject
    lateinit var notificationManager: NotificationManager

    @Inject
    lateinit var fetch: Fetch

    @Inject
    lateinit var getTokenUseCase: GetTokenUseCase

    override fun onCreate() {
        super.onCreate()
        AppLog.d("${DOWNLOAD_TAG} =>> onCreate called")

        fetch.addListener(this)

        notificationManager.createDownloadNotificationChannel()
        val notification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
                type = NotificationType.DOWNLOAD,
                Random.nextLong(),
                title = getString(R.string.foreground_is_downloading),
                message = getString(R.string.foreground_is_downloading), null, null
            ), ongoing = true
        )

        startForeground(PROGRESS_NOTIFICATION_ID, notification)

    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AppLog.d(
            "${DOWNLOAD_TAG} =>> onStartCommand is called  , command is :  ${
                intent?.getStringExtra(
                    DOWNLOAD_COMMAND_KEY
                )
            }"
        )

        handleServiceOnStartCommand(intent)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        AppLog.d("${DOWNLOAD_TAG} =>> onBind is called ")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        AppLog.d("${DOWNLOAD_TAG} =>> onDestroy is called ")
        handleOnDestroyService()
    }

    private fun handleOnDestroyService() {
        fetch.pauseAll()
        serviceScope.cancel()
    }

    private fun handleServiceOnStartCommand(intent: Intent?) {
        if (intent == null) return

        val command = intent.getStringExtra(DOWNLOAD_COMMAND_KEY) ?: return

        when (command) {
            DOWNLOAD_COMMAND_START, DOWNLOAD_COMMAND_RESUME -> handleStartOrResumeCommand(intent)
            DOWNLOAD_COMMAND_PAUSE -> handlePauseCommand(intent)
        }
    }

    private fun handleStartOrResumeCommand(intent: Intent) {

        val story: StoryUiModel =
            intent.getParcelableCompat<StoryUiModel>(DOWNLOAD_STORY_MODEL_KEY) ?: return

        val request = buildDownloadRequest(story)

        //check is there another downloading story or not , if exist pause this request
        checkActiveDownloadIds { downloadIds ->
            fetch.enqueue(request, {
                AppLog.d("${DOWNLOAD_TAG} =>> Request enqueued: ${request.id}")
            }) { error ->
                AppLog.d("${DOWNLOAD_TAG} =>> Error: ${error.throwable?.message}")
                stopDownloadService(withError = true)
            }

            if (downloadIds.isEmpty()) {
                downloadingStory = story
                executeDownloadRequest(hasError = false, request.id)
            }
        }
    }

    private fun handlePauseCommand(intent: Intent) {
        val story: StoryUiModel =
            intent.getParcelableCompat<StoryUiModel>(DOWNLOAD_STORY_MODEL_KEY) ?: return
        story.downloadId?.let { fetch.pause(it) }
    }

    private fun buildDownloadRequest(storyModel: StoryUiModel): Request {
        val url = RuntimeConfig.env.fileBaseUrl + storyModel.audioFile
        val filePath = "${applicationContext.filesDir}/${storyModel.audioFile}"

        return Request(url, filePath).apply {
            tag = storyModel.persianName

            priority = Priority.HIGH
            networkType = NetworkType.ALL
            autoRetryMaxAttempts = 3

            extras = Extras(
                hashMapOf(
                    STORY_HASH to storyModel.audioFile.orEmpty(),
                    ENTITY_ID to storyModel.entityId.toString(),
                    THUMBNAIL to (storyModel.previewImage ?: storyModel.coverImage ?: ""),
                    DOWNLOAD_ID to id.toString()
                )
            )
            addHeader("Authorization", "Bearer ${getTokenUseCase()}")
            addHeader("App-Version", BuildConfig.VERSION_NAME)
            addHeader("Origin", "Android App")
            Log.d(
                "buildDownloadRequest",
                "buildDownloadRequest: ${getTokenUseCase()}"
            )
        }
    }

    private fun stopDownloadService(withError: Boolean = false) {

        if (withError)
            Toaster.message(applicationContext, R.string.foreground_download_error)

        fetch.apply {
            if (!isClosed) {
                pauseAll()
                removeListener(this@DownloadForegroundService)
            }
        }

        stopForeground(true)
        stopSelf()

    }

    private fun checkActiveDownloadIds(onResult: (downloadIds: List<Int>) -> Unit) {
        fetch.getDownloadsWithStatus(
            listOf(Status.DOWNLOADING, Status.QUEUED, Status.ADDED)
        ) { downloads ->
            val ids = downloads.map { it.id }
            onResult(ids)
        }
    }

    private fun executeDownloadRequest(hasError: Boolean, requestId: Int) {
        val storyModel = downloadingStory ?: run {
            stopDownloadService(true)
            return
        }

        serviceScope.launch {
            when (val result =
                downloadRepositoryUseCase(
                    storyModel.entityId
                )) {
                is Result.Success<*> -> {
                    AppLog.d("${DOWNLOAD_TAG} =>> downloadRequest success")
                    if (hasError) {
                        delay(1500)
                        startDownloadStory(applicationContext, storyModel)
                    } else {
                        fetch.resume(requestId)

                    }
                }

                is Result.Error -> {
                    AppLog.d("${DOWNLOAD_TAG} =>> downloadRequest failed")
                    withContext(Dispatchers.Main) { stopDownloadService(true) }
                }
            }
        }
    }

    private fun showErrorNotificationAndStop() {
        val errorNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
                NotificationType.DOWNLOAD,
                Random.nextLong(),
                title = getString(R.string.foreground_download_error),
                message = "",
                null,
                null
            ), ongoing = false
        )

        notificationManager.showNotificationSafely(context = this, notification = errorNotification)

        stopDownloadService(true)
    }

    private fun handleOnErrorDownload(error: Error) {
        error.throwable?.message?.let {
            downloadStoryErrorEvent(it)
        }

        AppLog.d("${DOWNLOAD_TAG} =>> Error handled: ${error.throwable?.javaClass?.simpleName}")

        val response = error.httpResponse

        val isNetworkError = error.throwable is java.net.SocketTimeoutException ||
                error.throwable is java.net.SocketException ||
                error.throwable is java.io.IOException

        if (response == null && !isNetworkError) {
            showErrorNotificationAndStop()
            return
        }

        if (errorRetryCounter >= MAX_ERROR_RETRY) {
            showErrorNotificationAndStop()
            return
        }

        if (response != null && response.code != FORBIDEN_CODE_PODSPACE) {
            showErrorNotificationAndStop()
            return
        }

        errorRetryCounter++
        serviceScope.launch {
            delay(1000)
            executeDownloadRequest(true, -1)
        }
    }

    private fun handleOnCompletedDownload(download: Download) {
        errorRetryCounter = 0
        sendCompletionEvent(download)

        val completedNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
                NotificationType.DOWNLOAD,
                Random.nextLong(),
                title = getString(R.string.download_complete),
                message = download.tag ?: "",
                null,
                null
            ), ongoing = false
        )

        notificationManager.showNotificationSafely(
            context = this,
            notification = completedNotification
        )

        checkActiveDownloadIds { downloadIds ->
            if (downloadIds.isNotEmpty()) {
                fetch.resume(downloadIds[0])
            } else {
                stopDownloadService()
            }
        }
    }


    private fun handleOnProgressDownload(
        download: Download,
        downloadedBytesPerSecond: Long
    ) {
        downloadingStory?.let { story ->
            val progress = download.progress
            val speed =
                getString(R.string.foreground_download_ltr_embed) + (downloadedBytesPerSecond / 1024).toString() + getString(
                    R.string.foreground_download_kb_s
                )

            val updatedNotification = notificationManager.buildDownloadNotification(
                NotificationUiModel(
                    NotificationType.DOWNLOAD,
                    notificationId = PROGRESS_NOTIFICATION_ID.toLong(),
                    title = story.persianName ?: "",
                    message = getString(
                        R.string.foreground_download_downloaded_percent,
                        progress,
                        speed
                    ),
                    null,
                    null
                ), progress, ongoing = true
            )

            notificationManager.showNotificationSafely(
                context = this,
                notification = updatedNotification,
                notificationId = PROGRESS_NOTIFICATION_ID
            )

        }
    }

    /**
     * download listener callbacks
     */
    override fun onAdded(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onAdded , state : ${download.status}")

    }

    override fun onCancelled(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onCancelled  , state : ${download.status}")
    }

    override fun onCompleted(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onCompleted, state: ${download.status}")
        handleOnCompletedDownload(download)
    }

    override fun onDeleted(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onDeleted  , state : ${download.status}")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        AppLog.d("${DOWNLOAD_TAG} =>> onDownloadBlockUpdated  , state : ${download.status}")
    }

    override fun onError(download: Download, error: Error, throwable: Throwable?) {
        AppLog.d("${DOWNLOAD_TAG} =>> onError ${throwable?.message}, errorResponse: ${error.httpResponse?.errorResponse}, code: ${error.httpResponse?.code}")

        handleOnErrorDownload(error)
    }

    override fun onPaused(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onPaused  , state : ${download.status}")

        checkActiveDownloadIds { downloadIds ->
            if (downloadIds.isNotEmpty()) {
                fetch.resume(downloadIds[0])
            } else {
                stopDownloadService()
            }
        }
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {
        AppLog.d("${DOWNLOAD_TAG} =>> onProgress : ${download.progress} , $downloadedBytesPerSecond , name : ${download.tag} , total :  ${download.total} , downloaded  : ${download.downloaded}")

        handleOnProgressDownload(download, downloadedBytesPerSecond)

    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        AppLog.d("${DOWNLOAD_TAG} =>> onQueued  , state : ${download.status}")
    }

    override fun onRemoved(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onRemoved   , state : ${download.status}")
    }

    override fun onResumed(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onResumed   , state : ${download.status}")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        AppLog.d("${DOWNLOAD_TAG} =>> onStarted  , state : ${download.status}")
        Toaster.message(applicationContext, getString(R.string.single_download_is_started))
    }

    override fun onWaitingNetwork(download: Download) {
        AppLog.d("${DOWNLOAD_TAG} =>> onWaitingNetwork")
    }


    /**
     * events
     */

    private fun sendCompletionEvent(download: Download) {
        download.tag?.let {
            eventManager.downloadStoryDoneEvent(
                downloadingStory?.entityId ?: 0,
                it
            )
        }
    }

    private fun downloadStoryErrorEvent(it: String) {
        eventManager.downloadStoryErrorEvent(
            downloadingStory?.entityId ?: 0, it
        )
    }


}
