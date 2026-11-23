package ir.kidzyland.story.feature.favorites

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.usecases.favorite.GetAllFavoritesUseCase
import ir.kidzyland.domain.usecases.favorite.SetFavoriteUseCase
import ir.kidzyland.domain.usecases.profile.GetUserProfileUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModel
@Inject
constructor(
    private val getAllFavorites: GetAllFavoritesUseCase,
    private val setFavoriteUseCase: SetFavoriteUseCase,
    getUserProfile: GetUserProfileUseCase,
    @ApplicationScope private val applicationScope: CoroutineScope,
) :
    MviViewModel<FavoritesContract.State, FavoritesContract.Action, FavoritesContract.Effect>(
        initialUiState = FavoritesContract.State()
    ) {

    private var ownerId: Long? = null
    private val removedStoryIds = MutableStateFlow(emptySet<Long>())
    private val reload = MutableStateFlow(0)
    private val paging = MutableStateFlow<Flow<PagingData<Story>>>(flowOf(PagingData.empty()))
    val stories = paging.asStateFlow()

    init {
        viewModelScope.launch {
            getUserProfile().map { it?.ssoId }.distinctUntilChanged().collectLatest { id ->
                ownerId = id
                removedStoryIds.value = emptySet()
                if (id == null) {
                    paging.value = flowOf(PagingData.empty())
                    updateUiState { FavoritesContract.State(hasProfile = false) }
                } else {
                    coroutineScope {
                        val pages = reload.flatMapLatest { getAllFavorites(pageSize = 50) }.cachedIn(this)
                        paging.value = combine(pages, removedStoryIds) { data, removed ->
                            data.filter { it.id !in removed }
                        }
                        updateUiState { FavoritesContract.State(hasProfile = true) }
                        awaitCancellation()
                    }
                }
            }
        }
    }

    override fun onAction(action: FavoritesContract.Action) {
        when (action) {
            FavoritesContract.Action.BackClicked ->
                emitSideEffect(FavoritesContract.Effect.NavigateBack)

            is FavoritesContract.Action.PlayClicked ->
                emitSideEffect(FavoritesContract.Effect.NavigateToPlayer(action.storyId))

            is FavoritesContract.Action.DeleteClicked ->
                updateUiState { copy(pendingDeleteStory = action.story) }

            FavoritesContract.Action.DismissDeleteDialog ->
                updateUiState { copy(pendingDeleteStory = null) }

            FavoritesContract.Action.ConfirmDeleteClicked -> confirmDelete()
        }
    }

    private fun confirmDelete() {
        val owner = ownerId ?: return
        val storyToDelete = uiState.value.pendingDeleteStory ?: return
        removedStoryIds.update { it + storyToDelete.id }
        updateUiState { copy(pendingDeleteStory = null) }

        emitSideEffect(
            FavoritesContract.Effect.ShowToast(
                UiText.StringResource(R.string.favorites_remove_success)
            )
        )

        applicationScope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (setFavoriteUseCase(storyToDelete.id, isFavorite = false) is Result.Success) {
                withContext(Dispatchers.Main.immediate) {
                    // The deletion shifted the server's offsets. Start a fresh paging generation.
                    if (ownerId == owner) reload.update { it + 1 }
                }
            }
        }
    }
}
