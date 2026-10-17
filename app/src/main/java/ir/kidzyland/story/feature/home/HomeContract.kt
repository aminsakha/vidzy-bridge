package ir.kidzyland.story.feature.home

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.allcategories.model.CategoryUiModel
import ir.kidzyland.story.feature.home.model.CharacterUiModel

object HomeContract {
    data class State(
        val categories: List<CategoryUiModel> = emptyList(),
        val isCategoriesLoading: Boolean = false,
        val hasCategoriesError: Boolean = false,
        val characters: List<CharacterUiModel> = emptyList(),
        val isCharactersLoading: Boolean = false,
        val charactersError: UiText? = null,
    )

    sealed interface Action {
        data object RetryClicked : Action
        data object CategoriesRetryClicked : Action
        data object CharactersRetryClicked : Action
        data object CategoriesMoreClicked : Action
        data object SearchClicked : Action
        data object InteractiveStoriesClicked : Action
        data class CategoryClicked(val categoryId: Long) : Action
        data class CharacterClicked(val characterId: Long, val characterName: String) : Action
    }

    sealed interface Effect {
        data object NavigateToAllCategories : Effect
        data object NavigateToSearch : Effect
        data object NavigateToInteractiveStories : Effect
        data class NavigateToCategoryStories(val categoryId: Long) : Effect
        data class NavigateToCharacterStories(val characterId: Long, val characterName: String) : Effect
    }
}
