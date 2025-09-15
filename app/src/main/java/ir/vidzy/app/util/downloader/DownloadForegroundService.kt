package ir.vidzy.app.util.downloader

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MAX
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Error
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2.Request
import com.tonyodev.fetch2.Status
import com.tonyodev.fetch2core.DownloadBlock
import com.tonyodev.fetch2core.Extras
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.app.util.extension.createImageUrl
import ir.vidzy.app.util.extension.startDownloadService
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.widget.Toaster
import ir.vidzy.app.viewmodel.MainViewModel
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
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


        fun pauseDownloadingService(context: Context, video: Video) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_PAUSE
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                video
            )

            context.startDownloadService(downloadIntent)
        }

        fun resumePausedVideo(context: Context, video: Video) {
            val downloadIntent =
                Intent(context, DownloadForegroundService::class.java)
            downloadIntent.putExtra(
                DOWNLOAD_COMMAND_KEY,
                DOWNLOAD_COMMAND_RESUME
            )
            downloadIntent.putExtra(
                DOWNLOAD_VIDEO_MODEL_KEY,
                video
            )

            context.startDownloadService(downloadIntent)
        }

        fun startDownloadVideo(context: Context, video: Video?) {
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

    var downloadingVideo: Video? = null

    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification

    var downloadJob: Job? = null

    var onProgressCounter = 0
    var averageSpeed = 0F


    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase

    @Inject
    lateinit var eventManager: EventManager

    @Inject
    lateinit var fetch: Fetch


    override fun onCreate() {
        super.onCreate()


        fetch.addListener(this)


        notificationBuilder =
            NotificationManager.getDownloadNotification(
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
        notificationBuilder.setOngoing(true)
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(MainActivity.PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
        intent.flags = FLAG_ACTIVITY_NEW_TASK
        intent.flags = FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntentFlag =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_IMMUTABLE
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        val pendingIntent =
            PendingIntent.getActivity(
                this,
                System.currentTimeMillis().toInt(),
                intent,
                pendingIntentFlag
            )

        notificationBuilder.setContentIntent(pendingIntent)

        downloadNotification = notificationBuilder.setOngoing(true)
            .setSmallIcon(R.mipmap.ic_notification_small)
            .setLargeIcon(
                BitmapFactory.decodeResource(
                    applicationContext.resources,
                    R.mipmap.ic_launcher
                )
            )
            .setContentTitle(getString(R.string.foreground_is_downloading))
            .setPriority(PRIORITY_MAX)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build()

        startForeground(1, downloadNotification)

        Logger.d("newD", "onCreate is called ")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d(
            "newD",
            "onStartCommand is called  , command is :  ${intent?.getStringExtra(DOWNLOAD_COMMAND_KEY)}"
        )

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)

            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                if (downloadJob == null || (downloadJob != null && !downloadJob!!.isActive)) {

                    val video = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video

                    downloadJob?.cancel()

                    val url = BuildConfig.VIDEO_BASE_URL + video!!.videoHash
                    val filePath =
                        applicationContext.filesDir.toString() + "/" + "${video!!.videoHash}"
                    val request = Request(
                        url, filePath
                    )

                    request.tag = video!!.name
                    var hashMap: HashMap<String, String> = HashMap()
                    hashMap.put(VIDEO_HASH, video!!.videoHash!!)
                    hashMap.put(ENTITY_ID, video!!.entityId!!.toString())
                    hashMap.put(THUMBNAIL, video!!.thumbnail!!)
                    hashMap.put(DOWNLOAD_ID, request.id.toString())
                    request.extras = Extras(hashMap)
                    request.addHeader(
                        "Authorization",
                        "Bearer " + videoRepositoryUseCase.getToken()
                    )

                    fetch?.getDownloadsWithStatus(
                        listOf(
                            Status.DOWNLOADING,
                            Status.QUEUED,
                            Status.ADDED
                        )
                    ) { downloads ->
                        fetch!!.enqueue(request, { updatedRequest ->
                            Logger.d("newD", "updatedRequest")
                        }) { error ->
                            Logger.d("newD", "error , ${error.throwable?.message}")
                            stopDownloadService()
                            error.throwable?.message?.let {
                                Toaster.message(applicationContext, it, Toast.LENGTH_LONG)
                            }
                        }

                        if (downloads.isEmpty()) {
                            fetch?.resume(request.id)
                            downloadingVideo =
                                it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video
                        } else {
                            fetch?.pause(request.id)
                            Toaster.message(
                                applicationContext,
                                getString(R.string.single_download_is_added_to_que)
                            )
                        }
                    }

                }


            } else if (command == DOWNLOAD_COMMAND_PAUSE) {
                val video = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video
                fetch?.pause(video.downloadId)
            }
        }

        return START_NOT_STICKY
    }

    private fun updateNotificationManager(
        video: Video,
        name: String,
        videoSize: Long,
        downloadedSize: Long,
        downloadedPercent: Int,
        speed: String
    ) {
        ir.vidzy.app.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            videoSize,
            downloadedSize,
            name, speed
        )

        EventBus.getDefault()
            .post(EventBusDownloadModel(name, downloadedPercent, video.entityId))

        EventBus.getDefault()
            .post(EventBusVideoModel(video.videoHash!!, false))
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("newD", "onBind is called ")
        return null
    }

    private fun stopDownloadService(withError: Boolean = false) {

        downloadingVideo?.let {
            EventBus.getDefault()
                .post(EventBusVideoModel(it.videoHash!!, true))
        }

        if (withError)
            Toaster.message(applicationContext, R.string.foreground_download_error)

        CoroutineScope(Dispatchers.IO).launch {
            downloadJob?.cancel()
            fetch?.let {
                if (!it.isClosed) {
                    it.pauseAll()
                    it.removeListener(this@DownloadForegroundService)
                }
            }
        }.also {
            stopForeground(true)
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d("newD", "onDestroy is called ")
        fetch?.pauseAll()
        EventBus.getDefault()
            .post(EventBusDownloadModel("name", 0, 0))
    }


    // download listener
    override fun onAdded(download: Download) {
        Logger.d("newD", "onAdded , state : ${download.status}")
        EventBus.getDefault()
            .post(EventBusDownloadModel("name", 0, 0))
    }

    override fun onCancelled(download: Download) {
        Logger.d("newD", "onCancelled  , state : ${download.status}")
    }

    override fun onCompleted(download: Download) {

        Logger.d("newD", "onCompleted  , state : ${download.status}")
        CoroutineScope(Dispatchers.IO).launch {
            val entityId = download.extras.getString(ENTITY_ID, "0").toLong()
            videoRepositoryUseCase.publishDownloadEvent(entityId)
        }
        val name = download.tag
        name?.let {
            eventManager.sendDownloadCompleted(it)
        }

        val type: NotificationType = NotificationType.ALERT
        val notificationId = (10000..99999).random().toLong()
        val title: String = getString(R.string.foreground_download_completed_notification)
        val body: String = download.tag?.let { it } ?: kotlin.run { "" }
        val link = null
        val imageHash = download.extras.getString(THUMBNAIL, "")
        // get image bitmap
        val image = getBitmapFromUrl(createImageUrl(imageHash))

        var messageId: Long = -1L


        val notificationModel = NotificationModel(
            type, notificationId, 0, title, body, link, image, messageId
        )
        NotificationManager.showDownloadStatusNotification(applicationContext, notificationModel)
        stopDownloadService()
    }

    override fun onDeleted(download: Download) {
        Logger.d("newD", "onDeleted  , state : ${download.status}")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Logger.d("newD", "onDownloadBlockUpdated  , state : ${download.status}")
    }

    override fun onError(
        download: Download,
        error: Error,
        throwable: Throwable?
    ) {
        val type: NotificationType = NotificationType.ALERT
        val notificationId = (10000..99999).random().toLong()
        val title: String = getString(R.string.foreground_download_error_notification)
        val body: String = download.tag?.let { it } ?: kotlin.run { "" }
        val link = null
        val imageHash = null
        // get image bitmap
        val image = null

        var messageId: Long = -1L


        val notificationModel = NotificationModel(
            type, notificationId, 0, title, body, link, image, messageId
        )
        error.throwable?.message?.let { eventManager.sendDownloadError(error = it) }
        Logger.d(
            "newD",
            "onError ${throwable?.message} , errorResponse : ${error.httpResponse?.errorResponse} and code : ${error.httpResponse?.code}"
        )
        error.httpResponse?.let {
            if (it.code == 403) {
                downloadingVideo?.let {
                    CoroutineScope(Dispatchers.Main).launch {
                        when (val result = videoRepositoryUseCase.downloadRequest(
                            downloadingVideo!!.entityId,
                            BuildConfig.FLAVOR
                        )) {
                            is Result.Success -> {
                                Logger.d("newD", "refreshToken is Success")
                                delay(1500)
                                val downloadIntent =
                                    Intent(
                                        applicationContext,
                                        DownloadForegroundService::class.java
                                    )
                                val command = DOWNLOAD_COMMAND_START
                                downloadIntent.putExtra(
                                    DOWNLOAD_COMMAND_KEY,
                                    command
                                )
                                downloadIntent.putExtra(
                                    DOWNLOAD_VIDEO_MODEL_KEY,
                                    it
                                )
                                applicationContext.startDownloadService(downloadIntent)
                            }

                            is Result.Error -> {
                                Logger.d("newD", "refreshToken is Error")
                                stopDownloadService(true)
                            }
                        }
                    }
                }

            } else {
                NotificationManager.showDownloadStatusNotification(
                    applicationContext,
                    notificationModel
                )
                stopDownloadService(true)
            }
        } ?: kotlin.run {
            NotificationManager.showDownloadStatusNotification(
                applicationContext,
                notificationModel
            )
            stopDownloadService(true)
        }
    }

    override fun onPaused(download: Download) {
        Logger.d("newD", "onPaused  , state : ${download.status}")

        fetch?.getDownloadsWithStatus(Status.DOWNLOADING) { downloads ->
            if (downloads.isNotEmpty()) {
                fetch?.resume(downloads[0].id)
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
        onProgressCounter++
        averageSpeed += downloadedBytesPerSecond
        if (onProgressCounter > 10) {
            Logger.d(
                "newD",
                "onProgress , averageSpeed is :  ${(averageSpeed / (1024 * onProgressCounter)).toInt()} "
            )
            eventManager.sendDownloadSpeed(
                (averageSpeed / (1024 * onProgressCounter)).toInt().toString()
            )
            onProgressCounter = 0
            averageSpeed = 0F
        }
        Logger.d(
            "newD",
            "onProgress : ${download.progress} , $downloadedBytesPerSecond , name : ${download.tag} , total :  ${download.total} , downloaded  : ${download.downloaded}"
        )


        downloadingVideo?.let {
            updateNotificationManager(
                downloadingVideo!!,
                download.tag!!,
                download.total,
                download.downloaded,
                download.progress,
                (downloadedBytesPerSecond / 1024).toString()
            )
        }

    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        Logger.d("newD", "onQueued  , state : ${download.status}")
    }

    override fun onRemoved(download: Download) {
        Logger.d("newD", "onRemoved   , state : ${download.status}")
    }

    override fun onResumed(download: Download) {
        Logger.d("newD", "onResumed   , state : ${download.status}")
        EventBus.getDefault()
            .post(EventBusDownloadModel("name", 0, 0))
        CoroutineScope(Dispatchers.Main).launch {
            Toaster.message(applicationContext, getString(R.string.single_download_is_started))
        }
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Logger.d("newD", "onStarted  , state : ${download.status}")
    }

    override fun onWaitingNetwork(download: Download) {
        Logger.d("newD", "onWaitingNetwork")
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