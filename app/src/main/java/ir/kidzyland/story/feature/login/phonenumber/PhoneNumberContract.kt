package ir.kidzyland.story.feature.login.phonenumber

import ir.kidzyland.core.ui.common.UiText

object PhoneNumberContract {
    data class State(
        val mobileNumber: String = "",
        val hasValidationError: Boolean = false,
        val isLoginEnabled: Boolean? = true,
        val isInitialLoading: Boolean = true,
        val isLoading: Boolean = false,
        val canSubmit: Boolean = false,
    )

    sealed interface Action {
        data object InitialDataRequested : Action

        data class MobileNumberChanged(val mobileNumber: String) : Action

        data object SubmitClicked : Action

        data object BackClicked : Action

        data object AboutUsClicked : Action

        data object PrivacyPolicyClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object NavigateToAboutUs : Effect

        data object NavigateToPrivacyPolicy : Effect

        data class NavigateToOtp(val mobileNumber: String, val expiresInSeconds: Int) : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
