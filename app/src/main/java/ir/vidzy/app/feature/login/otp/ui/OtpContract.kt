package ir.vidzy.app.feature.login.otp.ui

import ir.kidzyland.core.ui.common.UiText
import ir.vidzy.domain.model.User

object OtpContract {

    data class State(
        val phoneNumber: String = "",
        val otpCode: String = "",
        val remainingSeconds: Int = 0,
        val isLoading: Boolean = false,
        val hasOtpError: Boolean = false,
    ) {
        val canResendCode: Boolean
            get() = remainingSeconds <= 0 && !isLoading
    }

    sealed interface Action {
        data class InitializeOtpSession(val phoneNumber: String) : Action

        data class OtpCodeChanged(val otpCode: String) : Action

        data object SubmitOtp : Action

        data object ResendOtpClicked : Action

        data object BackClicked : Action

        data object EditPhoneNumberClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object NavigateToPhoneNumber : Effect

        data class NavigateToSelectChild(val authorizedChildren: List<User>) : Effect

        data object FinishLogin : Effect

        data object StartListeningForOtp : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
