package ir.kidzyland.story.feature.favorites

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.favorite.GetFavoritesUseCases
import ir.kidzyland.domain.usecases.favorite.SetFavoriteUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel
@Inject
constructor(
    private val getFavoritesUseCases: GetFavoritesUseCases,
    private val setFavoriteUseCase: SetFavoriteUseCase,
    @ApplicationScope private val applicationScope: CoroutineScope,
) :
    MviViewModel<FavoritesContract.State, FavoritesContract.Action, FavoritesContract.Effect>(
        initialUiState = FavoritesContract.State(isLoading = true)
    ) {

    init {
        loadFavorites()
    }

    override fun onAction(action: FavoritesContract.Action) {
        when (action) {
            FavoritesContract.Action.BackClicked ->
                emitSideEffect(FavoritesContract.Effect.NavigateBack)

            FavoritesContract.Action.RetryClicked -> loadFavorites()
            is FavoritesContract.Action.PlayClicked ->
                emitSideEffect(FavoritesContract.Effect.NavigateToPlayer(action.storyId))

            is FavoritesContract.Action.DeleteClicked ->
                updateUiState { copy(pendingDeleteStory = action.story) }

            FavoritesContract.Action.DismissDeleteDialog ->
                updateUiState { copy(pendingDeleteStory = null) }

            FavoritesContract.Action.ConfirmDeleteClicked -> confirmDelete()
        }
    }

    private fun loadFavorites() {
        updateUiState { copy(isLoading = true, hasError = false) }
        viewModelScope.launch {
            when (val result = getFavoritesUseCases()) {
                is Result.Success -> {
                    updateUiState {
                        copy(stories = result.data, isLoading = false, hasError = false)
                    }
                }

                is Result.Error -> {
                    updateUiState { copy(isLoading = false, hasError = true) }
                }
            }
        }
    }

    private fun confirmDelete() {
        val storyToDelete = uiState.value.pendingDeleteStory ?: return
        val currentStories = uiState.value.stories
        val updatedStories = currentStories.filter { it.id != storyToDelete.id }

        updateUiState { copy(stories = updatedStories, pendingDeleteStory = null) }

        emitSideEffect(
            FavoritesContract.Effect.ShowToast(
                UiText.StringResource(R.string.favorites_remove_success)
            )
        )

        applicationScope.launch {
            setFavoriteUseCase(storyToDelete.id, isFavorite = false)
        }
    }
}
