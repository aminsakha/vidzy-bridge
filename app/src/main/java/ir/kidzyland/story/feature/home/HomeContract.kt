package ir.kidzyland.story.feature.home

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.models.story.StoryCharacter

object HomeContract {
    data class State(
        val categories: List<Category> = emptyList(),
        val isCategoriesLoading: Boolean = false,
        val hasCategoriesError: Boolean = false,
        val characters: List<StoryCharacter> = emptyList(),
        val isCharactersLoading: Boolean = false,
        val charactersError: UiText? = null,
        val banners: List<Banner> = emptyList(),
        val recommendedStory: Story? = null,
        val isRecommendationLoading: Boolean = false,
        val hasRecommendationError: Boolean = false,
    )

    sealed interface Action {
        data object RetryClicked : Action
        data object CategoriesRetryClicked : Action
        data object CharactersRetryClicked : Action
        data object RecommendationRetryClicked : Action
        data object RecommendationClicked : Action
        data object CategoriesMoreClicked : Action
        data object SearchClicked : Action
        data object InteractiveStoriesClicked : Action
        data object ChallengeListClicked : Action
        data class CategoryClicked(val categoryId: Long) : Action
        data class CharacterClicked(val characterId: Long, val characterName: String) : Action
        data class BannerClicked(val link: String) : Action
    }

    sealed interface Effect {
        data object NavigateToAllCategories : Effect
        data object NavigateToSearch : Effect
        data object NavigateToInteractiveStories : Effect
        data object NavigateToChallengeList : Effect
        data class NavigateToCategoryStories(val categoryId: Long) : Effect
        data class NavigateToCharacterStories(val characterId: Long, val characterName: String) : Effect
        data class NavigateToPlayer(val storyId: Long) : Effect
        data class OpenBannerLink(val link: String) : Effect
    }
}
