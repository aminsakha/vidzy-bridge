package ir.kidzyland.story.feature.login.selectchild

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.profile.User

object SelectChildContract {
    data class State(
        val authorizedChildren: List<AuthorizedChildUiModel> = emptyList(),
        val selectedChildSsoId: Long? = null,
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
    ) {
        val canSubmit: Boolean
            get() = selectedChildSsoId != null && !isLoading
    }

    data class AuthorizedChildUiModel(
        val ssoId: Long,
        val name: String,
        val avatar: String?,
    )

    sealed interface Action {
        data class Initialize(val authorizedChildren: List<User>) : Action

        data class ChildClicked(val ssoId: Long) : Action

        data object SubmitClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateToPhoneNumber : Effect

        data class FinishLogin(val displayName: String) : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
