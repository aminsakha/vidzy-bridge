package ir.kidzyland.story.feature.profile

object ProfileContract {
    data class State(
        val isGuest: Boolean,
        val isProfileLoading: Boolean = false,
        val name: String = "",
        val ssoId: Long? = null,
    )

    sealed interface Action {
        data object LoginClicked : Action
        data object DownloadsClicked : Action
    }

    sealed interface Effect {
        data object NavigateToLogin : Effect
        data object NavigateToDownloads : Effect
    }
}
