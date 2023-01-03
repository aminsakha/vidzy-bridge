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

//        DownloadHelper.invoke(videoRepositoryUseCase, this)
    }

    fun resumeDownloadVideo(context: Context, video: Video) {
        viewModelScope.launch(Dispatchers.IO) {
//            downloadVideoFile(context, video)
            DownloadHelper.downloadResumeVideoFile(context, video, null)
        }

    }

    private fun getDownloadVideos() = videoRepositoryUseCase.invoke().onEach {
        videos.value = it
    }.launchIn(viewModelScope)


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