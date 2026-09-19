package ir.kidzyland.story.feature.login.otp

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData

object OtpContract {
    data class State(
        val phoneNumber: String = "",
        val otpCode: String = "",
        val isSessionInitialized: Boolean = false,
        val remainingSeconds: Int = 0,
        val formattedCountdown: String = "00 : 00",
        val isLoading: Boolean = false,
        val hasOtpError: Boolean = false,
        val canSubmit: Boolean = false,
        val canResend: Boolean = false,
    )

    sealed interface Action {
        data class InitializeOtpSession(
            val phoneNumber: String,
            val expiresInSeconds: Int,
        ) : Action

        data class OtpCodeChanged(val otpCode: String) : Action

        data object SubmitClicked : Action

        data object ResendClicked : Action

        data object BackClicked : Action

        data object EditPhoneNumberClicked : Action

        data object AboutUsClicked : Action

        data object PrivacyPolicyClicked : Action
    }

    sealed interface Effect {
        data object NavigateToPhoneNumber : Effect

        data object NavigateToAboutUs : Effect

        data object NavigateToPrivacyPolicy : Effect

        data class NavigateToSelectChild(
            val authorizedChildren: List<AuthorizedChildNavigationData>,
        ) : Effect

        data object FinishLogin : Effect

        data object StartListeningForOtp : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}
