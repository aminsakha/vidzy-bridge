package ir.vidzy.app.feature.videoslist

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.videoslist.model.VideoListType
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.video.VideosListUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideosListViewModel @Inject constructor(
    private val videosListUseCase: VideosListUseCase
) : MviViewModel<VideosListContract.State, VideosListContract.Action, VideosListContract.Effect>(
    VideosListContract.State()
) {
    override fun onAction(action: VideosListContract.Action) {
        when (action) {
            is VideosListContract.Action.OnLaunch -> onLaunch(
                type = action.type,
                name = action.name,
                id = action.id,
                tags = action.tags
            )
        }
    }

    private fun onLaunch(type: VideoListType, name: String, id: Long, tags: List<String>) {
        updateUiState {
            copy(
                screenType = type,
                name = name,
                id = id,
                tags = tags
            )
        }
        getVideoList()
    }

    private fun getVideoList() {
        viewModelScope.launch {
            when (
                val result = videosListUseCase(
                    name = uiState.value.name,
                    id = uiState.value.id,
                    tags = uiState.value.tags,
                    type = uiState.value.screenType.value,
                    page = uiState.value.pageNumber
                )
            ) {
                is Result.Success -> {

                }

                is Result.Error -> {

                }
            }
        }
    }

}