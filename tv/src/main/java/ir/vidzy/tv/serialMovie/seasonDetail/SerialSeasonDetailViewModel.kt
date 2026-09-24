package ir.vidzy.tv.serialMovie.seasonDetail

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.components.toast.VidzyToastState
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.serial.GetSeasonsOfSerialWithEpisodesUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.tv.common.component.model.VideoItemModel
import ir.vidzy.tv.common.component.model.toVideoItemModel
import ir.vidzy.tv.common.component.toast.VidzyToastModel
import ir.vidzy.tv.common.ext.onData
import ir.vidzy.tv.common.ext.onError
import ir.vidzy.tv.common.model.ActivityInfoModel
import ir.vidzy.tv.common.model.FilmDetailModel
import ir.vidzy.tv.common.model.VideoModel
import ir.vidzy.tv.common.model.toFilmDetailModel
import ir.vidzy.tv.common.model.toPresentation
import ir.vidzy.tv.common.viewModel.BaseViewModel
import ir.vidzy.tv.common.viewModel.UiState
import ir.vidzy.tv.common.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject

@HiltViewModel
class SerialSeasonDetailViewModel
@Inject
constructor(
    private val getSeasonsOfSerialWithEpisodesUseCase: GetSeasonsOfSerialWithEpisodesUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val getVideoUseCase: GetVideoUseCase,
) : BaseViewModel<SerialSeasonDetailViewModel.State, SerialSeasonDetailViewModel.Event>(State()) {

    data class State(
        val serial: VideoModel? = null,
        val detail: FilmDetailModel? = null,
        val detailState: UiState<Video> = UiState.NotLoaded,
        val seasons: ImmutableList<VideoItemModel> = persistentListOf(),
        val seasonsState: UiState<List<Season>> = UiState.NotLoaded,
        val serialId: Long? = null,
        val activityInfoModel: ActivityInfoModel? = null,
        var pageNumber: Int = 1,
        val isActivityInfoLoading: Boolean = false,
        val isServerError: Boolean = false,
        val isInternetError: Boolean = false,
        val isNoData: Boolean = false,
    ) {
        val isLoading = seasonsState.isLoading || detailState.isLoading
        val seasonCover =
            if (serial?.desktopCover.isNullOrBlank()) serial?.image else serial.desktopCover
    }

    fun clearErrorState() {
        setState { copy(isServerError = false, isInternetError = false, isNoData = false) }
    }

    sealed interface Event {
        data object NotLoggedIn : Event

        data class Toast(val message: VidzyToastModel) : Event
    }

    fun setSerialIdAndLoadSeasons(serialId: Long) {
        setState { copy(serialId = serialId) }
        onLaunch()
    }

    fun onLaunch() {
        clearErrorState()
        getAllSeasonsAndEpisodes()
    }

    private fun getAllSeasonsAndEpisodes() {
        currentState.serialId?.let { id ->
            loadResult(
                state = currentState.seasonsState,
                call = { getSeasonsOfSerialWithEpisodesUseCase(id) },
                result = {
                    setState { copy(seasonsState = it) }
                    it.onData { data ->
                        setState {
                            copy(seasons = data.map { it.toVideoItemModel() }.toImmutableList())
                        }
                        getTitle(id)
                        getActivityInfo()
                    }
                    it.onError { e -> handleError(e.error) }
                },
            )
        }
            ?: run {
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(
                            textRes = R.string.season_there_is_problem,
                            state = VidzyToastState.Error,
                        )
                    )
                )
            }
    }

    private fun getActivityInfo() {
        startActivityInfoLoading()
        currentState.serial?.let { serial ->
            loadResult(
                state = UiState.NotLoaded,
                call = { getUserProductInfoUseCase(serial.entityId) },
                result = {
                    it.onData { data ->
                        setState { copy(activityInfoModel = data.toPresentation()) }
                        stopActivityInfoLoading()
                    }
                    it.onError { stopActivityInfoLoading() }
                },
            )
        }
    }

    private fun getTitle(entityId: Long) {
        loadResult(
            state = currentState.detailState,
            call = { getVideoUseCase(entityId) },
            result = {
                setState { copy(detailState = it) }
                it.onData { data ->
                    setState {
                        copy(serial = data.toPresentation(), detail = data.toFilmDetailModel())
                    }
                }
                it.onError { e -> handleError(e.error) }
            },
        )
    }

    private fun startActivityInfoLoading() {
        setState { copy(isActivityInfoLoading = true) }
    }

    private fun stopActivityInfoLoading() {
        setState { copy(isActivityInfoLoading = false) }
    }

    private fun handleError(error: Error) {
        when (error) {
            is Error.NotLoggedIn,
            Error.TokenExpired -> sendEvent(Event.NotLoggedIn)

            is Error.Internet -> setState { copy(isInternetError = true) }
            is Error.EmptyResult -> setState { copy(isNoData = true) }
            is Error.NotFound -> setState { copy(isNoData = true) }
            is Error.NoCache -> setState { copy(isNoData = true) }
            is Error.ServerError -> {
                sendEvent(
                    Event.Toast(
                        VidzyToastModel(text = error.message, state = VidzyToastState.Error)
                    )
                )
            }

            else -> setState { copy(isServerError = true) }
        }
    }
}
