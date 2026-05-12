package ir.vidzy.tv.download

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.download.IDownloadsListUseCase
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@HiltViewModel
class DownloadListViewModel
@Inject
constructor(private val downloadsListUseCase: IDownloadsListUseCase) :
    BaseViewModel<DownloadListViewModel.State, DownloadListViewModel.Event>(State()) {

    data class State(
        val downloadList: ImmutableList<VideoItemModel> = persistentListOf(),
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
                        downloadList =
                            downloads.map { item -> item.toVideoItemModel() }.toImmutableList()
                    )
                }
            }
            setState { copy(loading = false) }
        }
    }
}
