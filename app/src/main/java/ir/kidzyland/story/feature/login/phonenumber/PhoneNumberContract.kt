package ir.kidzyland.story.feature.login.phonenumber

import ir.kidzyland.core.ui.common.UiText

object PhoneNumberContract {
    data class State(
        val mobileNumber: String = "",
        val validationError: ValidationError? = null,
        val isLoginEnabled: Boolean = true,
        val isInitialLoading: Boolean = true,
        val isLoading: Boolean = false,
    ) {
        val canSubmit: Boolean
            get() =
                !isInitialLoading &&
                    !isLoading &&
                    isLoginEnabled &&
                    validatePhoneNumber(mobileNumber) == null
    }

    enum class ValidationError {
        EMPTY,
        INVALID,
    }

    sealed interface Action {
        data object InitialDataRequested : Action

        data class MobileNumberChanged(val mobileNumber: String) : Action

        data object SubmitClicked : Action

        data object BackClicked : Action
    }

    sealed interface Effect {
        data object NavigateBack : Effect

        data object LoginDisabled : Effect

        data class NavigateToOtp(val mobileNumber: String, val expiresInSeconds: Int) : Effect

        data class ShowMessage(val message: UiText) : Effect
    }
}

internal fun validatePhoneNumber(mobileNumber: String): PhoneNumberContract.ValidationError? =
    when {
        mobileNumber.isEmpty() -> PhoneNumberContract.ValidationError.EMPTY
        mobileNumber.length != PHONE_NUMBER_LENGTH -> PhoneNumberContract.ValidationError.INVALID
        !mobileNumber.all(Char::isDigit) -> PhoneNumberContract.ValidationError.INVALID
        !mobileNumber.startsWith(PHONE_NUMBER_PREFIX) -> PhoneNumberContract.ValidationError.INVALID
        else -> null
    }

private const val PHONE_NUMBER_LENGTH = 11
private const val PHONE_NUMBER_PREFIX = "09"
