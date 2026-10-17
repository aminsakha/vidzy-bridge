package ir.kidzyland.story.feature.home

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.story.GetAllStoryCategoriesUseCase
import ir.kidzyland.domain.usecases.story.GetCharactersUseCase
import ir.kidzyland.story.feature.allcategories.model.toPresentation
import ir.kidzyland.story.feature.home.model.toPresentation
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAllStoryCategories: GetAllStoryCategoriesUseCase,
    private val getCharacters: GetCharactersUseCase,
) :
    MviViewModel<HomeContract.State, HomeContract.Action, HomeContract.Effect>(
        initialUiState = HomeContract.State(),
    ) {
    init {
        loadCategories()
        loadCharacters()
    }

    override fun onAction(action: HomeContract.Action) {
        when (action) {
            HomeContract.Action.RetryClicked -> {
                loadCategories()
                loadCharacters()
            }
            HomeContract.Action.CategoriesRetryClicked -> loadCategories()
            HomeContract.Action.CharactersRetryClicked -> loadCharacters()
            HomeContract.Action.CategoriesMoreClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToAllCategories)
            HomeContract.Action.SearchClicked -> emitSideEffect(HomeContract.Effect.NavigateToSearch)
            HomeContract.Action.InteractiveStoriesClicked -> emitSideEffect(HomeContract.Effect.NavigateToInteractiveStories)
            is HomeContract.Action.CategoryClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToCategoryStories(action.categoryId))
            is HomeContract.Action.CharacterClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToCharacterStories(action.characterId, action.characterName))
        }
    }

    private fun loadCharacters() {
        if (uiState.value.isCharactersLoading) return
        updateUiState { copy(isCharactersLoading = true, charactersError = null) }
        viewModelScope.launch {
            when (val result = getCharacters()) {
                is Result.Success -> updateUiState {
                    copy(
                        characters = result.data.map { it.toPresentation() },
                        isCharactersLoading = false,
                    )
                }
                is Result.Error -> updateUiState {
                    copy(isCharactersLoading = false, charactersError = result.error.toUiText())
                }
            }
        }
    }

    private fun loadCategories() {
        if (uiState.value.isCategoriesLoading) return
        updateUiState { copy(isCategoriesLoading = true, hasCategoriesError = false) }
        viewModelScope.launch {
            when (val result = getAllStoryCategories()) {
                is Result.Success -> updateUiState {
                    copy(
                        categories = result.data.take(7).map { it.toPresentation() },
                        isCategoriesLoading = false,
                        hasCategoriesError = false,
                    )
                }
                is Result.Error -> updateUiState {
                    copy(isCategoriesLoading = false, hasCategoriesError = true)
                }
            }
        }
    }
}
