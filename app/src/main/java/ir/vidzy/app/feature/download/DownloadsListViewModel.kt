package ir.vidzy.app.feature.download

import androidx.annotation.OptIn
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.download.model.DownloadStateUiModel
import ir.vidzy.app.feature.download.model.DownloadVideoItemModel
import ir.vidzy.app.feature.download.model.toDownloadUiModel
import ir.vidzy.app.feature.download.model.toDownloadVideoItemModel
import ir.vidzy.app.feature.download.model.toVideoUiModel
import ir.vidzy.domain.model.ProductType
import ir.vidzy.downloader.domain.usecase.DownloadUpdatesUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.RefreshDownloadsUseCase
import ir.vidzy.downloader.domain.usecase.RemoveDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadsListViewModel @Inject constructor(
    private val refreshDownloadsUseCase: RefreshDownloadsUseCase,
    private val removeDownloadUseCase: RemoveDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val downloadsListUseCase: DownloadsListUseCase,
    private val downloadUpdatesUseCase: DownloadUpdatesUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<DownloadListContract.State, DownloadListContract.Action, DownloadListContract.Effect>(
    DownloadListContract.State()
) {

    override fun onAction(action: DownloadListContract.Action) {
        when (action) {
            is DownloadListContract.Action.GetAllDownloads -> getAllDownloadsVideos()
            is DownloadListContract.Action.RemoveDownloadVideo -> removeDownloadVideo(action.video)
            is DownloadListContract.Action.PauseDownloadVideo -> pauseDownload(action.video)
            is DownloadListContract.Action.ResumeDownloadVideo -> resumeDownload(action.video)
            is DownloadListContract.Action.OpenDownloadedVideo -> handleClickOnStart(action.video)
            is DownloadListContract.Action.HideRemoveDialog -> updateUiState { copy(showRemoveDialog = false) }
            is DownloadListContract.Action.ShowRemoveDialog -> clickOnRemoveDownloadVideo(action.video)
        }
    }

    init {
        observeDownloads()
    }

    private fun getAllDownloadsVideos() {
        viewModelScope.launch { refreshDownloadsUseCase() }
    }

    private fun removeDownloadVideo(video: DownloadVideoItemModel?) {
        video?.let {
            updateUiState { copy(showRemoveDialog = false) }
            sendDownloadRemovedEvent(
                it.title,
                it.type?.name?.lowercase() ?: ProductType.Film.name.lowercase()
            )
            removeDownloadUseCase(it.videoId)
        }
    }

    private fun pauseDownload(video: DownloadVideoItemModel) {
        pauseDownloadUseCase(video.videoId)
    }

    private fun resumeDownload(video: DownloadVideoItemModel) {
        resumeDownloadUseCase(video.videoId, BuildConfig.FLAVOR)
    }

    @OptIn(UnstableApi::class)
    private fun observeDownloads() {
        viewModelScope.launch {
            downloadsListUseCase().collect { downloads ->
                updateUiState {
                    copy(
                        videosList = downloads.map { item -> item.toDownloadVideoItemModel() }
                            .toImmutableList()
                    )
                }
                downloads
                    .firstOrNull {
                        it.toDownloadUiModel().downloadState == DownloadStateUiModel.IS_DOWNLOADING
                    }
                    ?.let {
                        updateUiState { copy(downloadingVideo = it.toDownloadVideoItemModel()) }
                    }
            }
        }

        viewModelScope.launch {
            viewModelScope.launch {
                downloadUpdatesUseCase().collect { download ->
                    val updatedItem = download.toDownloadVideoItemModel()
                    val updatedList =
                        uiState.value.videosList
                            .map { item ->
                                if (item.videoId == updatedItem.videoId) {
                                    item.copy(
                                        percentDownloaded = updatedItem.percentDownloaded,
                                        downloadState = updatedItem.downloadState,
                                        downloadedBytes = updatedItem.downloadedBytes,
                                        size = updatedItem.size,
                                    )
                                } else {
                                    item
                                }
                            }
                            .toImmutableList()
                    updateUiState { copy(videosList = updatedList) }
                }
            }
        }
    }

    private fun handleClickOnStart(videoUiModel: DownloadVideoItemModel) {
        when (videoUiModel.downloadState) {
            DownloadStateUiModel.DOWNLOAD_COMPLETED -> {
                emitSideEffect(DownloadListContract.Effect.NavigateOfflineVideoScreen(videoUiModel.toVideoUiModel()))
            }

            DownloadStateUiModel.IS_DOWNLOADING -> {
                pauseDownload(videoUiModel)
            }

            else -> {
                resumeDownload(videoUiModel)
            }
        }
    }

    private fun clickOnRemoveDownloadVideo(video: DownloadVideoItemModel) {
        if (video.downloadState == DownloadStateUiModel.IS_DOWNLOADING) {
            emitSideEffect(DownloadListContract.Effect.ShowMessage(UiText.StringResource(R.string.activity_download_remove_impossible)))
            return
        }
        updateUiState { copy(showRemoveDialog = true) }
    }

    /** event */
    private fun sendDownloadRemovedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadRemove(
                contentTitle = contentTitle,
                contentType = contentType,
            )
        )
    }

}