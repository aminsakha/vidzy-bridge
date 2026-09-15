package ir.kidzyland.story.feature.login.otp

import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.domain.models.profile.User

object OtpContract {
    data class State(
        val phoneNumber: String = "",
        val otpCode: String = "",
        val remainingSeconds: Int = 0,
        val isLoading: Boolean = false,
        val hasOtpError: Boolean = false,
    ) {
        val canSubmit: Boolean
            get() = otpCode.length == OTP_CODE_LENGTH && !isLoading

        val canResend: Boolean
            get() = remainingSeconds <= 0 && !isLoading
    }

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
    }

    sealed interface Effect {
        data object NavigateToPhoneNumber : Effect

        data class NavigateToSelectChild(val authorizedChildren: List<User>) : Effect

        data class FinishLogin(val displayName: String?) : Effect

        data object StartListeningForOtp : Effect

        data class ShowMessage(val message: UiText) : Effect
    }

    internal sealed interface AuthorizedChildrenResolution {
        data object Parent : AuthorizedChildrenResolution

        data class SingleChild(val child: User) : AuthorizedChildrenResolution

        data class SelectChildren(val children: List<User>) : AuthorizedChildrenResolution
    }
}

internal fun validateOtpCode(otpCode: String): Boolean =
    otpCode.length == OTP_CODE_LENGTH && otpCode.all(Char::isDigit)

internal fun formatOtpCountdown(remainingSeconds: Int): String {
    val safeSeconds = remainingSeconds.coerceAtLeast(0)
    return "%02d : %02d".format(safeSeconds / 60, safeSeconds % 60)
}

internal fun resolveAuthorizedChildren(
    children: List<User>
): OtpContract.AuthorizedChildrenResolution =
    when (children.size) {
        0 -> OtpContract.AuthorizedChildrenResolution.Parent
        1 -> OtpContract.AuthorizedChildrenResolution.SingleChild(children.first())
        else -> OtpContract.AuthorizedChildrenResolution.SelectChildren(children)
    }

internal const val OTP_CODE_LENGTH = 6
