package ir.vidzy.app.feature.serial.seasonlist

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Error.Internet
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.serial.GetEpisodesOfSeasonUseCase
import ir.vidzy.domain.usecase.serial.GetSeasonsOfSerialWithEpisodesUseCase
import ir.vidzy.domain.usecase.video.DislikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.LikeProductToggleActionUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeasonListViewModel @Inject constructor(
    private val getSeasonsOfSerialWithEpisodesUseCase: GetSeasonsOfSerialWithEpisodesUseCase,
    private val getEpisodesOfSeasonUseCase: GetEpisodesOfSeasonUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val likeProductToggleActionUseCase: LikeProductToggleActionUseCase,
    private val dislikeProductToggleActionUseCase: DislikeProductToggleActionUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val sendEventUseCase: ISendEventUseCase
) : MviViewModel<SeasonListContract.State, SeasonListContract.Action, SeasonListContract.Effect>(
    SeasonListContract.State()
) {
    override fun onAction(action: SeasonListContract.Action) {
        when (action) {
            is SeasonListContract.Action.OnLaunch -> onLaunch(action.serialId)
            SeasonListContract.Action.OnDisLikeOrRemoveClicked -> dislikeOrRemoveProduct()
            SeasonListContract.Action.OnLikeOrRemoveClicked -> likeOrRemoveProduct()
            SeasonListContract.Action.OnBackClicked ->
                emitSideEffect(SeasonListContract.Effect.NavigateToBack)
            is SeasonListContract.Action.OnSeasonSelected ->
                getEpisodesOfSeason(action.seasonId, index = action.index)

            is SeasonListContract.Action.OnEpisodeItemClicked ->
                emitSideEffect(
                    SeasonListContract.Effect.NavigateToSingleEpisode(
                        action.id,
                        uiState.value.seasonId
                    )
                )
        }
    }

    private fun onLaunch(serialId: Long) {
        updateUiState { copy(serialId = serialId) }
        getAllSeasonsAndEpisodes()
    }

    /** Product info */
    private fun getAllSeasonsAndEpisodes() {
        if (uiState.value.isLoading) return
        val serialId = uiState.value.serialId ?: return

        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (
                val response = getSeasonsOfSerialWithEpisodesUseCase(serialId)
            ) {
                is Result.Success -> {
                    val data = response.data.map { it.toPresentation() }.toImmutableList()
                    updateUiState {
                        copy(
                            seasonsList = data
                        )
                    }
                    getEpisodesOfSeason(data[0].id, 0)
                }
                is Result.Error ->
                    handleAllSeasonsAndEpisodesError(response.error)
            }
            getVideo()
        }
    }

    private fun getEpisodesOfSeason(seasonId: Long, index: Int) {
        viewModelScope.launch {
            updateUiState { copy(isEpisodeLoading = true) }
            when (val result = getEpisodesOfSeasonUseCase(seasonId)) {
                is Result.Success ->
                    updateUiState {
                        copy(
                            episodeList = result.data.map { it.toPresentation() }.toImmutableList(),
                            selectedSeasonIndex = index
                        )
                    }

                is Result.Error -> handleError(result.error)
            }
            updateUiState { copy(isEpisodeLoading = false) }
        }
    }

    private fun getVideo() {
        viewModelScope.launch {
            when (val result = getVideoUseCase(uiState.value.serialId!!)) {
                is Result.Success -> {
                    updateUiState { copy(serial = result.data.toPresentation()) }
                    sendContentSeasonViewEvent(uiState.value.serial?.title ?: "")
                    getActivityInfo()
                }

                is Result.Error -> {
                    updateUiState { copy(isLoading = false) }
                    handleError(result.error)
                }
            }
        }
    }

    private fun getActivityInfo() {
        val serial = uiState.value.serial ?: return
        viewModelScope.launch {
            when (val result = getUserProductInfoUseCase(serial.entityId)) {
                is Result.Success ->
                    updateUiState { copy(serialInfo = result.data.toPresentation()) }

                else -> {}
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    /** Like or dislike */
    private fun likeOrRemoveProduct() {
        val serialInfo = uiState.value.serialInfo ?: return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (
                val result =
                    likeProductToggleActionUseCase(
                        postId = serialInfo.postId,
                        isLiked = serialInfo.liked,
                    )
            ) {
                is Result.Success -> {
                    val updatedSerialInfo =
                        if (serialInfo.liked) serialInfo.removeLike()
                        else serialInfo.like()
                    updateUiState { copy(serialInfo = updatedSerialInfo) }
                }

                is Result.Error -> handleError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun dislikeOrRemoveProduct() {
        val serialInfo = uiState.value.serialInfo ?: return
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (
                val result =
                    dislikeProductToggleActionUseCase(
                        postId = serialInfo.postId,
                        isDisliked = serialInfo.disliked,
                    )
            ) {
                is Result.Success -> {
                    val updatedSerialInfo =
                        if (serialInfo.disliked) serialInfo.removeDisLike()
                        else serialInfo.disLike()
                    updateUiState { copy(serialInfo = updatedSerialInfo) }
                }

                is Result.Error -> handleError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    /** Error handling */
    private fun handleAllSeasonsAndEpisodesError(error: Error) {
        when (error) {
            is Internet ->
                updateUiState { copy(showNoInternet = true) }

            is Error.Unknown ->
                updateUiState { copy(showServerError = true) }

            is Error.NotFound ->
                updateUiState { copy(isEmptyList = true) }

            else -> handleError(error)
        }
    }

    fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            updateUiState { copy(showLoginDialog = true) }
        else
            emitSideEffect(SeasonListContract.Effect.ShowError(error.toUiText()))
    }

    /** send firebase events */
    private fun sendContentSeasonViewEvent(contentTitle: String) {
        sendEventUseCase(
            AppAnalyticsEvents.ContentSeasonView(
                contentTitle = contentTitle,
                sourceScreen = SourceScreens.DEEPLINK,
            )
        )
    }
}