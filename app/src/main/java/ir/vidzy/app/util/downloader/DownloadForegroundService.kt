package ir.vidzy.app.util.downloader

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.PRIORITY_MIN
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_KEY
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_PAUSE
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_RESUME
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_COMMAND_START
import ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_VIDEO_MODEL_KEY
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.DownloadRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import ir.vidzy.domain.util.DownloadListener
import kotlinx.coroutines.*
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject


@AndroidEntryPoint
class DownloadForegroundService : Service(), DownloadListener {

    var downloadingVideo: Video? = null

    lateinit var downloadListener: DownloadListener
    lateinit var notificationBuilder: NotificationCompat.Builder
    lateinit var downloadNotification: Notification

    var downloadJob: Job? = null

    @Inject
    lateinit var downloadRepositoryUseCase: DownloadRepositoryUseCase

    @Inject
    lateinit var videoRepositoryUseCase: VideoRepositoryUseCase


    override fun onCreate() {
        super.onCreate()
        Logger.d("vidzyDownload", "onCreate is called ")

        downloadListener = this
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        Logger.d(
            "vidzyDownload",
            "onStartCommand is called  , command is :  ${intent?.getStringExtra(DOWNLOAD_COMMAND_KEY)}"
        )

        intent?.let {

            val command = it.getStringExtra(DOWNLOAD_COMMAND_KEY)

            if (command == DOWNLOAD_COMMAND_START || command == DOWNLOAD_COMMAND_RESUME) {

                if (downloadJob == null || (downloadJob != null && !downloadJob!!.isActive)) {
                    downloadJob = CoroutineScope(Dispatchers.IO).launch() {
                        when (val response =
                            downloadRepositoryUseCase.performDownloadVideo(
                                downloadingVideo!!,
                                this@DownloadForegroundService
                            )) {
                            is Result.Success -> {
                                val video = response.data
                                val command = DOWNLOAD_COMMAND_START

                                Logger.d(
                                    "vidzyDownload",
                                    "Next Video command is :   $command and its name is"
                                )

                                val downloadIntent =
                                    Intent(
                                        applicationContext,
                                        DownloadForegroundService::class.java
                                    )
                                downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)
                                downloadIntent.putExtra(DOWNLOAD_VIDEO_MODEL_KEY, video)
                                startForegroundService(downloadIntent)
                            }
                            is Result.Error -> {
                                when (response.error) {
                                    is ir.vidzy.domain.base.Error.FinishDownload -> {
                                        stopDownloadService()
                                    }
                                }
                            }
                        }

                    }
                } else {
                    // update as is downloading
                    CoroutineScope(Dispatchers.IO).launch {
                        downloadRepositoryUseCase.updateAsIsDownloadingVideo(
                            it.getSerializableExtra(
                                DOWNLOAD_VIDEO_MODEL_KEY
                            ) as Video
                        )
                    }
                    return@let
                }

                downloadingVideo = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video

                notificationBuilder =
                    ir.vidzy.app.notification.NotificationManager.getDownloadNotification(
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
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("در حال دانلود ...")
                    .setPriority(PRIORITY_MIN)
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .build()

                startForeground(1, downloadNotification)

            } else if (command == DOWNLOAD_COMMAND_PAUSE) {

                CoroutineScope(Dispatchers.IO).launch {
                    val video = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video
                    if (downloadingVideo != null && video.entityId == downloadingVideo!!.entityId) {
                        updateAsPausedVideo(video)
                        downloadJob?.cancelChildren()
                        downloadJob?.cancel()
                        downloadRepositoryUseCase.getNextDownloadingVideo()?.let {
                            val command = DOWNLOAD_COMMAND_START

                            Logger.d(
                                "vidzyDownload",
                                "Next Video command is :   $command and its name is"
                            )

                            val downloadIntent =
                                Intent(
                                    applicationContext,
                                    DownloadForegroundService::class.java
                                )
                            downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)
                            downloadIntent.putExtra(DOWNLOAD_VIDEO_MODEL_KEY, it)
                            startForegroundService(downloadIntent)
                        } ?: kotlin.run {
                            stopDownloadService()
                        }
                    } else
                        updateAsPausedVideo(video)
                }
            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("vidzyDownload", "onBind is called ")
        return null
    }

    private fun stopDownloadService() {
        stopForeground(true)
        stopSelf()
    }

    override fun onProgress(video: Video, downloadedPercent: Int) {
        Logger.d(
            "vidzyDownload",
            "onProgress , video model is :   ${video.name} and downloadPercent is :   $downloadedPercent"
        )

        ir.vidzy.app.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            video.size!!,
            downloadedPercent * video.size!! / 100,
            video.name
        )

        EventBus.getDefault()
            .post(EventBusModel(video.name, downloadedPercent, video.entityId))
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d("vidzyDownload", "onDestroy is called ")
    }

    private fun updateAsPausedVideo(video: Video) {
        CoroutineScope(Dispatchers.IO).launch {
            downloadRepositoryUseCase.updateAsPausedVideo(video)
        }
    }

}