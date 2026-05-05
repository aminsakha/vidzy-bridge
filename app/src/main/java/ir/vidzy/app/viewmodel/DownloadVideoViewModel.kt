package ir.vidzy.app.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.downloader.DownloadController
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DownloadVideoViewModel
@Inject
constructor(
    private val downloadController: DownloadController,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val videos: MutableLiveData<List<VideoUiModel>> = MutableLiveData()
    val downloadingVideo: MutableLiveData<Download> = MutableLiveData()

    val isInternetConnected: MutableLiveData<Boolean> = MutableLiveData()
    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    init {
        observeDownloads()
        getAllDownloadsVideos()
    }

    /** firebase events */
    fun getPageConnectionMode(): String {
        return isInternetConnected.value?.let { if (it) "online" else "offline" }
            ?: kotlin.run { "online" }
    }

    /** all downloads */
    fun getAllDownloadsVideos() {
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun removeDownloadVideo(videoModel: VideoUiModel) {
        sendDownloadRemovedEvent(videoModel.title, videoModel.type.name.lowercase())
        downloadController.removeDownload(videoModel.entityId)
    }

    fun pauseDownload(videoModel: VideoUiModel) {
        downloadController.pauseDownload(videoModel.entityId)
    }

    fun resumeDownload(videoModel: VideoUiModel) {
        downloadController.resumeDownload(videoModel.entityId)
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                videos.value = downloads.map { item -> item.toPresentation() }.toMutableList()
                downloads
                    .firstOrNull { it.state == Download.STATE_DOWNLOADING }
                    ?.let { downloadingVideo.value = it }
            }
        }

        viewModelScope.launch {
            downloadController.downloadUpdates.collect { download ->
                downloadingVideo.value = download
            }
        }
    }

    /** event */
    fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.DOWNLOAD))
    }

    private fun sendDownloadRemovedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadRemove(
                contentTitle = contentTitle,
                contentType = contentType,
            )
        )
    }
}
