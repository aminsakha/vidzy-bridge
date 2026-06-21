package ir.vidzy.tv.download

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.downloader.domain.usecase.DownloadUpdatesUseCase
import ir.vidzy.downloader.domain.usecase.DownloadsListUseCase
import ir.vidzy.downloader.domain.usecase.PauseDownloadUseCase
import ir.vidzy.downloader.domain.usecase.RemoveDownloadUseCase
import ir.vidzy.downloader.domain.usecase.ResumeDownloadUseCase
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import ir.vidzy.tv.download.component.model.toDownloadVideoItemModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@HiltViewModel
class DownloadListViewModel
@Inject
constructor(
    private val downloadsListUseCase: DownloadsListUseCase,
    private val removeDownloadUseCase: RemoveDownloadUseCase,
    private val pauseDownloadUseCase: PauseDownloadUseCase,
    private val resumeDownloadUseCase: ResumeDownloadUseCase,
    private val downloadUpdatesUseCase: DownloadUpdatesUseCase,
) : BaseViewModel<DownloadListViewModel.State, DownloadListViewModel.Event>(State()) {

    data class State(
        val downloadList: ImmutableList<DownloadVideoItemModel> = persistentListOf(),
        val loading: Boolean = false,
    )

    sealed interface Event {
        data class Toast(val message: VidzyToastModel) : Event

        data class NavigateOfflineVideoScreen(val id: Long, val video: DownloadVideoItemModel) :
            Event
    }

    fun onLaunched() {
        getAllDownloadsVideos()
    }

    fun navigateToSingleScreen(id: Long, video: DownloadVideoItemModel) {
        sendEvent(Event.NavigateOfflineVideoScreen(id, video))
    }

    fun getAllDownloadsVideos() {
        viewModelScope.launch {
            setState { copy(loading = true) }
            downloadsListUseCase().collect { downloads ->
                setState {
                    copy(
                        loading = false,
                        downloadList =
                            downloads.map { it.toDownloadVideoItemModel() }.toImmutableList(),
                    )
                }
            }
        }

        viewModelScope.launch {
            downloadUpdatesUseCase().collect { download ->
                val updatedItem = download.toDownloadVideoItemModel()
                val updatedList =
                    uiState.value.downloadList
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
                setState { copy(downloadList = updatedList) }
            }
        }
    }

    fun removeDownloadVideo(entityId: Long) {
        removeDownloadUseCase(entityId)
    }

    fun pauseDownload(entityId: Long) {
        pauseDownloadUseCase(entityId)
    }

    fun resumeDownload(entityId: Long) {
        resumeDownloadUseCase(entityId, BuildConfig.FLAVOR)
    }
}
