package ir.kidzyland.story.feature.login.phonenumber

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.auth.RequestOTPForParentUseCase
import ir.kidzyland.domain.usecases.base_info.GetRemoteConfigUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.*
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

    private var hasLoadedInitialData = false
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
        }
    }

    private fun loadInitialData() {
        if (hasLoadedInitialData) return
        hasLoadedInitialData = true
        sendEventUseCase(AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL))

        viewModelScope.launch {
            val (savedMobileNumber, isLoginEnabled) = coroutineScope {
                val savedMobileDeferred = async { getSavedMobileNumberUseCase() }
                val remoteConfigDeferred = async { getRemoteConfigUseCase(BuildConfig.VERSION_CODE) }
                val remoteConfigResult = remoteConfigDeferred.await()
                val loginEnabled =
                    (remoteConfigResult as? Result.Success)?.data?.loginEnable ?: true
                savedMobileDeferred.await().orEmpty() to loginEnabled
            }

            updateUiState {
                copy(
                    mobileNumber = savedMobileNumber.take(MAX_PHONE_NUMBER_LENGTH),
                    isLoginEnabled = isLoginEnabled,
                    isInitialLoading = false,
                )
            }

            if (!isLoginEnabled) {
                emitSideEffect(PhoneNumberContract.Effect.LoginDisabled)
            }
        }
    }

    private fun updateMobileNumber(mobileNumber: String) {
        if (uiState.value.isLoading) return
        updateUiState {
            copy(
                mobileNumber = mobileNumber.take(MAX_PHONE_NUMBER_LENGTH),
                validationError = null,
            )
        }
    }

    private fun submitMobileNumber() {
        val currentState = uiState.value
        if (currentState.isLoading || currentState.isInitialLoading || !currentState.isLoginEnabled) {
            return
        }

        val validationError = validatePhoneNumber(currentState.mobileNumber)
        if (validationError != null) {
            updateUiState { copy(validationError = validationError) }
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

        updateUiState { copy(isLoading = true, validationError = null) }
        viewModelScope.launch {
            when (val result = requestOtpForParentUseCase(currentState.mobileNumber)) {
                is Result.Success -> {
                    val expiresInSeconds = result.data.expiresIn.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS
                    lastRequestedMobileNumber = currentState.mobileNumber
                    otpSessionExpiresAtNanos =
                        System.nanoTime() + expiresInSeconds * NANOS_PER_SECOND
                    updateUiState { copy(isLoading = false) }
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    emitSideEffect(
                        PhoneNumberContract.Effect.NavigateToOtp(
                            mobileNumber = currentState.mobileNumber,
                            expiresInSeconds = expiresInSeconds,
                        )
                    )
                }

                is Result.Error -> {
                    updateUiState { copy(isLoading = false) }
                    emitSideEffect(PhoneNumberContract.Effect.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun remainingOtpSessionSeconds(mobileNumber: String): Int {
        if (mobileNumber != lastRequestedMobileNumber) return 0
        val remainingNanos = otpSessionExpiresAtNanos - System.nanoTime()
        if (remainingNanos <= 0) return 0
        return ceil(remainingNanos.toDouble() / NANOS_PER_SECOND).toInt()
    }

    private companion object {
        const val MAX_PHONE_NUMBER_LENGTH = 11
        const val DEFAULT_OTP_EXPIRY_SECONDS = 120
        const val NANOS_PER_SECOND = 1_000_000_000L
    }
}
