package ir.vidzy.app.helper

import android.content.Context
import android.util.Log
import com.downloader.*
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.domain.model.DownloadStream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

object DownloadHelper {

    private lateinit var videoRepositoryUseCase: VideoRepositoryUseCase
    private lateinit var downloadHelper: IDownloadHelper

    operator fun invoke(
        videoRepositoryUseCase: VideoRepositoryUseCase,
        downloadHelper: IDownloadHelper
    ): DownloadHelper {
        this.videoRepositoryUseCase = videoRepositoryUseCase
        this.downloadHelper = downloadHelper
        return this
    }


    private var downloadingVideo: Video? = null
    private var downloadId: Int? = null
    private var downloadedByte: Long? = null
    private var allFileBytes: Long? = null

    private var isDownloaderRunning = false


    init {

    }

    fun initializeDownloader(context: Context) {
        // Enabling database for resume support even after the application is killed:
        // Setting timeout globally for the download network requests:


        val config = PRDownloaderConfig.newBuilder()
            .setDatabaseEnabled(true)
            .setReadTimeout(30000)
            .setConnectTimeout(30000)
            .build()
        PRDownloader.initialize(context, config)
    }


    suspend fun downloadResumeVideoFile(
        context: Context,
        video: Video,
        downloadStream: DownloadStream?
    ) {

        if (isDownloaderRunning && Status.RUNNING != PRDownloader.getStatus(downloadId!!))
            return

        downloadingVideo = video

        val dirPath = videoRepositoryUseCase.getRootDirPath()
        val fileName = "${downloadingVideo?.name}.mp4"
        val url = video.downloadLink

        getVideoDownloadingId()?.let {
            downloadId = 5
        }


        downloadId?.let {
            if (Status.RUNNING == PRDownloader.getStatus(it)) {
                PRDownloader.pause(it)
                isDownloaderRunning = false
                return
            }


            if (Status.PAUSED == PRDownloader.getStatus(it)) {
                PRDownloader.resume(it)
                isDownloaderRunning = true
                return
            }
        }

        NotificationManager.showNotification(
            context,
            NotificationModel(
                NotificationType.ALERT,
                12,
                1,
                "",
                "${downloadingVideo?.name} در حال دانلود ... ",
                null,
                null,
                123
            )
        )


        downloadId =
            PRDownloader.download(url, dirPath, fileName)
                .setHeader("_token_", downloadStream?.token)
                .setHeader("Range", "0-${downloadStream?.size}")
                .build()
                .setOnStartOrResumeListener {
                    downloadHelper.onStartOrResumeListener()
                    isDownloaderRunning = true
                }
                .setOnPauseListener {
                    downloadHelper.onPauseListener()
                    downloadedByte?.let {
                        saveDownloadingVideo(false)
                    }
                    isDownloaderRunning = false
                }
                .setOnCancelListener {
                    downloadHelper.onCancelListener()
                    isDownloaderRunning = false
                }
                .setOnProgressListener {
                    downloadedByte = it.currentBytes
                    allFileBytes = it.totalBytes
                    downloadHelper.onProgressListener(it)
                    isDownloaderRunning = true
                }
                .start(object : OnCancelListener, OnDownloadListener {
                    override fun onCancel() {
                        isDownloaderRunning = false
                    }

                    override fun onDownloadComplete() {
                        saveDownloadingVideo(true)
                        isDownloaderRunning = false
                        downloadingVideo = null
                        downloadHelper.onDownloadComplete(context)
                    }

                    override fun onError(error: com.downloader.Error?) {
                        Log.d(
                            "DownloadHelper",
                            "error is : ${error?.serverErrorMessage}"
                        )
                        downloadHelper.onError()
                        isDownloaderRunning = false
                    }

                })
    }

    public fun pauseDownload() {
        downloadId?.let {
            PRDownloader.pause(it)
        }
    }


    private suspend fun getVideoDownloadingId(): String? {
        downloadingVideo.let {
            return videoRepositoryUseCase.getVideoDownloadingId(it!!.entityId)
        }
    }

    private fun saveVideo(video: Video) {
        GlobalScope.launch(Dispatchers.IO) {
            videoRepositoryUseCase.saveVideo(video)
            clearDownloadState()
        }
    }

    fun saveDownloadingVideo(isDownloaded: Boolean = false) {
        downloadingVideo?.let { it ->
            downloadedByte?.let { bytes ->
                saveVideo(
                    Video(
                        it.postId,
                        it.entityId,
                        it.type,
                        it.name,
                        it.description,
                        it.price,
                        it.hasSubscription,
                        it.thumbnail,
                        it.isFaved,
                        it.videoHash,
                        downloadId.toString(),
                        isDownloaded,
                        bytes,
                        allFileBytes,
                        it.downloadLink
                    )
                )
            }
        }
    }

    fun clearDownloadState() {
        downloadingVideo = null
        downloadId = null
    }


}