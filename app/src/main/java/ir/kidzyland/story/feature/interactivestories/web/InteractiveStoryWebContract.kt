package ir.kidzyland.story.feature.interactivestories.web

import ir.kidzyland.core.ui.common.UiText

object InteractiveStoryWebContract {
    data class State(
        val isLoading: Boolean = true,
        val errorMessage: UiText? = null,
        val canGoBack: Boolean = false,
    )

    sealed interface Action {
        data object ScreenResumed : Action
        data object ScreenPaused : Action
        data object BackClicked : Action
        data class RetryClicked(val originalUrl: String) : Action
        data class PageStarted(val url: String) : Action
        data class PageCommitVisible(val url: String) : Action
        data class PageFinished(val url: String, val canGoBack: Boolean) : Action
        data class PageError(val url: String, val errorCode: Int) : Action
        data class HistoryChanged(val canGoBack: Boolean) : Action
        data object RendererGone : Action
        data object NavigationBlocked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect
        data object GoBack : Effect
        data class Reload(val url: String) : Effect
    }
}
