package ir.vidzy.app.feature.favorite

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.favorite.GetFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesListViewModel @Inject constructor(
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<FavoritesListContract.State, FavoritesListContract.Action, FavoritesListContract.Effect>(
    FavoritesListContract.State()
) {

    override fun onAction(action: FavoritesListContract.Action) {
        when (action) {
            is FavoritesListContract.Action.RemoveFromFavourites ->
                removeFromFavourites(entityId = action.entityId, postId = action.postId)

            FavoritesListContract.Action.DismissLoginDialog ->
                updateUiState { copy(showLoginDialog = false) }

            FavoritesListContract.Action.OnLoginClicked -> {
                updateUiState { copy(showLoginDialog = false) }
                emitSideEffect(FavoritesListContract.Effect.NavigateToLogin)
            }

            FavoritesListContract.Action.OnBackClicked ->
                emitSideEffect(FavoritesListContract.Effect.NavigateToBack)

            is FavoritesListContract.Action.ItemClicked -> {
                sendVideoDetailViewEvent(action.video.title, action.video.type.name.lowercase())
                emitSideEffect(FavoritesListContract.Effect.NavigateSingleVideo(action.video.entityId))
            }

        }
    }

    init {
        getFavourites()
    }

    private fun getFavourites() {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = getFavoritesUseCase(1)) {
                is Result.Success ->
                    updateUiState {
                        copy(
                            favouritesList = result.data.map { it.toPresentation() }
                                .toImmutableList()
                        )
                    }

                is Result.Error -> {
                    when (result.error) {
                        Error.EmptyResult -> updateUiState {
                            copy(
                                favouritesList = emptyList<VideoUiModel>().toImmutableList(),
                                isEmptyList = true
                            )
                        }
                        else -> handleError(result.error)
                    }
                }
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    private fun removeFromFavourites(entityId: Long, postId: Long) {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            when (val result = removeFromFavoritesUseCase(entityId, postId)) {
                is Result.Success -> {
                    emitSideEffect(FavoritesListContract.Effect.ShowMessage(UiText.StringResource(R.string.video_remove_from_favourite)))
                    getFavourites()
                }

                is Result.Error -> handleError(result.error)
            }
            updateUiState { copy(isLoading = false) }
        }
    }

    /** event */
    private fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = AppAnalyticsEvents.SourceScreens.FAVORITE,
            )
        )
    }

    private fun handleError(error: Error) {
        if (error is Error.NotLoggedIn || error is Error.TokenExpired)
            updateUiState { copy(showLoginDialog = true) }
        else
            emitSideEffect(FavoritesListContract.Effect.ShowMessage(error.toUiText()))
    }
}