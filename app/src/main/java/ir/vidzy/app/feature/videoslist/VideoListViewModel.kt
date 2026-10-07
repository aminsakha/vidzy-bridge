package ir.vidzy.app.feature.videoslist

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.feature.videoslist.VideoListContract.Effect.NavigateToBack
import ir.vidzy.app.feature.videoslist.VideoListContract.Effect.NavigateToLogin
import ir.vidzy.app.feature.videoslist.VideoListContract.Effect.NavigateToSeason
import ir.vidzy.app.feature.videoslist.VideoListContract.Effect.NavigateToSerial
import ir.vidzy.app.feature.videoslist.VideoListContract.Effect.NavigateToSingleVideo
import ir.vidzy.app.feature.videoslist.model.VideoListType
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.video.VideoListUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoListViewModel @Inject constructor(
    private val videoListUseCase: VideoListUseCase,
    private val sendEventUseCase: ISendEventUseCase
) : MviViewModel<VideoListContract.State, VideoListContract.Action, VideoListContract.Effect>(
    VideoListContract.State()
) {
    override fun onAction(action: VideoListContract.Action) {
        when (action) {
            is VideoListContract.Action.OnLaunch -> onLaunch(
                type = action.type,
                name = action.name,
                id = action.id,
                tags = action.tags
            )

            VideoListContract.Action.DismissDialogs -> hideDialogs()
            VideoListContract.Action.OnBackClicked ->
                emitSideEffect(NavigateToBack)

            is VideoListContract.Action.OnItemClicked -> {
                when {
                    action.video.isVideo() -> {
                        sendVideoDetailViewEvent(
                            action.video.title,
                            action.video.type.name.lowercase(),
                        )
                        emitSideEffect(NavigateToSingleVideo(action.video))
                    }

                    action.video.isSeason() -> {
                        emitSideEffect(NavigateToSeason(action.video))
                    }

                    action.video.isSerial() -> {
                        sendContentSeasonViewEvent(action.video.title)
                        emitSideEffect(NavigateToSerial(action.video.entityId))
                    }
                }
            }

            VideoListContract.Action.OnPaginate -> getVideoList()
            VideoListContract.Action.OnRetry -> getVideoList()
            VideoListContract.Action.OnLoginClicked -> emitSideEffect(NavigateToLogin)
        }
    }

    private fun hideDialogs() {
        updateUiState {
            copy(
                showLoginDialog = false,
                showNoInternet = false,
                showServerError = false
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
        if (uiState.value.isLoading || !uiState.value.hasMoreVideos) return

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (
                val result = videoListUseCase(
                    name = uiState.value.name,
                    id = uiState.value.id,
                    tags = uiState.value.tags,
                    type = uiState.value.screenType.value,
                    page = uiState.value.pageNumber
                )
            ) {
                is Result.Success -> {
                    updateUiState {
                        copy(
                            videoList = (videoList + result.data.map { it.toPresentation() }).toImmutableList(),
                            hasMoreVideos = !isSeasonType && result.data.isNotEmpty(),
                            isEmptyList = videoList.isEmpty() && result.data.isEmpty(),
                            pageNumber = pageNumber + 1
                        )
                    }
                }

                is Result.Error -> handleNoVideos(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun handleNoVideos(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired) {
            updateUiState { copy(showLoginDialog = true) }
            return
        }

        if (uiState.value.pageNumber != 1) {
            emitSideEffect(VideoListContract.Effect.ShowError(error.toUiText()))
            updateUiState { copy(hasMoreVideos = false) }
            return
        }

        when (error) {
            is Error.Internet -> updateUiState { copy(showNoInternet = false) }
            is Error.EmptyResult -> updateUiState { copy(isEmptyList = false) }
            else -> updateUiState { copy(showServerError = false) }
        }
    }

    /** Firebase Events */
    fun sendContentSeasonViewEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.ContentSeasonView(
                contentTitle = contentTitle,
                sourceScreen = SourceScreens.EPISODE_LIST,
            )
        )
    }

    fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = SourceScreens.EPISODE_LIST,
            )
        )
    }
}