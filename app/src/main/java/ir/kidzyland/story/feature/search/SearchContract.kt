package ir.kidzyland.story.feature.search

import ir.kidzyland.core.ui.common.UiText

object SearchContract {
    data class State(
        val query: String = "",
        val inputType: InputType = InputType.Text,
        val hasActiveSearch: Boolean = false,
    )

    sealed interface Action {
        data class QueryChanged(val query: String) : Action

        data class VoiceQueryReceived(val query: String) : Action

        data object VoiceSearchUnavailable : Action

        data object ClearClicked : Action
    }

    sealed interface Effect {
        data class ShowMessage(val message: UiText) : Effect
    }

    enum class InputType {
        Text,
        Voice,
    }
}
