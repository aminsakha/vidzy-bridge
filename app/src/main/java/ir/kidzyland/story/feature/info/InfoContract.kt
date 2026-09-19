package ir.kidzyland.story.feature.info

import ir.kidzyland.core.ui.common.UiText

enum class InfoPageType {
    AboutUs,
    PrivacyPolicy,
}

object InfoContract {
    data class State(
        val pageType: InfoPageType? = null,
        val content: String = "",
        val isLoading: Boolean = true,
        val errorMessage: UiText? = null,
    )

    sealed interface Action {
        data class PageRequested(val pageType: InfoPageType) : Action

        data object RetryClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
    }
}
