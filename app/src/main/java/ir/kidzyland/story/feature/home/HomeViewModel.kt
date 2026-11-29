package ir.kidzyland.story.feature.home

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.domain.usecases.story.GetAllStoryCategoriesUseCase
import ir.kidzyland.domain.usecases.story.GetBannersUseCase
import ir.kidzyland.domain.usecases.story.GetCharactersUseCase
import ir.kidzyland.domain.usecases.story.GetMostFavoriteStoriesUseCase
import ir.kidzyland.story.util.compose.toUiText
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getAllStoryCategories: GetAllStoryCategoriesUseCase,
    private val getCharacters: GetCharactersUseCase,
    private val getBanners: GetBannersUseCase,
    private val getMostFavoriteStories: GetMostFavoriteStoriesUseCase,
) :
    MviViewModel<HomeContract.State, HomeContract.Action, HomeContract.Effect>(
        initialUiState = HomeContract.State(),
    ) {
    init {
        loadCategories()
        loadCharacters()
        loadBanners()
        loadRecommendation()
    }

    override fun onAction(action: HomeContract.Action) {
        when (action) {
            HomeContract.Action.RetryClicked -> {
                loadCategories()
                loadCharacters()
                loadBanners()
                loadRecommendation()
            }
            HomeContract.Action.CategoriesRetryClicked -> loadCategories()
            HomeContract.Action.CharactersRetryClicked -> loadCharacters()
            HomeContract.Action.RecommendationRetryClicked -> loadRecommendation()
            HomeContract.Action.RecommendationClicked -> uiState.value.recommendedStory?.let {
                emitSideEffect(HomeContract.Effect.NavigateToPlayer(it.entityId))
            }
            HomeContract.Action.CategoriesMoreClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToAllCategories)
            HomeContract.Action.SearchClicked -> emitSideEffect(HomeContract.Effect.NavigateToSearch)
            HomeContract.Action.InteractiveStoriesClicked -> emitSideEffect(HomeContract.Effect.NavigateToInteractiveStories)
            HomeContract.Action.ChallengeListClicked -> emitSideEffect(HomeContract.Effect.NavigateToChallengeList)
            is HomeContract.Action.CategoryClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToCategoryStories(action.categoryId))
            is HomeContract.Action.CharacterClicked ->
                emitSideEffect(HomeContract.Effect.NavigateToCharacterStories(action.characterId, action.characterName))
            is HomeContract.Action.BannerClicked ->
                emitSideEffect(HomeContract.Effect.OpenBannerLink(action.link))
        }
    }

    private fun loadBanners() {
        viewModelScope.launch {
            val result = getBanners(BannerType.HomePage)
            if (result is Result.Success) updateUiState { copy(banners = result.data) }
        }
    }

    private fun loadRecommendation() {
        if (uiState.value.isRecommendationLoading) return
        updateUiState { copy(isRecommendationLoading = true, hasRecommendationError = false) }
        viewModelScope.launch {
            when (val result = getMostFavoriteStories(offset = 0, size = 50)) {
                is Result.Success -> {
                    val story = result.data.filter { it.entityId > 0 && it.title.isNotBlank() }.randomOrNull()
                    updateUiState { copy(recommendedStory = story, isRecommendationLoading = false) }
                }
                is Result.Error -> updateUiState {
                    copy(hasRecommendationError = true, isRecommendationLoading = false)
                }
            }
        }
    }

    private fun loadCharacters() {
        if (uiState.value.isCharactersLoading) return
        updateUiState { copy(isCharactersLoading = true, charactersError = null) }
        viewModelScope.launch {
            when (val result = getCharacters()) {
                is Result.Success -> updateUiState {
                    copy(
                        characters = result.data,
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
                        categories = result.data.take(7),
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
