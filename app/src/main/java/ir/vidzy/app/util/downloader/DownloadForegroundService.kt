package ir.vidzy.app.util.downloader

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.tonyodev.fetch2.Download
import ir.tonyodev.fetch2.Error
import ir.tonyodev.fetch2.Fetch
import ir.tonyodev.fetch2.FetchListener
import ir.tonyodev.fetch2.Request
import ir.tonyodev.fetch2.Status
import ir.tonyodev.fetch2core.DownloadBlock
import ir.tonyodev.fetch2core.Extras
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.model.NotificationUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.app.util.extension.getParcelableExtraCompat
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.authentication.GetTokenUseCase
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.download.PublishDownloadEventUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject


@AndroidEntryPoint
class DownloadForegroundService : Service(), FetchListener {

    companion object {
        const val VIDEO_HASH = "videoHash"
        const val ENTITY_ID = "entityId"
        const val THUMBNAIL = "thumbnail"
        const val DOWNLOAD_ID = "downloadId"


        fun pauseDownloadingVideo(context: Context, videoUiModel: VideoUiModel) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_PAUSE
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                videoUiModel
            )

            context.startDownloadService(downloadIntent)
        }

        fun resumePausedVideo(context: Context, videoUiModel: VideoUiModel) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_RESUME
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                videoUiModel
            )

            context.startDownloadService(downloadIntent)
        }

        fun startDownloadVideo(context: Context, video: VideoUiModel) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)

            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_START
            )

            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                video
            )

            context.startDownloadService(downloadIntent)
        }
    }

    var downloadingVideo: VideoUiModel? = null

    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification


    var onProgressCounter = 0
    var averageSpeed = 0F

    private val FORBIDEN_CODE_PODSPACE = 403

    private val DOWNLOAD_TAG = "download_tag"

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)

    @Inject
    lateinit var publishDownloadEventUseCase: PublishDownloadEventUseCase

    @Inject
    lateinit var getTokenUseCase: GetTokenUseCase

    @Inject
    lateinit var downloadRequestUseCase: DownloadRequestUseCase

    @Inject
    lateinit var eventManager: EventManager

    @Inject
    lateinit var fetch: Fetch


    override fun onCreate() {
        super.onCreate()
        Logger.d(DOWNLOAD_TAG, "onCreate called")

        fetch.addListener(this)

        createDownloadNotification()

        startForeground(1, downloadNotification)

    }

    private fun createDownloadNotification() {
        notificationBuilder = NotificationManager.getDownloadNotification(
            applicationContext,
            NotificationUiModel(
                type = NotificationType.ALERT,
                notificationId = 12,
                userId = 1,
                title = "",
                message = "",
                link = null,
                image = null,
                messageId = 123,
            )
        ).apply {
            setOnlyAlertOnce(true)
            setOngoing(true)
            setContentIntent(createPendingIntent())
            setProgress(100, 0, false)
        }

        downloadNotification = notificationBuilder.apply {
            setSmallIcon(R.mipmap.ic_notification_small)
            setLargeIcon(
                BitmapFactory.decodeResource(
                    applicationContext.resources,
                    R.mipmap.ic_launcher
                )
            )
            setContentTitle(getString(R.string.foreground_is_downloading))
            setPriority(Notification.PRIORITY_MAX)
            setCategory(Notification.CATEGORY_SERVICE)
        }.build()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.d(
            DOWNLOAD_TAG,
            "onStartCommand is called  , command is :  ${intent?.getStringExtra(DOWNLOAD_COMMAND_KEY)}"
        )

        handleOnStartCommand(intent)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d(DOWNLOAD_TAG, "onBind is called ")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d(DOWNLOAD_TAG, "onDestroy is called ")
        handleOnDestroyService()
    }

    private fun handleOnDestroyService() {
        fetch.pauseAll()
        serviceScope.cancel()
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra(MainActivity.PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntentFlag =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

        return PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            pendingIntentFlag
        )
    }

    private fun handleOnStartCommand(intent: Intent?) {
        if (intent == null) return

        val command = intent.getStringExtra(DOWNLOAD_COMMAND_KEY) ?: return

        when (command) {
            DOWNLOAD_COMMAND_START, DOWNLOAD_COMMAND_RESUME -> handleStartOrResume(intent)
            DOWNLOAD_COMMAND_PAUSE -> handlePause(intent)
        }
    }

    private fun handleStartOrResume(intent: Intent) {

        val video: VideoUiModel =
            intent.getParcelableExtraCompat(DOWNLOAD_VIDEO_MODEL_KEY) ?: return

        val request = buildDownloadRequest(video)

        fetch.getDownloadsWithStatus(
            listOf(Status.DOWNLOADING, Status.QUEUED, Status.ADDED)
        ) { downloads ->
            fetch.enqueue(request, {
                Logger.d(DOWNLOAD_TAG, "Request enqueued: ${request.id}")
            }) { error ->
                Logger.d(DOWNLOAD_TAG, "Error: ${error.throwable?.message}")
                stopDownloadService(withError = true)
            }

            if (downloads.isEmpty()) {
                fetch.resume(request.id)
                downloadingVideo = video
            } else {
                fetch.pause(request.id)
                Toaster.message(
                    applicationContext,
                    getString(R.string.single_download_is_added_to_que)
                )
            }
        }
    }

    private fun handlePause(intent: Intent) {
        val video: VideoUiModel =
            intent.getParcelableExtraCompat(DOWNLOAD_VIDEO_MODEL_KEY) ?: return
        video.downloadId?.let { fetch.pause(it) }
    }

    private fun buildDownloadRequest(video: VideoUiModel): Request {
        val url = RuntimeConfig.env.videoBaseUrl + video.videoHash
        val filePath = "${applicationContext.filesDir}/${video.videoHash}"

        return Request(url, filePath).apply {
            tag = video.title

            extras = Extras(
                hashMapOf(
                    VIDEO_HASH to video.videoHash.orEmpty(),
                    ENTITY_ID to video.entityId.toString(),
                    THUMBNAIL to (video.image ?: ""),
                    DOWNLOAD_ID to id.toString()
                )
            )

            addHeader("Authorization", "Bearer ${getTokenUseCase()}")
        }
    }

    private fun updateNotificationManager(
        video: VideoUiModel,
        download: Download,
        speed: String
    ) {
        NotificationManager.updateDownloadNotificationProgressBar(
            download.progress,
            download.total,
            download.downloaded,
            video.title, speed
        )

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


    // download listener
    override fun onAdded(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onAdded , state : ${download.status}")

    }

    override fun onCancelled(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onCancelled  , state : ${download.status}")
    }

    override fun onCompleted(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onCompleted, state: ${download.status}")

        publishDownloadEvent(download)
        sendCompletionEvent(download)

        val notificationModel = buildCompletionNotification(download)
        NotificationManager.showDownloadStatusNotification(applicationContext, notificationModel)


        stopDownloadService(withError = false)
    }

    private fun publishDownloadEvent(download: Download) {
        serviceScope.launch {
            val entityId = download.extras.getString(ENTITY_ID, "0").toLong()
            publishDownloadEventUseCase(entityId)
        }
    }

    private fun sendCompletionEvent(download: Download) {
        download.tag?.let { eventManager.sendDownloadCompleted(it) }
    }

    private fun buildCompletionNotification(download: Download): NotificationUiModel {
        val notificationId = (10000..99999).random().toLong()
        val title = getString(R.string.foreground_download_completed_notification)
        val body = download.tag.orEmpty()
        val imageHash = download.extras.getString(THUMBNAIL, "")
        val image = getBitmapFromUrl(createImageUrl(imageHash))

        return NotificationUiModel(
            type = NotificationType.ALERT,
            notificationId = notificationId,
            userId = 0,
            title = title,
            message = body,
            link = null,
            image = image,
            messageId = -1L
        )
    }

    override fun onDeleted(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onDeleted  , state : ${download.status}")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Logger.d(DOWNLOAD_TAG, "onDownloadBlockUpdated  , state : ${download.status}")
    }

    override fun onError(download: Download, error: Error, throwable: Throwable?) {
        Logger.d(
            DOWNLOAD_TAG,
            "onError ${throwable?.message}, errorResponse: ${error.httpResponse?.errorResponse}, code: ${error.httpResponse?.code}"
        )

        error.throwable?.message?.let { eventManager.sendDownloadError(it) }

        val notification = buildErrorNotification(download)

        val response = error.httpResponse
        if (response == null) {
            showErrorNotificationAndStop(notification)
            return
        }

        if (response.code == FORBIDEN_CODE_PODSPACE) {
            handlePodSpaceForbiddenError()
        } else {
            showErrorNotificationAndStop(notification)
        }
    }

    private fun buildErrorNotification(download: Download): NotificationUiModel {
        val notificationId = (10000..99999).random().toLong()
        val title = getString(R.string.foreground_download_error)
        val body = download.tag.orEmpty()

        return NotificationUiModel(
            type = NotificationType.ALERT,
            notificationId = notificationId,
            userId = 0,
            title = title,
            message = body,
            link = null,
            image = null,
            messageId = -1L
        )
    }

    private fun handlePodSpaceForbiddenError() {
        val video = downloadingVideo ?: run {
            stopDownloadService(true)
            return
        }

        serviceScope.launch {
            when (val result =
                downloadRequestUseCase(
                    video.entityId,
                    BuildConfig.FLAVOR
                )) {
                is Result.Success -> {
                    Logger.d(DOWNLOAD_TAG, "downloadRequest success")
                    delay(1500)
                    startDownloadVideo(applicationContext, video)
                }

                is Result.Error -> {
                    Logger.d(DOWNLOAD_TAG, "downloadRequest failed")
                    stopDownloadService(true)
                }
            }
        }
    }

    private fun showErrorNotificationAndStop(notification: NotificationUiModel) {
        NotificationManager.showDownloadStatusNotification(applicationContext, notification)
        stopDownloadService(true)
    }


    override fun onPaused(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onPaused  , state : ${download.status}")

        fetch.getDownloadsWithStatus(Status.DOWNLOADING) { downloads ->
            if (downloads.isNotEmpty()) {
                fetch.resume(downloads[0].id)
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
        sendAverageDownloadSpeedEvent(downloadedBytesPerSecond)
        Logger.d(
            DOWNLOAD_TAG,
            "onProgress : ${download.progress} , $downloadedBytesPerSecond , name : ${download.tag} , total :  ${download.total} , downloaded  : ${download.downloaded}"
        )


        downloadingVideo?.let {
            updateNotificationManager(
                it,
                download,
                speed = (downloadedBytesPerSecond / 1024).toString()
            )
        }

    }

    private fun sendAverageDownloadSpeedEvent(downloadedBytesPerSecond: Long) {
        onProgressCounter++
        averageSpeed += downloadedBytesPerSecond
        if (onProgressCounter > 10) {
            Logger.d(
                DOWNLOAD_TAG,
                "onProgress , averageSpeed is :  ${(averageSpeed / (1024 * onProgressCounter)).toInt()} "
            )
            eventManager.sendDownloadSpeed(
                (averageSpeed / (1024 * onProgressCounter)).toInt().toString()
            )
            onProgressCounter = 0
            averageSpeed = 0F
        }
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        Logger.d(DOWNLOAD_TAG, "onQueued  , state : ${download.status}")
    }

    override fun onRemoved(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onRemoved   , state : ${download.status}")
    }

    override fun onResumed(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onResumed   , state : ${download.status}")
        Toaster.message(applicationContext, getString(R.string.single_download_is_started))
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Logger.d(DOWNLOAD_TAG, "onStarted  , state : ${download.status}")
    }

    override fun onWaitingNetwork(download: Download) {
        Logger.d(DOWNLOAD_TAG, "onWaitingNetwork")
    }

    private fun getBitmapFromUrl(imageUrl: String): Bitmap? {
        return try {
            val connection = URL(imageUrl).openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val input = connection.inputStream
            BitmapFactory.decodeStream(input)
        } catch (e: Exception) {
            null
        }
    }

}
