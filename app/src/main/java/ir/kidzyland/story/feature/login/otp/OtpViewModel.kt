package ir.kidzyland.story.feature.login.otp

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType
import ir.kidzyland.domain.usecases.auth.*
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.device.LoginDeviceTokenProvider
import ir.kidzyland.story.mapper.toUiText
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class OtpViewModel
@Inject
constructor(
    private val requestOtpForParentUseCase: RequestOTPForParentUseCase,
    private val verifyOtpForParentUseCase: VerifyOtpForParentUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val loginDeviceTokenProvider: LoginDeviceTokenProvider,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<OtpContract.State, OtpContract.Action, OtpContract.Effect>(
    initialUiState = OtpContract.State()
) {
    private var timerJob: Job? = null
    private var deviceId: String? = null
    private var hasRequestedDeviceId = false
    private var submittedOtpCode: String? = null

    override fun onAction(action: OtpContract.Action) {
        when (action) {
            is OtpContract.Action.InitializeOtpSession -> initializeOtpSession(action)
            is OtpContract.Action.OtpCodeChanged -> updateOtpCode(action.otpCode)
            OtpContract.Action.SubmitClicked -> submitOtp()
            OtpContract.Action.ResendClicked -> resendOtp()
            OtpContract.Action.BackClicked,
            OtpContract.Action.EditPhoneNumberClicked ->
                emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
        }
    }

    private fun initializeOtpSession(action: OtpContract.Action.InitializeOtpSession) {
        if (action.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        loadDeviceId()
        if (uiState.value.phoneNumber == action.phoneNumber && uiState.value.remainingSeconds > 0) {
            return
        }

        updateUiState {
            copy(
                phoneNumber = action.phoneNumber,
                otpCode = "",
                hasOtpError = false,
                isLoading = false,
            )
        }
        startCountdown(action.expiresInSeconds.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS)
    }

    private fun loadDeviceId() {
        if (hasRequestedDeviceId) return
        hasRequestedDeviceId = true
        viewModelScope.launch { deviceId = loginDeviceTokenProvider.getToken() }
    }

    private fun updateOtpCode(otpCode: String) {
        if (uiState.value.isLoading) return
        val sanitizedCode = otpCode.filter(Char::isDigit).take(OTP_CODE_LENGTH)
        if (sanitizedCode == uiState.value.otpCode) return
        submittedOtpCode = null
        updateUiState { copy(otpCode = sanitizedCode, hasOtpError = false) }
        if (sanitizedCode.length == OTP_CODE_LENGTH) confirmOtp(sanitizedCode)
    }

    private fun submitOtp() {
        val currentState = uiState.value
        if (currentState.isLoading) return
        if (!validateOtpCode(currentState.otpCode)) {
            updateUiState { copy(hasOtpError = true) }
            val message =
                if (currentState.otpCode.isEmpty()) {
                    UiText.StringResource(R.string.login_otp_error_empty)
                } else {
                    UiText.StringResource(R.string.login_otp_error_invalid)
                }
            emitSideEffect(OtpContract.Effect.ShowMessage(message))
            return
        }
        confirmOtp(currentState.otpCode)
    }

    private fun confirmOtp(otpCode: String) {
        val currentState = uiState.value
        if (currentState.isLoading || submittedOtpCode == otpCode) return
        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        submittedOtpCode = otpCode
        updateUiState { copy(isLoading = true, hasOtpError = false) }
        viewModelScope.launch {
            when (val result = verifyOtpForParentUseCase(otpCode, currentState.phoneNumber)) {
                is Result.Success -> {
                    sendEventUseCase(AppAnalyticsEvents.VerifyOtp)
                    resolveAuthorizedChildren()
                }
                is Result.Error -> showLoginError(result.error, UserType.PARENT)
            }
        }
    }

    private suspend fun resolveAuthorizedChildren() {
        when (val result = getAuthorizedChildrenUseCase()) {
            is Result.Success -> continueWithAuthorizedChildren(result.data)
            is Result.Error -> {
                if (result.error == Error.EmptyResult) {
                    finishLogin(UserType.PARENT)
                } else {
                    showLoginError(result.error, UserType.PARENT)
                }
            }
        }
    }

    private fun continueWithAuthorizedChildren(children: List<User>) {
        when (val resolution = resolveAuthorizedChildren(children)) {
            OtpContract.AuthorizedChildrenResolution.Parent -> finishLogin(UserType.PARENT)
            is OtpContract.AuthorizedChildrenResolution.SingleChild ->
                autoLoginAuthorizedChild(resolution.child)
            is OtpContract.AuthorizedChildrenResolution.SelectChildren -> {
                updateUiState { copy(isLoading = false) }
                emitSideEffect(OtpContract.Effect.NavigateToSelectChild(resolution.children))
            }
        }
    }

    private fun autoLoginAuthorizedChild(child: User) {
        viewModelScope.launch {
            when (val result = loginAuthorizedChildUseCase(child.ssoId, deviceId.orEmpty())) {
                is Result.Success -> finishLogin(UserType.CHILD, child.displayName())
                is Result.Error -> showLoginError(result.error, UserType.CHILD)
            }
        }
    }

    private fun resendOtp() {
        val currentState = uiState.value
        if (currentState.isLoading || currentState.remainingSeconds > 0) return
        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        updateUiState { copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = requestOtpForParentUseCase(currentState.phoneNumber)) {
                is Result.Success -> {
                    val expiresInSeconds = result.data.expiresIn.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    submittedOtpCode = null
                    updateUiState { copy(isLoading = false, otpCode = "", hasOtpError = false) }
                    startCountdown(expiresInSeconds)
                    emitSideEffect(OtpContract.Effect.StartListeningForOtp)
                }
                is Result.Error -> showError(result.error)
            }
        }
    }

    private fun startCountdown(seconds: Int) {
        timerJob?.cancel()
        updateUiState { copy(remainingSeconds = seconds.coerceAtLeast(0)) }
        timerJob = viewModelScope.launch {
            while (uiState.value.remainingSeconds > 0) {
                delay(ONE_SECOND_MILLIS)
                updateUiState {
                    copy(remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0))
                }
            }
        }
    }

    private fun showLoginError(error: Error, userType: UserType) {
        sendLoginResultEvent(userType, isSuccess = false, errorMessage = error.analyticsName())
        showError(error)
    }

    private fun showError(error: Error) {
        submittedOtpCode = null
        updateUiState { copy(isLoading = false) }
        emitSideEffect(OtpContract.Effect.ShowMessage(error.toUiText()))
    }

    private fun finishLogin(userType: UserType, displayName: String? = null) {
        sendLoginResultEvent(userType, isSuccess = true)
        updateUiState { copy(isLoading = false) }
        emitSideEffect(OtpContract.Effect.FinishLogin(displayName))
    }

    private fun sendLoginResultEvent(
        userType: UserType,
        isSuccess: Boolean,
        errorMessage: String = "",
    ) {
        sendEventUseCase(
            AppAnalyticsEvents.LoginResult(
                userType = userType.name.lowercase(),
                isSuccess = isSuccess,
                errorMessage = errorMessage,
            )
        )
    }

    private fun User.displayName(): String = name?.takeIf(String::isNotBlank) ?: username

    private fun Error.analyticsName(): String =
        (this as? Error.ServerError)?.errorMessage.orEmpty().ifBlank {
            javaClass.simpleName
        }

    private companion object {
        const val DEFAULT_OTP_EXPIRY_SECONDS = 120
        const val ONE_SECOND_MILLIS = 1_000L
    }
}
