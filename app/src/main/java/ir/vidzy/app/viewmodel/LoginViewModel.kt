package ir.vidzy.app.viewmodel

import android.os.Handler
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import ir.vidzy.app.R
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent


class LoginViewModel () : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 5
        private const val OTP_CODE_LENGTH = 6

        private const val SEND_OTP_CODE_LIMIT = 180 //3 minutes
    }


    enum class LoginState { ENTER_PHONE_NUM, ENTER_USER_DATA, VALIDATE_OTP_CODE, SUCCESSFUL_LOGIN, ABOUT_US ,PRIVACY_POLICY}


    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastState: LoginState? = null

    private val handler = Handler()

    var mobileNumber = ""
    var username = ""
    var userAge = 0
    var userAvatar = ""
    var otpCode = ""

    var secondsToSendCodeAgain = SEND_OTP_CODE_LIMIT

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    var backPressedDisabled = MutableLiveData<Boolean>()


    init {
        showEnterPhoneNum()
    }


    // navigation through fragments

    fun isEnterPhoneNumState() : Boolean = currentState.value == LoginState.ENTER_PHONE_NUM

    fun showEnterPhoneNum() {
        changeLoginState(LoginState.ENTER_PHONE_NUM)
    }

    fun showEnterUserData() {
        changeLoginState(LoginState.ENTER_USER_DATA)
    }

    private fun showValidateOtp() {
        otpCode = ""
        changeLoginState(LoginState.VALIDATE_OTP_CODE)
    }

    fun showAboutUs() {
        changeLoginState(LoginState.ABOUT_US)
    }
    fun showPrivacyPolicy() {
        changeLoginState(LoginState.PRIVACY_POLICY)
    }

    private fun showSuccessLogin() {
        changeLoginState(LoginState.SUCCESSFUL_LOGIN)
        disableBackPressed()
    }

    private fun changeLoginState(newState: LoginState) {
        lastState = currentState.value
        currentState.value = newState
    }

    fun backToTheLastState() {
        val tempState = currentState.value
        currentState.value = lastState
        lastState = tempState
    }


    private fun disableBackPressed() {
        backPressedDisabled.value = true
    }

    fun isBackPressedDisabled(): Boolean = backPressedDisabled.value == true

    // Validators
    internal fun isMobileNumberValid(): Boolean {
        when {
            TextUtils.isEmpty(mobileNumber) -> {
                errorEvent.value = R.string.login_mobile_error_empty.toErrorEvent()
            }
            !mobileNumber.startsWith("0") -> {
                errorEvent.value = R.string.login_mobile_error_without_zero.toErrorEvent()
            }
            mobileNumber.length < MOBILE_NUMBER_LENGTH -> {
                errorEvent.value = R.string.login_mobile_error_short.toErrorEvent()
            }
            else -> {
                return true
            }
        }

        return false
    }

    private fun isUsernameValid(): Boolean {
        when {
            TextUtils.isEmpty(username) -> {
                errorEvent.value = R.string.login_username_error_empty.toErrorEvent()
            }
            username.length < USERNAME_MIN_LENGTH -> {
                errorEvent.value = R.string.login_username_error_short.toErrorEvent()
            }
            else -> {
                return true
            }
        }

        return false
    }

    private fun isOTPCodeValid(): Boolean {
        when {
            TextUtils.isEmpty(otpCode) -> {
                errorEvent.value = R.string.login_otp_code_error_empty.toErrorEvent()
            }
            otpCode.length < OTP_CODE_LENGTH -> {
                errorEvent.value = R.string.login_otp_code_error_short.toErrorEvent()
            }
            else -> {
                return true
            }
        }

        return false
    }


    fun clearFields() {
        // because it called each time view created
        errorEvent.value = ErrorEvent(text = "")
    }

    fun sendOtpCode() {
        secondsToSendCodeAgain = SEND_OTP_CODE_LIMIT
        startSendAgainTimer()
    }

    fun canSendCodeAgain(): Boolean = secondsToSendCodeAgain <= 0

    private fun startSendAgainTimer() {
        handler.postDelayed(updateSendAgainTimer, 1000)
    }

    private val updateSendAgainTimer = Runnable {
        secondsToSendCodeAgain -= 1
        startSendAgainTimer()
    }
}