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
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.domain.usecases.auth.RequestOTPForParentUseCase
import ir.kidzyland.domain.usecases.auth.VerifyOtpForParentUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.login.device.FirebaseInstallationIdProvider
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData
import ir.kidzyland.story.util.compose.toUiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class OtpViewModel
@Inject
constructor(
    private val requestOtpForParentUseCase: RequestOTPForParentUseCase,
    private val verifyOtpForParentUseCase: VerifyOtpForParentUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val firebaseInstallationIdProvider: FirebaseInstallationIdProvider,
    private val sendEventUseCase: ISendEventUseCase,
) : MviViewModel<OtpContract.State, OtpContract.Action, OtpContract.Effect>(
    initialUiState = OtpContract.State()
) {
    private var timerJob: Job? = null
    override fun onAction(action: OtpContract.Action) {
        when (action) {
            is OtpContract.Action.InitializeOtpSession -> initializeOtpSession(action)
            is OtpContract.Action.OtpCodeChanged -> updateOtpCode(action.otpCode)
            OtpContract.Action.SubmitClicked -> submitOtp()
            OtpContract.Action.ResendClicked -> resendOtp()
            OtpContract.Action.BackClicked,
            OtpContract.Action.EditPhoneNumberClicked ->
                emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            OtpContract.Action.AboutUsClicked ->
                emitSideEffect(OtpContract.Effect.NavigateToAboutUs)
            OtpContract.Action.PrivacyPolicyClicked ->
                emitSideEffect(OtpContract.Effect.NavigateToPrivacyPolicy)
        }
    }

    private fun initializeOtpSession(action: OtpContract.Action.InitializeOtpSession) {
        if (action.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        val state = uiState.value
        if (state.phoneNumber == action.phoneNumber && state.isSessionInitialized) {
            return
        }

        updateUiState {
            copy(
                phoneNumber = action.phoneNumber,
                otpCode = "",
                isSessionInitialized = false,
                hasOtpError = false,
                isLoading = false,
                canSubmit = false,
                canResend = false,
            )
        }
        startCountdown(action.expiresInSeconds.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS)
    }

    private fun updateOtpCode(otpCode: String) {
        if (uiState.value.isLoading) return
        val sanitizedCode = otpCode.filter(Char::isDigit).take(OTP_CODE_LENGTH)
        if (sanitizedCode == uiState.value.otpCode) return
        updateUiState {
            copy(
                otpCode = sanitizedCode,
                hasOtpError = false,
                canSubmit = sanitizedCode.length == OTP_CODE_LENGTH,
            )
        }
        if (sanitizedCode.length == OTP_CODE_LENGTH) confirmOtp(sanitizedCode)
    }

    private fun submitOtp() {
        val currentState = uiState.value
        if (currentState.isLoading) return
        if (currentState.otpCode.length != OTP_CODE_LENGTH) {
            updateUiState { copy(hasOtpError = true, canSubmit = false) }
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
        if (currentState.isLoading) return
        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        updateUiState {
            copy(
                isLoading = true,
                hasOtpError = false,
                canSubmit = false,
                canResend = false,
            )
        }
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
        when (children.size) {
            0 -> finishLogin(UserType.PARENT)
            1 -> autoLoginAuthorizedChild(children.first())
            else -> {
                updateUiState {
                    copy(
                        isLoading = false,
                        canSubmit = otpCode.length == OTP_CODE_LENGTH,
                        canResend = isSessionInitialized && remainingSeconds <= 0,
                    )
                }
                emitSideEffect(
                    OtpContract.Effect.NavigateToSelectChild(
                        children.map { child -> child.toNavigationData() }
                    )
                )
            }
        }
    }

    private fun autoLoginAuthorizedChild(child: User) {
        viewModelScope.launch {
            val installationId = firebaseInstallationIdProvider.getInstallationId().orEmpty()
            when (val result = loginAuthorizedChildUseCase(child.ssoId, installationId)) {
                is Result.Success -> finishLogin(UserType.CHILD)
                is Result.Error -> showLoginError(result.error, UserType.CHILD)
            }
        }
    }

    private fun resendOtp() {
        val currentState = uiState.value
        if (
            !currentState.isSessionInitialized ||
                currentState.isLoading ||
                currentState.remainingSeconds > 0
        ) {
            return
        }
        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        updateUiState { copy(isLoading = true, canSubmit = false, canResend = false) }
        viewModelScope.launch {
            when (val result = requestOtpForParentUseCase(currentState.phoneNumber)) {
                is Result.Success -> {
                    val expiresInSeconds =
                        result.data.expiresIn.takeIf { it > 0 } ?: DEFAULT_OTP_EXPIRY_SECONDS
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    updateUiState {
                        copy(
                            isLoading = false,
                            otpCode = "",
                            hasOtpError = false,
                            canSubmit = false,
                        )
                    }
                    startCountdown(expiresInSeconds)
                    emitSideEffect(OtpContract.Effect.StartListeningForOtp)
                }
                is Result.Error -> showError(result.error)
            }
        }
    }

    private fun startCountdown(seconds: Int) {
        timerJob?.cancel()
        val initialRemainingSeconds = seconds.coerceAtLeast(0)
        updateUiState {
            copy(
                isSessionInitialized = true,
                remainingSeconds = initialRemainingSeconds,
                formattedCountdown = formatCountdown(initialRemainingSeconds),
                canResend = initialRemainingSeconds <= 0 && !isLoading,
            )
        }
        timerJob = viewModelScope.launch {
            while (uiState.value.remainingSeconds > 0) {
                delay(ONE_SECOND_MILLIS.milliseconds)
                updateUiState {
                    val nextRemainingSeconds = (this.remainingSeconds - 1).coerceAtLeast(0)
                    copy(
                        remainingSeconds = nextRemainingSeconds,
                        formattedCountdown = formatCountdown(nextRemainingSeconds),
                        canResend = nextRemainingSeconds <= 0 && !isLoading,
                    )
                }
            }
        }
    }

    private fun showLoginError(error: Error, userType: UserType) {
        sendLoginResultEvent(userType, isSuccess = false, errorMessage = error.analyticsName())
        showError(error)
    }

    private fun showError(error: Error) {
        updateUiState {
            copy(
                isLoading = false,
                canSubmit = otpCode.length == OTP_CODE_LENGTH,
                canResend = isSessionInitialized && remainingSeconds <= 0,
            )
        }
        emitSideEffect(OtpContract.Effect.ShowMessage(error.toUiText()))
    }

    private fun finishLogin(userType: UserType) {
        sendLoginResultEvent(userType, isSuccess = true)
        updateUiState {
            copy(
                isLoading = false,
                canSubmit = otpCode.length == OTP_CODE_LENGTH,
                canResend = isSessionInitialized && remainingSeconds <= 0,
            )
        }
        emitSideEffect(OtpContract.Effect.FinishLogin)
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

    private fun User.toNavigationData(): AuthorizedChildNavigationData =
        AuthorizedChildNavigationData(
            ssoId = ssoId,
            name = name,
            username = username,
            avatar = avatar,
        )

    private fun formatCountdown(remainingSeconds: Int): String =
        "%02d : %02d".format(remainingSeconds / 60, remainingSeconds % 60)

    private fun Error.analyticsName(): String =
        (this as? Error.ServerError)?.errorMessage.orEmpty().ifBlank {
            javaClass.simpleName
        }

    private companion object {
        const val OTP_CODE_LENGTH = 6
        const val DEFAULT_OTP_EXPIRY_SECONDS = 120
        const val ONE_SECOND_MILLIS = 1_000L
    }
}
