package ir.vidzy.app.feature.login.phonenumber

import ir.kidzyland.core.ui.common.UiText

object PhoneNumberContract {

    data class State(
        val phoneNumber: String = "",
        val textInputErrorLabel: UiText? = UiText.initial(),
        val isLoading: Boolean = false,
        val isSubmitButtonEnabled: Boolean = false,
        val hasPhoneNumberError: Boolean = false,
        val isLoginEnabled: Boolean? = null,
    )

    sealed interface Action {
        data class PhoneNumberChanged(val phoneNumber: String) : Action

        data object SubmitButtonClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data class NavigateToOtp(val phoneNumber: String) : Effect

        data object NavigateBack : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
