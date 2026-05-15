package ir.vidzy.tv.download

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.download.IDownloadUpdatesUseCase
import ir.vidzy.domain.usecase.download.IDownloadsListUseCase
import ir.vidzy.domain.usecase.download.IPauseDownloadUseCase
import ir.vidzy.domain.usecase.download.IRemoveDownloadUseCase
import ir.vidzy.domain.usecase.download.IResumeDownloadUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.download.component.model.DownloadVideoItemModel
import ir.vidzy.tv.download.component.model.toDownloadVideoItemModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadListViewModel
@Inject
constructor(
    private val downloadsListUseCase: IDownloadsListUseCase,
    private val removeDownloadUseCase: IRemoveDownloadUseCase,
    private val pauseDownloadUseCase: IPauseDownloadUseCase,
    private val resumeDownloadUseCase: IResumeDownloadUseCase,
    private val downloadUpdatesUseCase: IDownloadUpdatesUseCase,
) : BaseViewModel<DownloadListViewModel.State, DownloadListViewModel.Event>(State()) {

    data class State(
        val downloadList: ImmutableList<DownloadVideoItemModel> = persistentListOf(),
        val loading: Boolean = false,
    )

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event

        data class NavigateToSerialDetailScreen(val id: Long) : Event

        data class NavigateToMoviesDetailScreen(val id: Long) : Event

        data class NavigateToSeasonDetailScreen(val id: Long) : Event
    }

    fun onLaunched() {
        getAllDownloadsVideos()
    }

    fun navigateToSingleScreen(id: Long, type: ProductType) {
        when (type) {
            ProductType.Serial -> sendEvent(Event.NavigateToSerialDetailScreen(id))
            ProductType.Season -> sendEvent(Event.NavigateToSeasonDetailScreen(id))
            else -> sendEvent(Event.NavigateToMoviesDetailScreen(id))
        }
    }

    fun getAllDownloadsVideos() {
        viewModelScope.launch {
            setState { copy(loading = true) }
            downloadsListUseCase().collect { downloads ->
                setState {
                    copy(
                        loading = false,
                        downloadList = downloads
                            .map { it.toDownloadVideoItemModel() }
                            .toImmutableList()
                    )
                }
            }
        }

        viewModelScope.launch {
            downloadUpdatesUseCase().collect { download ->
                val updatedItem = download.toDownloadVideoItemModel()
                val updatedList =
                    uiState.value.downloadList.map { item ->

                        if (item.videoId == updatedItem.videoId) {
                            item.copy(
                                percentDownloaded = updatedItem.percentDownloaded,
                                downloadState = updatedItem.downloadState,
                                downloadedBytes = updatedItem.downloadedBytes,
                                size = updatedItem.size
                            )
                        } else {
                            item
                        }

                    }.toImmutableList()
                setState {
                    copy(
                        downloadList = updatedList
                    )
                }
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
        resumeDownloadUseCase(entityId)
    }
}
