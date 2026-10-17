package ir.kidzyland.story.feature.login.phonenumber

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.auth.RequestOTPForParentUseCase
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
class PhoneNumberViewModel
@Inject
constructor(
    private val getSavedMobileNumberUseCase: GetSavesMobileNumberUseCase,
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase,
    private val requestOtpForParentUseCase: RequestOTPForParentUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) :
    MviViewModel<
            PhoneNumberContract.State,
            PhoneNumberContract.Action,
            PhoneNumberContract.Effect,
            >(initialUiState = PhoneNumberContract.State()) {

    private var hasRequestedInitialData = false
    private var lastRequestedMobileNumber: String? = null
    private var otpSessionExpiresAtNanos = 0L

    override fun onAction(action: PhoneNumberContract.Action) {
        when (action) {
            PhoneNumberContract.Action.InitialDataRequested -> loadInitialData()
            is PhoneNumberContract.Action.MobileNumberChanged ->
                updateMobileNumber(action.mobileNumber)

            PhoneNumberContract.Action.SubmitClicked -> submitMobileNumber()
            PhoneNumberContract.Action.BackClicked ->
                emitSideEffect(PhoneNumberContract.Effect.NavigateBack)

            PhoneNumberContract.Action.AboutUsClicked ->
                emitSideEffect(PhoneNumberContract.Effect.NavigateToAboutUs)

            PhoneNumberContract.Action.PrivacyPolicyClicked ->
                emitSideEffect(PhoneNumberContract.Effect.NavigateToPrivacyPolicy)
        }
    }

    private fun loadInitialData() {
        if (hasRequestedInitialData) return
        hasRequestedInitialData = true
        sendEventUseCase(AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL))

        viewModelScope.launch {
            val (savedMobileNumber, isLoginEnabled) = coroutineScope {
                val savedMobileDeferred = async { getSavedMobileNumberUseCase() }
                val remoteConfigDeferred =
                    async { getRemoteConfigUseCase(BuildConfig.VERSION_CODE) }
                val remoteConfigResult = remoteConfigDeferred.await()
                val loginEnabled =
                    (remoteConfigResult as? Result.Success)?.data?.loginEnable ?: true
                savedMobileDeferred.await().orEmpty() to loginEnabled
            }

            val mobileNumber = savedMobileNumber.take(PHONE_NUMBER_LENGTH)
            updateUiState {
                copy(
                    mobileNumber = mobileNumber,
                    isLoginEnabled = isLoginEnabled,
                    isInitialLoading = false,
                    canSubmit = isLoginEnabled && isPhoneNumberValid(mobileNumber),
                )
            }

            if (!isLoginEnabled) {
                emitSideEffect(
                    PhoneNumberContract.Effect.ShowMessage(
                        UiText.StringResource(R.string.login_unavailable_message)
                    )
                )
                emitSideEffect(PhoneNumberContract.Effect.NavigateBack)
            }
        }
    }

    private fun updateMobileNumber(mobileNumber: String) {
        if (uiState.value.isLoading) return
        val currentState = uiState.value
        val normalizedMobileNumber = mobileNumber.take(PHONE_NUMBER_LENGTH)
        updateUiState {
            copy(
                mobileNumber = normalizedMobileNumber,
                hasValidationError = false,
                canSubmit =
                    isPhoneNumberValid(normalizedMobileNumber) &&
                            !currentState.isInitialLoading &&
                            currentState.isLoginEnabled &&
                            !currentState.isLoading,
            )
        }
    }

    private fun submitMobileNumber() {
        val currentState = uiState.value
        if (currentState.isLoading || currentState.isInitialLoading || !currentState.isLoginEnabled) {
            return
        }

        if (!isPhoneNumberValid(currentState.mobileNumber)) {
            updateUiState { copy(hasValidationError = true) }
            return
        }

        val remainingSessionSeconds = remainingOtpSessionSeconds(currentState.mobileNumber)
        if (remainingSessionSeconds > 0) {
            emitSideEffect(
                PhoneNumberContract.Effect.NavigateToOtp(
                    mobileNumber = currentState.mobileNumber,
                    expiresInSeconds = remainingSessionSeconds,
                )
            )
            return
        }

        updateUiState { copy(isLoading = true, hasValidationError = false, canSubmit = false) }
        viewModelScope.launch {
            when (val result = requestOtpForParentUseCase(currentState.mobileNumber)) {
                is Result.Success -> {
                    val expiresInSeconds =
                        result.data.expiresIn.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS
                    lastRequestedMobileNumber = currentState.mobileNumber
                    otpSessionExpiresAtNanos =
                        System.nanoTime() + TimeUnit.SECONDS.toNanos(expiresInSeconds.toLong())
                    updateUiState {
                        copy(
                            isLoading = false,
                            canSubmit =
                                isLoginEnabled && isPhoneNumberValid(mobileNumber),
                        )
                    }
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    emitSideEffect(
                        PhoneNumberContract.Effect.NavigateToOtp(
                            mobileNumber = currentState.mobileNumber,
                            expiresInSeconds = expiresInSeconds,
                        )
                    )
                }

                is Result.Error -> {
                    updateUiState {
                        copy(
                            isLoading = false,
                            canSubmit =
                                isLoginEnabled && isPhoneNumberValid(mobileNumber),
                        )
                    }
                    emitSideEffect(PhoneNumberContract.Effect.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun remainingOtpSessionSeconds(mobileNumber: String): Int {
        if (mobileNumber != lastRequestedMobileNumber) return 0
        val remainingNanos = otpSessionExpiresAtNanos - System.nanoTime()
        if (remainingNanos <= 0) return 0
        val remainingSeconds =
            remainingNanos.toDouble() / TimeUnit.SECONDS.toNanos(1).toDouble()
        return ceil(remainingSeconds).toInt()
    }

    private fun isPhoneNumberValid(mobileNumber: String): Boolean =
        mobileNumber.length == PHONE_NUMBER_LENGTH &&
                mobileNumber.all(Char::isDigit) &&
                mobileNumber.startsWith(PHONE_NUMBER_PREFIX)

    private companion object {
        const val PHONE_NUMBER_LENGTH = 11
        const val PHONE_NUMBER_PREFIX = "09"
        const val DEFAULT_OTP_EXPIRY_SECONDS = 120
    }
}
