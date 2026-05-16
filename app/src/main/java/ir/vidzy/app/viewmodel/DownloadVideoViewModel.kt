package ir.vidzy.app.viewmodel

import androidx.annotation.OptIn
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.model.DownloadState
import ir.vidzy.domain.usecase.download.IDownloadUpdatesUseCase
import ir.vidzy.domain.usecase.download.IDownloadsListUseCase
import ir.vidzy.domain.usecase.download.IPauseDownloadUseCase
import ir.vidzy.domain.usecase.download.IRefreshDownloadsUseCase
import ir.vidzy.domain.usecase.download.IRemoveDownloadUseCase
import ir.vidzy.domain.usecase.download.IResumeDownloadUseCase
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DownloadVideoViewModel
@Inject
constructor(
    private val refreshDownloadsUseCase: IRefreshDownloadsUseCase,
    private val removeDownloadUseCase: IRemoveDownloadUseCase,
    private val pauseDownloadUseCase: IPauseDownloadUseCase,
    private val resumeDownloadUseCase: IResumeDownloadUseCase,
    private val downloadsListUseCase: IDownloadsListUseCase,
    private val downloadUpdatesUseCase: IDownloadUpdatesUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val videos: MutableLiveData<List<VideoUiModel>> = MutableLiveData()
    val downloadingVideo: MutableLiveData<VideoUiModel> = MutableLiveData()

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
        viewModelScope.launch { refreshDownloadsUseCase() }
    }

    fun removeDownloadVideo(videoModel: VideoUiModel) {
        sendDownloadRemovedEvent(videoModel.title, videoModel.type.name.lowercase())
        removeDownloadUseCase(videoModel.entityId)
    }

    fun pauseDownload(videoModel: VideoUiModel) {
        pauseDownloadUseCase(videoModel.entityId)
    }

    fun resumeDownload(videoModel: VideoUiModel) {
        resumeDownloadUseCase(videoModel.entityId)
    }

    @OptIn(UnstableApi::class)
    private fun observeDownloads() {
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                videos.value = downloads.map { item -> item.toPresentation() }.toMutableList()
                downloads
                    .firstOrNull { it.download?.downloadState == DownloadState.IS_DOWNLOADING }
                    ?.let { downloadingVideo.value = it.toPresentation() }
            }
        }

        viewModelScope.launch {
            downloadUpdatesUseCase().collect { download ->
                downloadingVideo.value = download.toPresentation()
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
