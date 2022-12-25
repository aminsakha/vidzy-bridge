package ir.vidzy.app.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.downloader.*
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.helper.DownloadHelper
import ir.vidzy.app.helper.IDownloadHelper
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject


@HiltViewModel
class DownloadVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase
) : ViewModel(), IDownloadHelper {

    val videos: MutableLiveData<List<Video>> = MutableLiveData()
    var downloadingVideo: Video? = null
    var downloadId: Int? = null
    var downloadedByte: Long? = null
    var allFileBytes: Long? = null
    var videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()
    var videoIsDownloaded: MutableLiveData<Boolean> = MutableLiveData()
    var downloadPause: MutableLiveData<Boolean> = MutableLiveData()

    var downloadingAdapterPosition: Int? = null

    var downloadingModel: MutableLiveData<Map<String, Int>> = MutableLiveData()


    init {
        videos.value = arrayListOf()
        getDownloadVideos()
        DownloadHelper.invoke(videoRepositoryUseCase, this)
    }

    fun resumeDownloadVideo(context: Context, video: Video) {
        viewModelScope.launch(Dispatchers.IO) {
//            downloadVideoFile(context, video)
            DownloadHelper.downloadResumeVideoFile(context, video, null)
        }

    }

    fun getDownloadVideos() = videoRepositoryUseCase.invoke().onEach {
        videos.value = it
    }.launchIn(viewModelScope)

    private suspend fun downloadVideoFile(context: Context, video: Video) {

        if (downloadingVideo != null)
            return

        downloadingVideo = video

        val dirPath = videoRepositoryUseCase.getRootDirPath()
        val fileName = "${downloadingVideo?.name}.mp4"
        val url =
            if (!BuildConfig.DEBUG)
                "https://podspace.pod.ir/api/files/${downloadingVideo?.videoHash}"
            else "https://sandbox.podspace.ir:8443/api/files/${downloadingVideo?.videoHash}"

        getVideoDownloadingId()?.let {
            downloadId = 2
        }


        downloadId?.let {
            if (Status.RUNNING == PRDownloader.getStatus(it)) {
                PRDownloader.pause(it)
                return
            }


            if (Status.PAUSED == PRDownloader.getStatus(it)) {
                PRDownloader.resume(it)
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

        downloadId = PRDownloader.download(url, dirPath, fileName)
            .build()
            .setOnStartOrResumeListener {
                videoIsDownloading.value = true
            }
            .setOnPauseListener {
                videoIsDownloading.value = false

            }
            .setOnCancelListener {
                videoIsDownloading.value = false
            }
            .setOnProgressListener {
                downloadedByte = it.currentBytes
                allFileBytes = it.totalBytes
                val progressPercent: Long = it.currentBytes * 100 / it.totalBytes
                val downloadingMap = HashMap<String, Int>()
                downloadingAdapterPosition?.let {
                    downloadingMap.set("position", it)
                    downloadingMap.set("downloadedPercent", progressPercent.toInt())
                }
                Log.d("PRDownloader", "setOnProgressListener   is :   $progressPercent")
                downloadingModel.value = downloadingMap
                NotificationManager.updateNotificationProgressBar(
                    progressPercent.toInt(),
                    allFileBytes!!, downloadedByte!!
                )
            }
            .start(object : OnCancelListener, OnDownloadListener {
                override fun onCancel() {

                }

                override fun onDownloadComplete() {
                    videoIsDownloading.value = false
                    videoIsDownloaded.value = true

                    NotificationManager.cancelNotification()
                    NotificationManager.showNotification(
                        context,
                        NotificationModel(
                            NotificationType.ALERT,
                            12,
                            1,
                            "",
                            context.getString(R.string.single_video_is_downloaded),
                            null,
                            null,
                            123
                        )
                    )

                    downloadingVideo?.let { video ->
                        saveVideo(
                            Video(
                                video.postId,
                                video.entityId,
                                video.type,
                                video.name,
                                video.description,
                                video.price,
                                video.hasSubscription,
                                video.thumbnail,
                                video.isFaved,
                                video.videoHash,
                                video.downloadId,
                                true,
                                downloadedByte,
                                allFileBytes,
                                video.downloadLink
                            )
                        )
                    }
                }

                override fun onError(error: com.downloader.Error?) {
                    videoIsDownloading.value = false
                }

            })
    }

    private suspend fun getVideoDownloadingId(): String? {
        downloadingVideo.let {
            return videoRepositoryUseCase.getVideoDownloadingId(it!!.entityId)
        }
    }


    private fun handleConnectionError() {

    }

    private fun stopLoading() {

    }

    private fun startLoading() {

    }

    fun setDownloadingAdapterPosition(downloadingAdapterPosition: Int) {
        this.downloadingAdapterPosition = downloadingAdapterPosition
    }

    override fun onCleared() {
        DownloadHelper.pauseDownload()
        DownloadHelper.saveDownloadingVideo()
//        DownloadHelper.clearDownloadState()

        super.onCleared()
    }

    private fun saveVideo(video: Video) {
        GlobalScope.launch(Dispatchers.IO) {
            videoRepositoryUseCase.saveVideo(video)
        }
    }

    fun removeVideo(video: Video) {
        viewModelScope.launch {
            val result = videoRepositoryUseCase.removeVideo(video)
        }
    }

    override fun onStartOrResumeListener() {
        Log.d("DownloadHelper", "onStartOrResumeListener: ")
    }

    override fun onPauseListener() {
        Log.d("DownloadHelper", "onPauseListener: ")
        downloadPause.value = true
    }

    override fun onCancelListener() {
        Log.d("DownloadHelper", "onCancelListener: ")
    }

    override fun onProgressListener(progress: Progress) {
        val progressPercent: Long = progress.currentBytes * 100 / progress.totalBytes

        Log.d("DownloadHelper", "onProgressListener  : $progressPercent")

        val downloadingMap = HashMap<String, Int>()
        downloadingAdapterPosition?.let {
            downloadingMap.set("position", it)
            downloadingMap.set("downloadedPercent", progressPercent.toInt())
        }
        downloadingModel.value = downloadingMap
        NotificationManager.updateNotificationProgressBar(
            progressPercent.toInt(),
            progress.totalBytes!!,
            progress.currentBytes!!
        )
    }

    override fun onDownloadComplete(context: Context) {
        Log.d("DownloadHelper", "onDownloadComplete: ")
    }

    override fun onError() {
        Log.d("DownloadHelper", "onError: ")
    }

}