package ir.vidzy.app.exoDownloader

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.google.android.exoplayer2.offline.Download
import com.google.android.exoplayer2.offline.DownloadManager
import com.google.android.exoplayer2.offline.DownloadManager.Listener
import com.google.android.exoplayer2.offline.DownloadRequest
import com.google.android.exoplayer2.offline.DownloadService
import com.google.android.exoplayer2.scheduler.Requirements
import com.google.android.exoplayer2.scheduler.Scheduler
import com.google.android.exoplayer2.ui.DownloadNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.downloader.BaseCustomDataSource
import ir.vidzy.app.downloader.Constants.ERROR_CODE_NOT_FOUND
import ir.vidzy.app.downloader.Constants.ERROR_CODE_UNAUTHORIZED
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@AndroidEntryPoint
class ExoplayerDownloadService : DownloadService(
    1,
    5000,
    "my app",
    R.string.app_name,
    R.string.app_describe
), BaseCustomDataSource.DataSourceListener, DownloadManager.Listener {


    companion object {
        var progressiveLink: String? = ""
        var videoEntity: VideoModel? = null
        var fileSize: Long? = 0
    }

    private lateinit var notificationHelper: DownloadNotificationHelper
    private lateinit var context: Context
    private lateinit var notification: Notification
    private lateinit var notificationBuilder: NotificationCompat.Builder

    private var downloadManager: DownloadManager? = null

    private var currentDownload: Download? = null


    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase

    var video: Video? = null

    override fun onCreate() {
        super.onCreate()
        context = applicationContext
        notificationHelper = DownloadNotificationHelper(this, "4545545")

        notificationBuilder = NotificationManager.getDownloadNotification(
            context, NotificationModel(
                NotificationType.ALERT,
                12,
                1,
                "",
                " در حال دانلود ... ",
                null,
                null,
                123
            )
        )

        notificationBuilder.setOnlyAlertOnce(true)

        notification = notificationBuilder.build()

        Logger.d("onCreate")
    }

    override fun getDownloadManager(): DownloadManager {

        Logger.d("getDownloadManager is called ! ")

        val preferences = VidzyPreferences(
            applicationContext.getSharedPreferences(
                "VidzyPreferences",
                Context.MODE_PRIVATE
            )
        )
        downloadManager =
            DownloadUtil.getDownloadManager(applicationContext, preferences.userToken!!, this)

        downloadManager!!.addListener(this)

        return downloadManager!!
    }

    //If you want to restart the download when it failed, you the can override this method, it uses Jobscheduler.
    override fun getScheduler(): Scheduler? {
        Logger.d("getScheduler")
        return null
    }

    override fun getForegroundNotification(
        downloads: MutableList<Download>,
        notMetRequirements: Int
    ): Notification {

        var ids = ""
        for (download in downloads)
            ids =
                "$ids   \n   ${download.request.id} and percent is : ${download.percentDownloaded} %"

        Logger.d("ids :   $ids")

        var download: Download? = null
        if (downloads.size > 0)
            download = downloads[0]



        download?.let {
            if (it.state == Download.STATE_DOWNLOADING) {

                Logger.d("bytes :  ${it.bytesDownloaded} and size is : ${ExoplayerDownloadService.fileSize} and percent is : ${it.percentDownloaded}")
                notificationBuilder.setProgress(
                    100,
                    (it.percentDownloaded).toInt(),
                    false
                )

                val name = getVideoName(it)
                val entityId = getVideoId(it).toLong()


                notificationBuilder.setContentTitle(name)

                notification = notificationBuilder.build()
                (context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).notify(
                    1,
                    notification
                )

                EventBus.getDefault()
                    .post(EventBusModel(name, it.percentDownloaded.toInt(), entityId))
            }

            //todo : update notification for deleting ...
            if (it.state == Download.STATE_REMOVING) {
            }
        }

        return notification

    }

    private fun getVideoName(download: Download): String {
        return download.request.id.split(" *_* ")[1]
    }

    private fun getVideoId(download: Download): String {
        return download.request.id.split(" *_* ")[0]
    }

    private fun getVideoImage(download: Download): String {
        return download.request.id.split(" *_* ")[2]
    }

    private fun getVideoSize(download: Download): Long {
        return download.request.id.split(" *_* ")[3].toLong()
    }

    private fun getVideoUrl(download: Download): String {
        return download.request.id.split(" *_* ")[4]
    }

    private fun addVideo(video: Video) {
        CoroutineScope(Dispatchers.IO).launch {
            videoRepositoryUseCase.saveVideo(video)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onTimeOut() {
        Logger.d("onTimeOut called ")
    }

    override fun onCancelTimeOut() {
        Logger.d("onCancelTimeOut called ")
    }

    override fun onContinueWithDelay() {
        Logger.d("onContinueWithDelay called ")
    }

    override fun onError(code: Int, message: String?) {

        if (code == ERROR_CODE_UNAUTHORIZED) {
            refreshTokenAndContinueDownloading()
        }
        if (code == ERROR_CODE_NOT_FOUND) {
            currentDownload?.request?.id
            val entityId = getVideoId(currentDownload!!).toLong()
            getDownloadDetail(entityId)
        }
        Logger.d("onError called  , code is :  $code and massage is :   $message")
    }

    override fun onLog(logMessage: String?) {
//        Logger.d("onLog called  , massage is :  $logMessage")
    }

    private fun refreshTokenAndContinueDownloading() {
        CoroutineScope(Dispatchers.IO).launch {
            when (val result = videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    Logger.d("refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                    DownloadUtil.getDataSource()?.dataSource?.setTokenAndContinue(result.data)
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private fun getDownloadDetail(entityId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            when (val result = videoRepositoryUseCase.downloadRequest(
                entityId,
                240
            )) {
                is Result.Success -> {

                    val url = result.data.progressiveLink
                    val videoSize = result.data.size

                    val downloadRequest =
                        DownloadRequest.Builder(
                            "${entityId} *_* ${ExoplayerDownloadService.videoEntity!!.title} *_* ${ExoplayerDownloadService.videoEntity!!.image} *_* $videoSize *_* $url",
                            url.toUri()
                        )

                    sendAddDownload(
                        context,
                        ExoplayerDownloadService::class.java,
                        downloadRequest.build(),
                        false
                    )
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private fun updateDownloadVideoAsDownloaded(entityId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            videoRepositoryUseCase.updateDownloadVideoAsDownloaded(entityId)
        }
    }

    override fun onInitialized(downloadManager: DownloadManager) {
        super.onInitialized(downloadManager)

        Logger.d("onInitialized")

    }

    override fun onDownloadChanged(
        downloadManager: DownloadManager,
        download: Download,
        finalException: Exception?
    ) {
        super.onDownloadChanged(downloadManager, download, finalException)

        Logger.d("onDownloadChanged called , Download state is :  : ${download.state}")
        Logger.d("onDownloadChanged and download is : ${download.percentDownloaded}")

        currentDownload = download

        currentDownload?.let {

            val name = getVideoName(it)
            val postId = getVideoId(it).toLong()
            val image = getVideoImage(it)
            val id = it.request.id
            val size = getVideoSize(it)
            val url = getVideoUrl(it)

            if (download.state == Download.STATE_COMPLETED)
                updateDownloadVideoAsDownloaded(postId)

            if (download.state == Download.STATE_DOWNLOADING)
                addVideo(
                    Video(
                        postId,
                        postId,
                        ProductType.Episode,
                        name,
                        null,
                        0,
                        true,
                        image,
                        true,
                        null,
                        id,
                        false,
                        0, size, url
                    )
                )

        }

    }

    override fun onIdle(downloadManager: DownloadManager) {
        super<Listener>.onIdle(downloadManager)

        Logger.d("onIdle , download key is :  ${downloadManager.currentDownloads}")

    }

    override fun onRequirementsStateChanged(
        downloadManager: DownloadManager,
        requirements: Requirements,
        notMetRequirements: Int
    ) {
        super.onRequirementsStateChanged(downloadManager, requirements, notMetRequirements)
        Logger.d("onRequirementsStateChanged")
    }

    override fun onWaitingForRequirementsChanged(
        downloadManager: DownloadManager,
        waitingForRequirements: Boolean
    ) {
        super.onWaitingForRequirementsChanged(downloadManager, waitingForRequirements)
        Logger.d("onWaitingForRequirementsChanged")
    }

    override fun onDownloadRemoved(downloadManager: DownloadManager, download: Download) {
        Logger.d("onDownloadRemoved is called ! ")

    }

    override fun onDownloadsPausedChanged(
        downloadManager: DownloadManager,
        downloadsPaused: Boolean
    ) {
        if (downloadsPaused) {
            Toast.makeText(this@ExoplayerDownloadService, "paused", Toast.LENGTH_SHORT)
                .show()
        } else {
            Toast.makeText(this@ExoplayerDownloadService, "resumed", Toast.LENGTH_SHORT)
                .show()
        }

    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Logger.d("on Start Command is called ! ")

        return super.onStartCommand(intent, flags, startId)
    }


    override fun onTaskRemoved(rootIntent: Intent) {
        super.onTaskRemoved(rootIntent)

        Logger.d("on Task Removed is called ! ")

    }

}