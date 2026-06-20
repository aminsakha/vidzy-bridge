package ir.vidzy.app.feature.login.selectchild.ui

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.domain.model.User

object SelectChildContract {

    data class State(
        val authorizedChildUiModels: List<AuthorizedChildUiModel> = emptyList(),
        val selectedChildSsoId: Long? = null,
        val isLoading: Boolean = false,
    ) {
        val canSubmit: Boolean
            get() = selectedChildSsoId != null && !isLoading
    }

    data class AuthorizedChildUiModel(val ssoId: Long, val name: String, val avatar: String?)

    sealed interface Action {
        data class Initialize(val authorizedChildren: List<User>) : Action

        data class ChildClicked(val authorizedChildUiModel: AuthorizedChildUiModel) : Action

        data object SubmitClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object FinishLogin : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
