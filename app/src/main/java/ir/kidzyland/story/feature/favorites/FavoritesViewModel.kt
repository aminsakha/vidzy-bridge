package ir.kidzyland.story.feature.favorites

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.favorite.GetFavoritesUseCases
import ir.kidzyland.domain.usecases.favorite.SetFavoriteUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel
@Inject
constructor(
    private val getFavoritesUseCases: GetFavoritesUseCases,
    private val setFavoriteUseCase: SetFavoriteUseCase,
    getUserProfile: GetUserProfileUseCase,
    @ApplicationScope private val applicationScope: CoroutineScope,
) :
    MviViewModel<FavoritesContract.State, FavoritesContract.Action, FavoritesContract.Effect>(
        initialUiState = FavoritesContract.State(isLoading = true)
    ) {

    private var loadJob: Job? = null
    private var ownerId: Long? = null

    init {
        viewModelScope.launch {
            getUserProfile().map { it?.ssoId }.distinctUntilChanged().collect { id ->
                ownerId = id
                loadJob?.cancel()
                updateUiState { FavoritesContract.State(isLoading = id != null) }
                if (id != null) loadFavorites()
            }
        }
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
        val owner = ownerId ?: return
        loadJob?.cancel()
        updateUiState { copy(isLoading = true, hasError = false) }
        loadJob = viewModelScope.launch {
            val result = getFavoritesUseCases()
            if (ownerId != owner) return@launch
            when (result) {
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

        applicationScope.launch(start = CoroutineStart.UNDISPATCHED) {
            setFavoriteUseCase(storyToDelete.id, isFavorite = false)
        }
    }
}
