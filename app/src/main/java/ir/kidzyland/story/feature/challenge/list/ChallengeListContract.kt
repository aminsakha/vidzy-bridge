package ir.kidzyland.story.feature.challenge.list

object ChallengeListContract {
    data object State

    enum class ContentState { Loading, Error, Content }

    sealed interface Action {
        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
    }
}
