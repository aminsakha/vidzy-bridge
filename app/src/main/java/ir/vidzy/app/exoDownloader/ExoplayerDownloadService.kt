package ir.vidzy.app.exoDownloader

import android.app.Activity
import android.app.Notification
import android.content.Context
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.google.android.exoplayer2.offline.Download
import com.google.android.exoplayer2.offline.DownloadManager
import com.google.android.exoplayer2.offline.DownloadService
import com.google.android.exoplayer2.scheduler.Requirements
import com.google.android.exoplayer2.scheduler.Scheduler
import com.google.android.exoplayer2.ui.DownloadNotificationHelper
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.downloader.BaseCustomDataSource
import ir.vidzy.app.downloader.Constants.ERROR_CODE_UNAUTHORIZED
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ExoplayerDownloadService : DownloadService(
    1,
    5000,
    "my app",
    R.string.app_name,
    R.string.app_describe
), BaseCustomDataSource.DataSourceListener {

    private lateinit var notificationHelper: DownloadNotificationHelper
    private lateinit var context: Context
    private lateinit var notification: Notification
    private lateinit var notificationBuilder: NotificationCompat.Builder


    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

/*    val temp: Any
        get() = videoRepositoryUseCase.refreshToken()*/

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
        Logger.d("getDownloadManager")
        val preferences: VidzyPreferences = VidzyPreferences(
            applicationContext.getSharedPreferences(
                "VidzyPreferences",
                Context.MODE_PRIVATE
            )
        )
        val manager =
            DownloadUtil.getDownloadManager(applicationContext, preferences.userToken!!, this)

        //Set the maximum number of parallel downloads

        manager!!.maxParallelDownloads = 1



        manager.addListener(object : DownloadManager.Listener {

            override fun onInitialized(downloadManager: DownloadManager) {
                super.onInitialized(downloadManager)
                Logger.d("onInitialized")


                video = Video(
                    postId = SingleVideoActivity.videoEntity!!.postId,
                    entityId = SingleVideoActivity.videoEntity!!.entityId,
                    type = SingleVideoActivity.videoEntity!!.type,
                    name = SingleVideoActivity.videoEntity!!.title,
                    description = null,
                    price = SingleVideoActivity.videoEntity!!.price,
                    hasSubscription = SingleVideoActivity.videoEntity!!.hasSubscription,
                    thumbnail = SingleVideoActivity.videoEntity!!.image,
                    isFaved = SingleVideoActivity.videoEntity!!.isFaved,
                    videoHash = SingleVideoActivity.videoEntity!!.videoHash,
                    downloadId = "${SingleVideoActivity.videoEntity!!.entityId} *_* ${SingleVideoActivity.videoEntity!!.title}",
                    isDownloaded = false,
                    downloadedBytes = 0,
                    allBytes = SingleVideoActivity.fileSize
                )

            }

            override fun onDownloadChanged(
                downloadManager: DownloadManager,
                download: Download,
                finalException: Exception?
            ) {
                super.onDownloadChanged(downloadManager, download, finalException)
                Logger.d("onDownloadChanged and download is : ${download.bytesDownloaded}")
                Logger.d("onDownloadChanged and download is : ${download.percentDownloaded}")
            }

            override fun onIdle(downloadManager: DownloadManager) {
                super.onIdle(downloadManager)
                Logger.d("onIdle , download key is :  ${downloadManager.currentDownloads}")

                video?.let {
                    updateDownloadVideoAsDownloaded(it)
                }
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
                // Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show()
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
        })
        return manager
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

        val name = downloads[0].request.id.split(" *_* ")[1]


        val download = downloads[0]

        download?.let {
            Logger.d("bytes :  ${it.bytesDownloaded} and size is : ${SingleVideoActivity.fileSize} and percent is : ${it.percentDownloaded}")
            notificationBuilder.setProgress(
                100,
                (it.percentDownloaded).toInt(),
                false
            )


            notificationBuilder.setContentTitle("در حال دانلود $name")

            notification = notificationBuilder.build()
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).notify(
                1,
                notification
            )

        }


        return notification

    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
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
        Logger.d("onError called  , code is :  $code and massage is :   $message")
    }

    override fun onLog(logMessage: String?) {
//        Logger.d("onLog called  , massage is :  $logMessage")
    }

    private fun refreshTokenAndContinueDownloading() {
        scope.launch {
            when (val result = videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    Logger.d("refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                    DownloadUtil.getDataSource()!!.dataSource.setTokenAndContinue(result.data)
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private fun getDownloadDetail() {
        scope.launch {
            when (val result = videoRepositoryUseCase.downloadRequest(
                SingleVideoActivity.videoEntity!!.entityId,
                240
            )) {
                is Result.Success -> {
                    Logger.d("refreshTokenAndContinueDownloading Success , token is :  ${result.data}")
                    result.data.progressiveLink
                }
                is Result.Error -> {
                    Logger.d("refreshTokenAndContinueDownloading failed , message is :  ${result.error}")
                }
            }
        }
    }

    private fun updateDownloadVideoAsDownloaded(video: Video) {
        scope.launch {
            videoRepositoryUseCase.updateDownloadVideoAsDownloaded(video.entityId)
        }
    }
}