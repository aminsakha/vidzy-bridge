package ir.kidzyland.story.feature.challenge.detail

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeDetailUiModel

object ChallengeDetailContract {
    data class State(
        val detail: ChallengeDetailUiModel? = null,
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val dialog: Dialog? = null,
        val isFeatureEnabled: Boolean? = true,
    )

    sealed interface Action {
        data object BackClicked : Action
        data object RetryClicked : Action
        data object StartClicked : Action
        data object LoginClicked : Action
        data object DialogDismissed : Action
        data object CountdownFinished : Action
        data object ParticipationConfirmed : Action
        data object WinnersClicked : Action
        data class StoryClicked(val storyId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object NavigateToLogin : Effect
        data class NavigateToQuestions(val challengeId: Long, val challengeTitle: String) : Effect
        data class NavigateToPlayer(val storyId: Long) : Effect
        data class OpenWinners(val url: String) : Effect
    }

    enum class Dialog { LoginRequired, ChildRequired }
}
