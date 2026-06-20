package ir.vidzy.app.feature.login.phonenumber.ui

import androidx.core.text.isDigitsOnly
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import ir.vidzy.domain.usecase.general.GetRemoteConfigUseCase
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.coroutines.launch

@HiltViewModel
class PhoneNumberViewModel
@Inject
constructor(
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val sendEventUseCase: ISendEventUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
) :
    MviViewModel<PhoneNumberContract.State, PhoneNumberContract.Action, PhoneNumberContract.Effect>(
        initialUiState = PhoneNumberContract.State()
    ) {

    private var lastRequestedPhoneNumber: String? = null
    private var otpSessionValidUntil: TimeSource.Monotonic.ValueTimeMark? = null
    val loginEnabled: MutableLiveData<Boolean> = MutableLiveData()

    init {
        checkLoginEnabled()
        loadSavedPhoneNumber()
        sendEventUseCase(AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL))
    }

    override fun onAction(action: PhoneNumberContract.Action) {

        when (action) {
            is PhoneNumberContract.Action.PhoneNumberChanged ->
                updatePhoneNumber(action.phoneNumber)

            PhoneNumberContract.Action.SubmitButtonClicked -> onSubmitClicked()

            PhoneNumberContract.Action.BackClicked ->
                emitSideEffect(PhoneNumberContract.Effect.NavigateBack)
        }
    }

    private fun updatePhoneNumber(phoneNumber: String) {
        val limitedPhoneNumber = phoneNumber.take(PHONE_NUMBER_LENGTH)

        updateUiState {
            copy(
                phoneNumber = limitedPhoneNumber,
                isSubmitButtonEnabled = limitedPhoneNumber.length == PHONE_NUMBER_LENGTH,
                hasPhoneNumberError = false,
            )
        }
    }

    private fun loadSavedPhoneNumber() {
        viewModelScope.launch {
            getSavesMobileNumberUseCase()?.let { savedPhoneNumber ->
                if (uiState.value.phoneNumber.isEmpty()) {
                    updatePhoneNumber(savedPhoneNumber)
                }
            }
        }
    }

    private fun onSubmitClicked() {
        val currentState = uiState.value
        if (currentState.isLoading) return

        val validationMessage = getPhoneNumberValidationError(currentState.phoneNumber)
        if (validationMessage != null) {
            updateUiState {
                copy(hasPhoneNumberError = true, textInputErrorLabel = validationMessage)
            }
            return
        }

        if (hasActiveOtpSessionFor(currentState.phoneNumber)) {
            emitSideEffect(PhoneNumberContract.Effect.NavigateToOtp(currentState.phoneNumber))
            return
        }

        requestOtpForParent(currentState.phoneNumber)
    }

    private fun checkLoginEnabled() {
        viewModelScope.launch {
            loginEnabled.value =
                when (
                    val result =
                        getRemoteConfigUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR)
                ) {
                    is Result.Success -> result.data.loginEnabled
                    is Result.Error -> true
                }
        }
    }

    private fun getPhoneNumberValidationError(phoneNumber: String): UiText? {
        return when {
            phoneNumber.isEmpty() -> UiText.StringResource(R.string.login_mobile_error_empty)

            phoneNumber.length < PHONE_NUMBER_LENGTH ->
                UiText.StringResource(R.string.login_mobile_error_short)

            !phoneNumber.isDigitsOnly() ->
                UiText.StringResource(R.string.login_mobile_error_not_number)

            !phoneNumber.startsWith(PHONE_NUMBER_START) ->
                UiText.StringResource(R.string.login_mobile_error_without_zero)

            else -> null
        }
    }

    private fun requestOtpForParent(parentPhoneNumber: String) {
        updateUiState { copy(isLoading = true) }

        viewModelScope.launch {
            val result = requestParentOtpUseCase(parentPhoneNumber)
            updateUiState { copy(isLoading = false) }

            when (result) {
                is Result.Success -> {
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    rememberSuccessfulOtpRequest(parentPhoneNumber)
                    emitSideEffect(PhoneNumberContract.Effect.NavigateToOtp(parentPhoneNumber))
                }

                is Result.Error -> {
                    emitSideEffect(PhoneNumberContract.Effect.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }

    /**
     * Prevents re-requesting OTP for the same phone while the previous 120s OTP session is still
     * valid.
     */
    private fun hasActiveOtpSessionFor(phoneNumber: String): Boolean =
        phoneNumber == lastRequestedPhoneNumber && (otpSessionValidUntil?.hasNotPassedNow() == true)

    private fun rememberSuccessfulOtpRequest(phoneNumber: String) {
        lastRequestedPhoneNumber = phoneNumber
        otpSessionValidUntil = TimeSource.Monotonic.markNow() + OTP_SESSION_DURATION
    }

    companion object {
        private const val PHONE_NUMBER_LENGTH = 11
        private const val PHONE_NUMBER_START = "09"
        private val OTP_SESSION_DURATION = 120.seconds
    }
}
