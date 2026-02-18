package ir.vidzy.tv.coreUi.download

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import ir.tonyodev.fetch2.Download
import ir.tonyodev.fetch2.Error
import ir.tonyodev.fetch2.Fetch
import ir.tonyodev.fetch2.FetchListener
import ir.tonyodev.fetch2.Request
import ir.tonyodev.fetch2.Status
import ir.tonyodev.fetch2core.DownloadBlock
import ir.tonyodev.fetch2core.Extras
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.authentication.GetTokenUseCase
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.download.PublishDownloadEventUseCase
import ir.vidzy.tv.MainActivity
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.component.toast.ToastDispatcher
import ir.vidzy.tv.coreUi.download.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.tv.coreUi.download.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.vidzy.tv.coreUi.download.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.vidzy.tv.coreUi.download.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.tv.coreUi.download.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.tv.coreUi.ext.createImageUrl
import ir.vidzy.tv.coreUi.ext.getParcelableExtraCompat
import ir.vidzy.tv.coreUi.ext.startDownloadService
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.notification.NotificationManager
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
        const val VIDEO_TYPE = "videoType"
        const val ENTITY_ID = "entityId"
        const val THUMBNAIL = "thumbnail"
        const val DOWNLOAD_ID = "downloadId"


        fun pauseDownloadingVideo(context: Context, videoModel: VideoModel) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_PAUSE
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                videoModel
            )

            context.startDownloadService(downloadIntent)
        }

        fun resumePausedVideo(context: Context, videoModel: VideoModel) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_RESUME
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                videoModel
            )

            context.startDownloadService(downloadIntent)
        }

        fun startDownloadVideo(context: Context, video: VideoModel) {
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

    var downloadingVideo: VideoModel? = null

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

    @Inject
    lateinit var toastDispatcher: ToastDispatcher


    override fun onCreate() {
        super.onCreate()
        Log.d(DOWNLOAD_TAG, "onCreate called")
        serviceScope.launch {
            toastDispatcher.showToast(
                KidzyToastModel(textRes = R.string.single_download_is_added_to_que)
            )
        }

        fetch.addListener(this)

        createDownloadNotification()

        startForeground(1, downloadNotification)

    }

    private fun createDownloadNotification() {
        notificationBuilder = NotificationManager.getDownloadNotification(
            applicationContext,
            NotificationModel(
                type = NotificationType.ALERT,
                12,
                1,
                title = "",
                message = "",
                null,
                null,
                123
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
        Log.d(
            DOWNLOAD_TAG,
            "onStartCommand is called  , command is :  ${intent?.getStringExtra(DOWNLOAD_COMMAND_KEY)}"
        )

        handleOnStartCommand(intent)

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Log.d(DOWNLOAD_TAG, "onBind is called ")
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(DOWNLOAD_TAG, "onDestroy is called ")
        handleOnDestroyService()
    }

    private fun handleOnDestroyService() {
        fetch.pauseAll()
        serviceScope.cancel()
    }

    private fun createPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
//            putExtra(MainActivity.PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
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

        val video: VideoModel = intent.getParcelableExtraCompat(DOWNLOAD_VIDEO_MODEL_KEY) ?: return

        val request = buildDownloadRequest(video)

        fetch.getDownloadsWithStatus(
            listOf(Status.DOWNLOADING, Status.QUEUED, Status.ADDED)
        ) { downloads ->
            fetch.enqueue(request, {
                Log.d(DOWNLOAD_TAG, "Request enqueued: ${request.id}")
            }) { error ->
                Log.d(DOWNLOAD_TAG, "Error: ${error.throwable?.message}")
                stopDownloadService(withError = true)
            }

            if (downloads.isEmpty()) {
                fetch.resume(request.id)
                downloadingVideo = video
            } else {
                fetch.pause(request.id)

                Log.d(DOWNLOAD_TAG, "single_download_is_added_to_que")
                serviceScope.launch {
                    toastDispatcher.showToast(
                        KidzyToastModel(textRes = R.string.single_download_is_added_to_que)
                    )
                }
            }
        }
    }

    private fun handlePause(intent: Intent) {
        val video: VideoModel = intent.getParcelableExtraCompat(DOWNLOAD_VIDEO_MODEL_KEY) ?: return
        video.downloadId?.let { fetch.pause(it) }
    }

    private fun buildDownloadRequest(video: VideoModel): Request {
        val url = BuildConfig.VIDEO_BASE_URL + video.videoHash
        val filePath = "${applicationContext.filesDir}/${video.videoHash}"

        return Request(url, filePath).apply {
            tag = video.title

            extras = Extras(
                hashMapOf(
                    VIDEO_HASH to video.videoHash.orEmpty(),
                    VIDEO_TYPE to video.type.name,
                    ENTITY_ID to video.entityId.toString(),
                    THUMBNAIL to (video.image ?: ""),
                    DOWNLOAD_ID to id.toString()
                )
            )

            addHeader("Authorization", "Bearer ${getTokenUseCase()}")
        }
    }

    private fun updateNotificationManager(
        video: VideoModel,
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

        if (withError) {
            Log.d(DOWNLOAD_TAG, "foreground_download_error")
            serviceScope.launch {
                toastDispatcher.showToast(
                    KidzyToastModel(
                        textRes = R.string.foreground_download_error,
                        state = KidzyToastState.Error
                    )
                )
            }
        }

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
        Log.d(DOWNLOAD_TAG, "onAdded , state : ${download.status}")

    }

    override fun onCancelled(download: Download) {
        Log.d(DOWNLOAD_TAG, "onCancelled  , state : ${download.status}")
    }

    override fun onCompleted(download: Download) {
        Log.d(DOWNLOAD_TAG, "onCompleted, state: ${download.status}")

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

    private fun buildCompletionNotification(download: Download): NotificationModel {
        serviceScope.launch {
            toastDispatcher.showToast(
                KidzyToastModel(textRes = R.string.foreground_download_completed_notification)
            )
        }
        val notificationId = (10000..99999).random().toLong()
        val title = getString(R.string.foreground_download_completed_notification)
        val body = download.tag.orEmpty()
        val imageHash = download.extras.getString(THUMBNAIL, "")
        val image = getBitmapFromUrl(imageHash.createImageUrl())

        return NotificationModel(
            type = NotificationType.ALERT,
            notificationId,
            0,
            title = title,
            message = body,
            link = null,
            image,
            messageId = -1L
        )
    }

    override fun onDeleted(download: Download) {
        Log.d(DOWNLOAD_TAG, "onDeleted  , state : ${download.status}")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Log.d(DOWNLOAD_TAG, "onDownloadBlockUpdated  , state : ${download.status}")
    }

    override fun onError(download: Download, error: Error, throwable: Throwable?) {
        Log.d(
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

    private fun buildErrorNotification(download: Download): NotificationModel {
        val notificationId = (10000..99999).random().toLong()
        val title = getString(R.string.foreground_download_error)
        val body = download.tag.orEmpty()

        return NotificationModel(
            type = NotificationType.ALERT,
            notificationId,
            0,
            title = title,
            message = body,
            link = null,
            null,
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
                    Log.d(DOWNLOAD_TAG, "downloadRequest success")
                    delay(1500)
                    startDownloadVideo(applicationContext, video)
                }

                is Result.Error -> {
                    Log.d(DOWNLOAD_TAG, "downloadRequest failed")
                    Log.d(DOWNLOAD_TAG, result.error.toString())
                    stopDownloadService(true)
                }
            }
        }
    }

    private fun showErrorNotificationAndStop(notification: NotificationModel) {
        NotificationManager.showDownloadStatusNotification(applicationContext, notification)
        stopDownloadService(true)
    }


    override fun onPaused(download: Download) {
        Log.d(DOWNLOAD_TAG, "onPaused  , state : ${download.status}")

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
        Log.d(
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
            Log.d(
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
        Log.d(DOWNLOAD_TAG, "onQueued  , state : ${download.status}")
    }

    override fun onRemoved(download: Download) {
        Log.d(DOWNLOAD_TAG, "onRemoved   , state : ${download.status}")
    }

    override fun onResumed(download: Download) {
        Log.d(DOWNLOAD_TAG, "onResumed   , state : ${download.status}")

        serviceScope.launch {
            toastDispatcher.showToast(
                KidzyToastModel(textRes = R.string.single_download_is_started)
            )
        }
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Log.d(DOWNLOAD_TAG, "onStarted  , state : ${download.status}")
    }

    override fun onWaitingNetwork(download: Download) {
        Log.d(DOWNLOAD_TAG, "onWaitingNetwork")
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