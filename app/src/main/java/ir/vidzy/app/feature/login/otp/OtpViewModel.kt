package ir.vidzy.app.feature.login.otp

import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.mvi.MviViewModel
import ir.vidzy.app.R
import ir.vidzy.app.mapper.toUiText
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.usecase.authentication.*
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import kotlinx.coroutines.*
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class OtpViewModel
@Inject
constructor(
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val confirmParentOtpCodeUseCase: ConfirmParentOtpCodeUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val sendEventUseCase: ISendEventUseCase,
) :
    MviViewModel<OtpContract.State, OtpContract.Action, OtpContract.Effect>(
        initialUiState = OtpContract.State()
    ) {

    private var timerJob: Job? = null
    private var deviceId: String? = null

    init {
        loadFirebaseToken()
    }

    override fun onAction(action: OtpContract.Action) {
        when (action) {
            is OtpContract.Action.InitializeOtpSession ->
                initializeOtpScreen(phoneNumber = action.phoneNumber)

            is OtpContract.Action.OtpCodeChanged -> updateOtpCodeField(otpCode = action.otpCode)

            OtpContract.Action.SubmitOtp -> submitOtp()

            OtpContract.Action.ResendOtpClicked -> resendOtp()

            OtpContract.Action.BackClicked -> emitSideEffect(OtpContract.Effect.NavigateBack)

            OtpContract.Action.EditPhoneNumberClicked ->
                emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
        }
    }

    private fun loadFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                deviceId = task.result
            }
        }
    }

    private fun initializeOtpScreen(phoneNumber: String) {
        if (phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        if (uiState.value.phoneNumber == phoneNumber && uiState.value.remainingSeconds > 0) {
            return
        }

        updateUiState { copy(phoneNumber = phoneNumber, otpCode = "", hasOtpError = false) }
        resetAndStartTimer()
    }

    private fun updateOtpCodeField(otpCode: String) {
        val limitedOtpCode = otpCode.filter { it.isDigit() }.take(OTP_CODE_LENGTH)
        if (limitedOtpCode == uiState.value.otpCode) return

        updateUiState { copy(otpCode = limitedOtpCode, hasOtpError = false) }

        if (limitedOtpCode.length == OTP_CODE_LENGTH) {
            confirmParentOtpCode(limitedOtpCode)
        }
    }

    private fun submitOtp() {
        val currentState = uiState.value
        val validationMessage = getOtpValidationError(currentState.otpCode)
        if (validationMessage != null) {
            updateUiState { copy(hasOtpError = true) }
            emitSideEffect(OtpContract.Effect.ShowMessage(validationMessage))
            return
        }

        confirmParentOtpCode(currentState.otpCode)
    }

    private fun getOtpValidationError(otpCode: String): UiText? {
        return when {
            otpCode.isEmpty() -> UiText.StringResource(R.string.login_otp_code_error_empty)

            otpCode.length < OTP_CODE_LENGTH ->
                UiText.StringResource(R.string.login_otp_code_error_short)

            else -> null
        }
    }

    private fun confirmParentOtpCode(otpCode: String) {
        val currentState = uiState.value
        if (currentState.isLoading) return

        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        updateUiState { copy(isLoading = true) }

        viewModelScope.launch {
            when (val result = confirmParentOtpCodeUseCase(otpCode, currentState.phoneNumber)) {
                is Result.Success -> {
                    sendEventUseCase(AppAnalyticsEvents.VerifyOtp)
                    resolveLoginAfterParentOtpVerified()
                }

                is Result.Error -> {
                    sendLoginResultEvent(UserType.PARENT, false, result.error.message.orEmpty())
                    showError(result.error)
                }
            }
        }
    }

    private suspend fun resolveLoginAfterParentOtpVerified() {
        when (val result = getAuthorizedChildrenUseCase()) {
            is Result.Success -> continueLoginWithAuthorizedChildren(result.data)

            is Result.Error -> {
                when (result.error) {
                    Error.EmptyResult -> {
                        sendLoginResultEvent(userType = UserType.PARENT, isSuccess = true)
                        finishLoginSuccessfully()
                    }

                    else -> {
                        sendLoginResultEvent(UserType.PARENT, false, result.error.message.orEmpty())
                        showError(result.error)
                    }
                }
            }
        }
    }

    private fun continueLoginWithAuthorizedChildren(children: List<User>) {
        when (children.size) {
            0 -> {
                sendLoginResultEvent(userType = UserType.PARENT, isSuccess = true)
                finishLoginSuccessfully()
            }

            1 -> autoLoginSingleAuthorizedChild(children.first())
            else -> {
                updateUiState { copy(isLoading = false) }
                emitSideEffect(OtpContract.Effect.NavigateToSelectChild(children))
            }
        }
    }

    private fun autoLoginSingleAuthorizedChild(child: User) {
        sendEventUseCase(AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL))
        viewModelScope.launch {
            when (val result = loginAuthorizedChildUseCase(child.ssoId, deviceId)) {
                is Result.Success -> {
                    sendLoginResultEvent(userType = UserType.CHILD, isSuccess = true)
                    finishLoginSuccessfully()
                }

                is Result.Error -> {
                    sendLoginResultEvent(
                        userType = UserType.CHILD,
                        isSuccess = false,
                        errorMessage = result.error.message ?: "",
                    )
                    showError(result.error)
                }
            }
        }
    }

    private fun resendOtp() {
        val currentState = uiState.value
        if (currentState.isLoading) return

        if (currentState.remainingSeconds > 0) {
            emitSideEffect(
                OtpContract.Effect.ShowMessage(UiText.StringResource(R.string.please_wait))
            )
            return
        }

        if (currentState.phoneNumber.isBlank()) {
            emitSideEffect(OtpContract.Effect.NavigateToPhoneNumber)
            return
        }

        updateUiState { copy(isLoading = true) }

        viewModelScope.launch {
            when (val result = requestParentOtpUseCase(currentState.phoneNumber)) {
                is Result.Success -> {
                    sendEventUseCase(AppAnalyticsEvents.RequestOtp)
                    updateUiState { copy(isLoading = false) }
                    resetAndStartTimer()
                    emitSideEffect(OtpContract.Effect.StartListeningForOtp)
                }

                is Result.Error -> showError(result.error)
            }
        }
    }

    private fun resetAndStartTimer() {
        timerJob?.cancel()
        updateUiState {
            copy(otpCode = "", remainingSeconds = SEND_OTP_CODE_LIMIT, hasOtpError = false)
        }

        timerJob = viewModelScope.launch {
            while (uiState.value.remainingSeconds > 0) {
                delay(ONE_SECOND_MILLIS.milliseconds)
                updateUiState { copy(remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)) }
            }
        }
    }

    private fun showError(error: Error) {
        updateUiState { copy(isLoading = false) }
        emitSideEffect(OtpContract.Effect.ShowMessage(error.toUiText()))
    }

    private fun finishLoginSuccessfully() {
        updateUiState { copy(isLoading = false) }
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

    companion object {
        private const val OTP_CODE_LENGTH = 6
        private const val SEND_OTP_CODE_LIMIT = 120
        private const val ONE_SECOND_MILLIS = 1000L
    }
}
