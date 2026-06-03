package ir.vidzy.app.viewmodel

import androidx.annotation.OptIn
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.model.DownloadStateUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toDownloadUiModel
import ir.vidzy.app.model.toVideoUiModel
import ir.vidzy.downloader.domain.usecase.DownloadUpdatesUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.RefreshDownloadsUseCase
import ir.vidzy.downloader.domain.usecase.RemoveDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class DownloadVideoViewModel
@Inject
constructor(
    private val refreshDownloadsUseCase: RefreshDownloadsUseCase,
    private val removeDownloadUseCase: RemoveDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val downloadsListUseCase: DownloadsListUseCase,
    private val downloadUpdatesUseCase: DownloadUpdatesUseCase,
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
        resumeDownloadUseCase(videoModel.entityId, BuildConfig.FLAVOR)
    }

    @OptIn(UnstableApi::class)
    private fun observeDownloads() {
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                videos.value = downloads.map { item -> item.toVideoUiModel() }.toMutableList()
                downloads
                    .firstOrNull {
                        it.toDownloadUiModel().downloadState == DownloadStateUiModel.IS_DOWNLOADING
                    }
                    ?.let { downloadingVideo.value = it.toVideoUiModel() }
            }
        }

        viewModelScope.launch {
            downloadUpdatesUseCase().collect { download ->
                downloadingVideo.value = download.toVideoUiModel()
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
