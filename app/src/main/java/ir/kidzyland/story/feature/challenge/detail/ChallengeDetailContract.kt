package ir.kidzyland.story.feature.challenge.detail

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailUiModel

object ChallengeDetailContract {
    data class State(
        val detail: ChallengeDetailUiModel? = null,
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
    )

    sealed interface Action {
        data object BackClicked : Action
        data object RetryClicked : Action
        data object CountdownFinished : Action
        data object WinnersClicked : Action
        data class StoryClicked(val storyId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToPlayer(val storyId: Long) : Effect
        data class OpenWinners(val url: String) : Effect
    }
}
