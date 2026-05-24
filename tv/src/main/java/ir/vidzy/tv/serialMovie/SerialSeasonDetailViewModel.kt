package ir.vidzy.tv.serialMovie

import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.R
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.model.Season
import ir.vidzy.domain.usecase.serial.GetSeasonsOfSerialWithEpisodesUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.tv.coreUi.component.model.VideoItemModel
import ir.vidzy.tv.coreUi.component.model.toVideoItemModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.model.ActivityInfoModel
import ir.vidzy.tv.coreUi.model.FilmDetailModel
import ir.vidzy.tv.coreUi.model.VideoModel
import ir.vidzy.tv.coreUi.model.toFilmDetailModel
import ir.vidzy.tv.coreUi.model.toPresentation
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import javax.inject.Inject

@HiltViewModel
class SerialSeasonDetailViewModel @Inject constructor(
    private val getSeasonsOfSerialWithEpisodesUseCase: GetSeasonsOfSerialWithEpisodesUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val getVideoUseCase: GetVideoUseCase,
) : BaseViewModel<SerialSeasonDetailViewModel.State, SerialSeasonDetailViewModel.Event>(State()) {

    data class State(
        val serial: VideoModel? = null,
        val detail: FilmDetailModel? = null,
        val seasons: ImmutableList<VideoItemModel> = persistentListOf(),
        val seasonsState: UiState<List<Season>> = UiState.NotLoaded,
        val serialId: Long? = null,
        val activityInfoModel: ActivityInfoModel? = null,
        var pageNumber: Int = 1,
        val isActivityInfoLoading: Boolean = false,
        val isServerError: Boolean = false,
        val isInternetError: Boolean = false,
        val isNoData: Boolean = false
    )

    fun clearErrorState() {
        setState {
            copy(
                isServerError = false,
                isInternetError = false,
                isNoData = false
            )
        }
    }

    sealed interface Event {
        data object NotLoggedIn : Event
        data class Toast(val message: KidzyToastModel) : Event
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
                            copy(seasons = data.map { it.toVideoItemModel() }
                                .toImmutableList())
                        }
                        getTitle(id)
                        getActivityInfo()
                    }
                    it.onError { e ->
                        handleError(e.error)
                    }
                }
            )
        } ?: run {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.season_there_is_problem,
                        state = KidzyToastState.Error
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
                        setState {
                            copy(activityInfoModel = data.toPresentation())
                        }
                        stopActivityInfoLoading()
                    }
                    it.onError {
                        stopActivityInfoLoading()
                    }
                }
            )
        }
    }

    private fun getTitle(entityId: Long) {
        loadResult(
            state = UiState.NotLoaded,
            call = { getVideoUseCase(entityId) },
            result = {
                it.onData { data ->
                    setState {
                        copy(
                            serial = data.toPresentation(),
                            detail = data.toFilmDetailModel()
                        )
                    }
                }
                it.onError { e ->
                    handleError(e.error)
                }
            }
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
            is Error.NotLoggedIn, Error.TokenExpired -> sendEvent(Event.NotLoggedIn)
            is Error.Internet -> setState { copy(isInternetError = true) }
            is Error.EmptyResult -> setState { copy(isNoData = true) }
            is Error.NotFound -> setState { copy(isNoData = true) }
            is Error.NoCache -> setState { copy(isNoData = true) }
            is Error.ServerError -> {
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            text = error.message,
                            state = KidzyToastState.Error
                        )
                    )
                )
                setState { copy(isServerError = true) }
            }

            else -> setState { copy(isServerError = true) }
        }
    }

}