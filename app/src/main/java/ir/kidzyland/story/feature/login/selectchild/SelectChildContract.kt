package ir.kidzyland.story.feature.login.selectchild

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData

object SelectChildContract {
    data class State(
        val authorizedChildren: List<AuthorizedChildUiModel> = emptyList(),
        val selectedChildSsoId: Long? = null,
        val isLoading: Boolean = false,
        val errorMessage: UiText? = null,
        val canSubmit: Boolean = false,
    )

    data class AuthorizedChildUiModel(
        val ssoId: Long,
        val name: String,
        val avatar: String?,
    )

    sealed interface Action {
        data class Initialize(
            val authorizedChildren: List<AuthorizedChildNavigationData>,
        ) : Action

        data class ChildClicked(val ssoId: Long) : Action

        data object SubmitClicked : Action

        data object BackClicked : Action

        data object AboutUsClicked : Action

        data object PrivacyPolicyClicked : Action
    }

    sealed interface Effect {
        data object NavigateToPhoneNumber : Effect

        data object NavigateToAboutUs : Effect

        data object NavigateToPrivacyPolicy : Effect

        data object FinishLogin : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
