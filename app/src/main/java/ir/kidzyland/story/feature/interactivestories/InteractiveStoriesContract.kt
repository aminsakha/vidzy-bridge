package ir.kidzyland.story.feature.interactivestories

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.story.feature.interactivestories.model.InteractiveStoryUiModel

object InteractiveStoriesContract {
    data class State(
        val stories: List<InteractiveStoryUiModel> = emptyList(),
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val banner: Banner? = null,
        val isFeatureEnabled: Boolean? = true,
        val dialog: Dialog? = null,
    )

    sealed interface Action {
        data object BackClicked : Action
        data object RetryClicked : Action
        data object LoginClicked : Action
        data object DialogDismissed : Action
        data class StoryClicked(val storyId: Long) : Action
        data class BannerClicked(val link: String) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object NavigateToLogin : Effect
        data class NavigateToStory(val entityId: Long, val url: String, val title: String) : Effect
        data class ShowMessage(val message: UiText) : Effect
        data class OpenBannerLink(val link: String) : Effect
    }

    enum class Dialog { LoginRequired, ChildRequired }
}
