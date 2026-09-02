package ir.vidzy.tv.moviesList

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.domain.usecase.video.GetVideoListByTagPagingUseCase
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.viewModel.BaseViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class MoviesListByTagViewModel
@Inject
constructor(private val getVideoListByTagPagingUseCase: GetVideoListByTagPagingUseCase) :
    BaseViewModel<MoviesListByTagViewModel.State, MoviesListByTagViewModel.Event>(State()) {

    data class State(
        val videoListByTag: MutableStateFlow<PagingData<VideoItemModel>> =
            MutableStateFlow(PagingData.empty()),
        val tags: ImmutableList<String> = persistentListOf(),
    )

    sealed interface Event

    fun setTagList(tags: List<String>) {
        setState { copy(tags = tags.toImmutableList()) }
        getAllSerials()
    }

    private fun getAllSerials() {
        viewModelScope.launch {
            getVideoListByTagPagingUseCase(tags = currentState.tags)
                .cachedIn(viewModelScope)
                .collectLatest { pagingData ->
                    setState {
                        copy(
                            videoListByTag =
                                MutableStateFlow(pagingData.map { it.toVideoItemModel() })
                        )
                    }
                }
        }
    }
}
