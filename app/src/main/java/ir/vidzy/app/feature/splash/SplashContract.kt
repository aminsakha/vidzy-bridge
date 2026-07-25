package ir.vidzy.app.feature.splash

object SplashContract {

    data class State(
        val isAppAccessDisabled: Boolean = false,
    )

    sealed interface Action {
        data object ScreenStarted : Action

        data object ExitClicked : Action
    }

    sealed interface Effect {
        data object PlaySplashSound : Effect

        data object StopSplashSound : Effect

        data object NavigateToMain : Effect

        data object Finish : Effect
    }
}
