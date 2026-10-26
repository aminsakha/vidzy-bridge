package ir.kidzyland.story.feature.challenge.list

object ChallengeListContract {
    data object State

    enum class ContentState { Loading, Error, Content }

    sealed interface Action {
        data object BackClicked : Action
        data class ChallengeClicked(val challengeId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToChallenge(val challengeId: Long) : Effect
    }
}
