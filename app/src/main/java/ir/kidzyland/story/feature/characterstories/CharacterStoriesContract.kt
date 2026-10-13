package ir.kidzyland.story.feature.characterstories

object CharacterStoriesContract {
    data class State(val characterName: String)

    sealed interface Action {
        data object BackClicked : Action
        data class StoryClicked(val storyId: Long) : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data class NavigateToPlayer(val storyId: Long) : Effect
    }
}
