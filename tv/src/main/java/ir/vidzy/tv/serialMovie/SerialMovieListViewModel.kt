package ir.vidzy.tv.serialMovie

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.SerialRepositoryUseCase
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.model.SerialModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SerialMovieListViewModel @Inject constructor(
    private val serialRepositoryUseCase: SerialRepositoryUseCase
) : BaseViewModel<SerialMovieListViewModel.State, SerialMovieListViewModel.Event>(State()) {

    data class State(
        val serials: MutableStateFlow<PagingData<SerialModel>> = MutableStateFlow(PagingData.empty()),
        val focusedItem: VideoItemModel? = null,
    )

    sealed interface Event

    fun setFocusedItem(data: VideoItemModel) {
        setState { copy(focusedItem = data) }
    }

    init {
        getAllSerials()
    }

    fun getAllSerials() {

        viewModelScope.launch {
            serialRepositoryUseCase.getAllSerialsPaging()
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(
                            serials = MutableStateFlow(pagingData.map { it.toPresentation() })
                        )
                    }
                }
        }
    }
}