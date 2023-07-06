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
import ir.vidzy.app.util.extension.getDownloadedBytes
import ir.vidzy.app.util.extension.getFilesDirFilesPath
import ir.vidzy.app.util.extension.writeBytesToFile
import ir.vidzy.data.util.DownloadConstants
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.DownloadRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject


@AndroidEntryPoint
class DownloadForegroundService : Service() {

    var downloadingVideo: Video? = null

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

                    downloadingVideo = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video

                    //first initialization
                    var offset = 0
                    var range = 0
                    var downloadedArraySize =
                        applicationContext.getDownloadedBytes(downloadingVideo!!.videoHash!!)

                    if (downloadingVideo!!.size!!.minus(downloadedArraySize) > ir.vidzy.app.util.downloader.DownloadConstants.DOWNLOAD_RANGE) {
                        offset = downloadedArraySize.toInt()
                        range = DownloadConstants.DOWNLOAD_RANGE
                    } else {
                        offset = downloadedArraySize.toInt()
                        range = downloadingVideo!!.size!!.minus(downloadedArraySize).toInt()
                    }

                    downloadJob?.cancel()
                    downloadJob = downloadRepositoryUseCase.performDownloadVideo(
                        downloadingVideo!!, offset, range
                    ).flowOn(Dispatchers.IO).onStart {
                        Logger.d("vidzyDownload", "flow is started  ................... ")
                    }.onEach { downloadVideoResult ->
                        when (downloadVideoResult) {
                            is Result.Success -> {

                                val videoResult = downloadVideoResult.data
                                val video = videoResult.video
                                Logger.d(
                                    "vidzyDownloadd",
                                    "flowwwwww , name is : ${video.name} , isNextVideoIs : ${videoResult.isNextVideo} , downloadedArray is : ${videoResult.downloadedArray.size}"
                                )
                                if (videoResult.downloadedArray.isNotEmpty()) {
                                    try {
                                        applicationContext.writeBytesToFile(
                                            "${applicationContext.getFilesDirFilesPath()}/${video.videoHash}",
                                            videoResult.downloadedArray
                                        )
                                        Logger.d(
                                            "vidzyDownload",
                                            "flowwwwww ,  writeBytesToFile successful"
                                        )
                                    } catch (e: Exception) {
                                        Logger.d(
                                            "vidzyDownload",
                                            "writeBytesToFile failed , exception is : ${e.message}"
                                        )
                                    }
                                }

                                if (videoResult.isNextVideo) {
                                    val downloadIntent =
                                        Intent(
                                            applicationContext,
                                            DownloadForegroundService::class.java
                                        )
                                    val command = DOWNLOAD_COMMAND_START
                                    downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)
                                    downloadIntent.putExtra(DOWNLOAD_VIDEO_MODEL_KEY, video)
                                    startForegroundService(downloadIntent)
                                } else {
                                    val downloadedPercent = (video.downloadedBytes!!.toFloat()
                                        .div(video.size!!) * 100).toInt()
                                    updateNotificationManager(video, downloadedPercent)
                                }
                            }

                            is Result.Error -> {
                                Logger.d("vidzyDownload", "error  is ...................")
                                downloadingVideo?.let { video->
                                    EventBus.getDefault()
                                        .post(EventBusVideoModel(video.entityId, true))
                                }
                                stopDownloadService()
                            }
                        }
                    }.onCompletion {
                        Logger.d("vidzyDownload", "flow is onCompletion  ................... ")
                    }.launchIn(CoroutineScope(Dispatchers.IO))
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
                    .setContentTitle(getString(R.string.foreground_is_downloading))
                    .setPriority(PRIORITY_MIN)
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .build()

                startForeground(1, downloadNotification)

            } else if (command == DOWNLOAD_COMMAND_PAUSE) {

                CoroutineScope(Dispatchers.IO).launch {
                    val video = it.getSerializableExtra(DOWNLOAD_VIDEO_MODEL_KEY) as Video
                    if (downloadingVideo != null && video.entityId == downloadingVideo!!.entityId) {
                        downloadRepositoryUseCase.updateAsPausedVideo(video)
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
                            downloadingVideo = it
                            downloadIntent.putExtra(DOWNLOAD_COMMAND_KEY, command)
                            downloadIntent.putExtra(DOWNLOAD_VIDEO_MODEL_KEY, it)
                            startForegroundService(downloadIntent)
                        } ?: kotlin.run {
                            stopDownloadService()
                        }
                    } else
                        downloadRepositoryUseCase.updateAsPausedVideo(video)
                }
            }
        }

        return START_NOT_STICKY
    }

    private fun updateNotificationManager(video: Video, downloadedPercent: Int) {
        ir.vidzy.app.notification.NotificationManager.updateDownloadNotificationProgressBar(
            downloadedPercent,
            video.size!!,
            downloadedPercent * video.size!! / 100,
            video.name
        )

        EventBus.getDefault()
            .post(EventBusDownloadModel(video.name, downloadedPercent, video.entityId))

        EventBus.getDefault()
            .post(EventBusVideoModel(video.entityId, false))
    }

    override fun onBind(intent: Intent?): IBinder? {
        Logger.d("vidzyDownload", "onBind is called ")
        return null
    }

    private fun stopDownloadService() {
        CoroutineScope(Dispatchers.IO).launch {
            downloadJob?.cancel()
        }.also {
            stopForeground(true)
            stopSelf()
        }
    }

    private fun publishDownloadEvent(entityId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            when (downloadRepositoryUseCase.publishDownloadEvent(entityId)) {
                is Result.Success -> {
                    stopDownloadService()
                }

                else -> {
                    stopDownloadService()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d("vidzyDownload", "onDestroy is called ")
    }


}