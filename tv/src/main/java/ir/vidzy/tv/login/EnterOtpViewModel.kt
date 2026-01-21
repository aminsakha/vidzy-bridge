package ir.vidzy.tv.login

import android.text.TextUtils
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.vidzy.app.tv.R
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.usecase.authentication.ConfirmParentOtpCodeUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import ir.vidzy.tv.coreUi.component.toast.KidzyToastModel
import ir.vidzy.tv.coreUi.component.toast.KidzyToastState
import ir.vidzy.tv.coreUi.ext.onData
import ir.vidzy.tv.coreUi.ext.onError
import ir.vidzy.tv.coreUi.viewModel.BaseViewModel
import ir.vidzy.tv.coreUi.viewModel.UiState
import ir.vidzy.tv.coreUi.viewModel.loadResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EnterOtpViewModel @Inject constructor(
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val confirmParentOtpCodeUseCase: ConfirmParentOtpCodeUseCase,
    private val eventManager: EventManager
) : BaseViewModel<EnterOtpViewModel.State, EnterOtpViewModel.Event>(State()) {

    companion object {
        private const val OTP_CODE_LENGTH = 6
    }

    data class State(
        val confirmOtpState: UiState<Unit> = UiState.NotLoaded,
        val requestOtpState: UiState<Int> = UiState.NotLoaded,
        val mobileNumber: String = "",
        val otpCode: String = "",
        val isValidateOtpState: Boolean = false,
        val isUserExists: Boolean = false,
        val secondsToSendCodeAgain: Int = 0,
        val timerUpdated: Int = 0,
        val clearOtpView: Boolean = false,
        val startListeningForOtp: Boolean = false,
    ) {

        val canSendCodeAgain: Boolean
            get() = secondsToSendCodeAgain <= 0

    }

    sealed interface Event {
        data class Toast(val message: KidzyToastModel) : Event
        data object NavigateToSelectChildScreen : Event
        data object NavigateToProfileScreen : Event
    }

    private var timerJob: Job? = null

    fun setMobileNumberAndOtpTimer(mobileNumber: String, otpTimer: Int) {
        if (currentState.mobileNumber.isNotEmpty()) return

        setState {
            copy(
                mobileNumber = mobileNumber,
                secondsToSendCodeAgain = otpTimer,
                timerUpdated = otpTimer
            )
        }
        startSendAgainTimer()
    }

    fun setOtpCode(code: String) {
        setState { copy(otpCode = code) }
    }

    /**
     * Confirm OTP code
     */

    private fun isOTPCodeValid(): Boolean {
        when {
            TextUtils.isEmpty(currentState.otpCode) -> {
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            textRes = R.string.login_otp_code_error_empty,
                            state = KidzyToastState.Error
                        )
                    )
                )
            }

            currentState.otpCode.length < OTP_CODE_LENGTH -> {
                sendEvent(
                    Event.Toast(
                        KidzyToastModel(
                            textRes = R.string.login_otp_code_error_short,
                            state = KidzyToastState.Error
                        )
                    )
                )
            }

            else -> {
                return true
            }
        }

        return false
    }

    fun confirmParentOtpCode() {

        if (!isOTPCodeValid())
            return

        if (currentState.otpCode.isEmpty()) {
            sendEvent(
                Event.Toast(
                    KidzyToastModel(
                        textRes = R.string.login_empty_otp_error,
                        state = KidzyToastState.Error
                    )
                )
            )
            return
        }

        loadResult(
            state = currentState.confirmOtpState,
            call = {
                confirmParentOtpCodeUseCase(
                    currentState.otpCode, currentState.mobileNumber
                )
            },
            result = {
                setState { copy(confirmOtpState = it) }
                it.onData {
                    sendEvent(Event.NavigateToSelectChildScreen)
                    sendSuccessOtpEvent()
                }
                it.onError { e ->
                    sendEvent(
                        Event.Toast(
                            KidzyToastModel(
                                text = e.error.message,
                                state = KidzyToastState.Error
                            )
                        )
                    )
                }
            }
        )
    }

    fun sendCodeAgain() {
        requestOtpForParent()
    }

    private fun requestOtpForParent() {
        loadResult(
            state = currentState.requestOtpState,
            call = {
                requestParentOtpUseCase(currentState.mobileNumber)
            },
            result = {
                setState { copy(requestOtpState = it) }
                it.onData {
                    setState { copy(requestOtpState = UiState.Data(it)) }
                    sendOtpCodeEvent()
                    resetAndStartTimer()
                }
                it.onError { e ->
                    when (e.error) {
                        is Error.TestUser -> {
                            sendEvent(Event.NavigateToProfileScreen)
                        }

                        else -> {
                            sendEvent(
                                Event.Toast(
                                    KidzyToastModel(
                                        text = e.error.message,
                                        state = KidzyToastState.Error
                                    )
                                )
                            )
                        }
                    }
                }
            }
        )
    }

    private fun resetAndStartTimer() {
        val newTime = (currentState.requestOtpState as? UiState.Data)?.data ?: return

        setState {
            copy(
                clearOtpView = true,
                secondsToSendCodeAgain = newTime,
                timerUpdated = newTime
            )
        }
        startSendAgainTimer()
    }

    private fun startSendAgainTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (currentState.secondsToSendCodeAgain > 0) {
                delay(1000)
                setState {
                    copy(
                        secondsToSendCodeAgain = secondsToSendCodeAgain - 1,
                        timerUpdated = secondsToSendCodeAgain - 1
                    )
                }
            }
        }
    }


    /**
     *  send events methods
     */
    private fun sendSuccessOtpEvent() {
        eventManager.sendSuccessOtp()
    }

    private fun sendOtpCodeEvent() {
        eventManager.sendOtpCode()
    }

}