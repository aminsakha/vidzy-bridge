package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.auth.GetAuthorizedChildrenUseCase
import ir.kidzyland.domain.usecases.auth.GetSavesMobileNumberUseCase
import ir.kidzyland.domain.usecases.auth.LoginAuthorizedChildUseCase
import ir.kidzyland.domain.usecases.auth.RequestOTPForParentUseCase
import ir.kidzyland.domain.usecases.auth.VerifyOtpForParentUseCase
import ir.kidzyland.domain.usecases.base_info.GetAboutUsContentUseCase
import ir.kidzyland.domain.usecases.base_info.GetPrivacyPolicyContentUseCase
import ir.kidzyland.story.R

import ir.kidzyland.story.model.profile.UserUiModel
import ir.kidzyland.story.model.profile.toPresentation
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.view.utils.extension.onlyContainNumber
import ir.kidzyland.story.view.utils.extension.toErrorEvent
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val requestOTPForParent: RequestOTPForParentUseCase,
    private val loginAuthorizedChild: LoginAuthorizedChildUseCase,
    private val verifyOtpForParent: VerifyOtpForParentUseCase,
    private val getSavesMobileNumber: GetSavesMobileNumberUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getAboutUsContentUseCase: GetAboutUsContentUseCase,
    private val getPrivacyPolicyContentUseCase: GetPrivacyPolicyContentUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val OTP_CODE_LENGTH = 6

        private const val SEND_OTP_CODE_LIMIT = 120 // 2 minutes

        var userRegisterStartTime: Long = 0
    }

    enum class LoginState {
        SHOW_LOGIN_INFO,
        ENTER_PHONE_NUM,
        DEPENDENT_USERS_LOGIN,
        VALIDATE_OTP_CODE,
        SUCCESSFUL_LOGIN,
        ABOUT_US,
        PRIVACY_POLICY
    }

    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private var sendOtpAgainTimerJob: Job? = null

    val dependentUsers: MutableLiveData<MutableList<UserUiModel>> = MutableLiveData()
    var ssoId: Long = 0
        private set
    var mobileNumber = ""
    val otpCode = MutableLiveData("")

    private var deviceId = ""

    fun setUserData(ssoId: Long) {
        this.ssoId = ssoId
    }

    // timer
    var secondsToSendCodeAgain = 0
    val timerUpdated: MutableLiveData<Int> = MutableLiveData()
    val clearOtpView: MutableLiveData<Boolean> = MutableLiveData()

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    val avatars: MutableLiveData<MutableList<String>> = MutableLiveData()

    private var backPressedDisabled = MutableLiveData<Boolean>()

    val startListeningForOtp: MutableLiveData<Boolean> = MutableLiveData()
    val retrievedOtpCode: MutableLiveData<String> = MutableLiveData()

    // errors
    val mobileError: MutableLiveData<Boolean> = MutableLiveData()

    init {
        getFirebaseToken()
        showLoginInfo()
        dependentUsers.value = arrayListOf()
        getSavedLoggedInData()

        getAboutUsText()
        getPrivacyPolicyText()

        avatars.value = arrayListOf()
    }


    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            getSavesMobileNumber()?.let {
                mobileNumber = it
            }
        }
    }

    // navigation through fragments
    private fun showDependentUsersLogin() {
        changeLoginState(LoginState.DEPENDENT_USERS_LOGIN)
    }

    fun isEnterPhoneNumState(): Boolean = currentState.value == LoginState.ENTER_PHONE_NUM
    fun isLoginInfoState(): Boolean = currentState.value == LoginState.SHOW_LOGIN_INFO

    private fun showLoginInfo() {
        changeLoginState(LoginState.SHOW_LOGIN_INFO)
    }

    fun showEnterPhoneNum() {
        secondsToSendCodeAgain = 0
        changeLoginState(LoginState.ENTER_PHONE_NUM)
        userRegisterStartTime = System.currentTimeMillis()
    }

    fun isDependentUsersState(): Boolean = currentState.value == LoginState.DEPENDENT_USERS_LOGIN


    private fun isValidateOtpState(): Boolean = currentState.value == LoginState.VALIDATE_OTP_CODE

    private fun showValidateOtp() {
        otpCode.value = ""
        changeLoginState(LoginState.VALIDATE_OTP_CODE)
    }

    fun isAboutUsState(): Boolean = currentState.value == LoginState.ABOUT_US

    fun showAboutUs() {
        eventManager.clickOnAboutUs()
        changeLoginState(LoginState.ABOUT_US)
    }

    fun isPrivacyState(): Boolean = currentState.value == LoginState.PRIVACY_POLICY

    fun showPrivacyPolicy() {
        eventManager.clickOnPrivacyPolicy()
        changeLoginState(LoginState.PRIVACY_POLICY)
    }

    private fun showSuccessLogin() {
        changeLoginState(LoginState.SUCCESSFUL_LOGIN)
        disableBackPressed()
    }

    private fun changeLoginState(newState: LoginState) {
        currentState.value?.let {
            lastStates.add(it)
        }
        currentState.value = newState
    }

    fun backToTheLastState() {
        if (currentState.value == LoginState.ENTER_PHONE_NUM) {
            sendBackPressedOnMobileEntryPageEvent()
        }

        if (isValidateOtpState())
            secondsToSendCodeAgain = 0

        currentState.value = lastStates.last()
        lastStates.removeAt(lastStates.lastIndex)
    }

    private fun disableBackPressed() {
        backPressedDisabled.value = true
    }

    fun isBackPressedDisabled(): Boolean = backPressedDisabled.value == true

    // Validators
    private fun isMobileNumberValid(): Boolean {
        when {
            TextUtils.isEmpty(mobileNumber) -> {
                errorEvent.value = R.string.login_mobile_error_empty.toErrorEvent()
                sendEmptyMobileNumberErrorEvent()
            }

            !mobileNumber.startsWith("09") -> {
                errorEvent.value = R.string.login_mobile_error_without_zero.toErrorEvent()
                sendEnterMobileNumberWith09ErrorEvent()
            }

            mobileNumber.length < MOBILE_NUMBER_LENGTH -> {
                errorEvent.value = R.string.login_mobile_error_short.toErrorEvent()
                sendEnterCompleteMobileNumberErrorEvent()
            }

            !mobileNumber.onlyContainNumber() -> {
                errorEvent.value = R.string.login_mobile_error_not_number.toErrorEvent()
                sendLetterInMobileNumberErrorEvent()
            }

            else -> {
                mobileError.value = false
                return true
            }
        }

        mobileError.value = true
        return false
    }

    fun clearFields() {
        // because it called each time view created
        errorEvent.value = ErrorEvent(text = "")
    }

    fun setRetrievedOtpCode(code: String) {
        retrievedOtpCode.value = code
    }

    /**
     * Login api
     */
    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            when (
                val result = mobileNumber.let {
                    getAuthorizedChildrenUseCase()
                }) {
                is Result.Success -> {
                    resetAndStartTimer()
                    when {
                        result.data.size == 1 -> {
                            val child = result.data[0]
                            ssoId = child.ssoId
                            childLogin()
                        }

                        else -> {
                            dependentUsers.value = result.data.map { dependentUser ->
                                dependentUser.toPresentation()
                            }.toMutableList()
                            showDependentUsersLogin()
                            loginAsOnlyChildEvent()
                            stopLoading()
                        }
                    }
                }

                is Result.Error -> {
                    stopLoading()
                    when (result.error) {
                        Error.EmptyResult -> {
                            loginAsAdultEvent()
                            showSuccessLogin()
                        }

                        else -> errorEvent.value = result.error.toEvent()
                    }
                }
            }
        }
    }

    fun requestOtpForParent() {
        if (!isMobileNumberValid() || !canSendCodeAgain()) {
            return
        }
        if (isLoading()) {
            return
        }
        startLoading()
        viewModelScope.launch {
            startListeningForOtp.value = true
            when (
                val result =
                    requestOTPForParent(
                        mobileNumber = mobileNumber
                    ).also {
                        stopLoading()
                    }
            ) {
                is Result.Success -> {
                    sendMobileNumberEvent()
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer(result.data.expiresIn)
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    fun verifyOtpForParent() {
        val code = otpCode.value.orEmpty()
        if (!isOTPCodeValid(code)) {
            return
        }

        if (isLoading()) {
            return
        }
        sendOtpCodeEvent()
        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    verifyOtpForParent(
                        mobileNumber = mobileNumber,
                        code = code
                    )
            ) {
                is Result.Success -> {
                    sendConfirmOTPCode()
                    getAuthorizedChildren()
                }

                is Result.Error -> {
                    stopLoading()
                    errorEvent.value = result.error.toEvent()
                    sendWrongOrExpiredOTPCodeErrorEvent()
                }
            }
        }
    }


    fun childLogin() {
        startLoading()
        viewModelScope.launch {
            when (
                val result =
                    loginAuthorizedChild(
                        ssoId = ssoId,
                        deviceId = deviceId
                    )
            ) {
                is Result.Success -> {
                    getTokenEvent()
                    showSuccessLogin()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
            stopLoading()
        }
    }

    private fun canSendCodeAgain(): Boolean {
        return if (secondsToSendCodeAgain <= 0) {
            true
        } else {
            errorEvent.value = ErrorEvent(textRes = R.string.please_wait)
            false
        }
    }

    private fun resetAndStartTimer(expiresInSec: Int = SEND_OTP_CODE_LIMIT) {
        // reset send again timer
        clearOtpView.value = true
        secondsToSendCodeAgain = expiresInSec
        timerUpdated.value = secondsToSendCodeAgain
        startSendAgainTimer()
    }

    private fun startSendAgainTimer() {
        sendOtpAgainTimerJob?.cancel()
        sendOtpAgainTimerJob = viewModelScope.launch {
            while (secondsToSendCodeAgain > 0) {
                delay(1000)
                secondsToSendCodeAgain -= 1
                timerUpdated.value = secondsToSendCodeAgain
            }
        }
    }

    @VisibleForTesting
    internal fun isOTPCodeValid(code: String = otpCode.value.orEmpty()): Boolean {
        when {
            TextUtils.isEmpty(code) -> {
                errorEvent.value = R.string.login_otp_code_error_empty.toErrorEvent()
                sendEmptyOTPCodeErrorEvent()
            }

            code.length < OTP_CODE_LENGTH -> {
                errorEvent.value = R.string.login_otp_code_error_short.toErrorEvent()
                sendEnterCompleteOTPCodeErrorEvent()
            }

            else -> {
                return true
            }
        }

        return false
    }

    /**
     * About Us & Privacy Policy
     */

    fun isAboutTextEmpty(): Boolean {
        return if (TextUtils.isEmpty(aboutUsText.value)) {
            getAboutUsText()
            true
        } else {
            false
        }
    }

    fun getAboutText(): String? = aboutUsText.value

    private fun getAboutUsText() {
        viewModelScope.launch {
            when (val result = getAboutUsContentUseCase()) {
                is Result.Success -> aboutUsText.value = result.data
                else -> {}
            }
        }
    }

    fun isPrivacyTextEmpty(): Boolean = TextUtils.isEmpty(privacyText.value)

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = getPrivacyPolicyContentUseCase()) {
                is Result.Success -> privacyText.value = result.data
                else -> {}
            }
        }
    }


    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let {
                    deviceId = it
                }
            }
        }
    }

    /**
     *  send events methods
     */

    private fun sendMobileNumberEvent() {
        eventManager.sendMobileNumber()
    }

    fun selectChildToLogin() {
        eventManager.selectChildToLoginEvent()
    }

    private fun sendOtpCodeEvent() {
        eventManager.sendOtpCode()
    }

    private fun getTokenEvent() {
        eventManager.getToken()
    }

    fun sendLoginReasonDismissedEvent(
    ) {
        eventManager.loginReasonDismissed()
    }

    fun sendLoginReasonOpenEvent() {
        eventManager.loginReasonOpen()
    }

    fun sendLoginReasonRegisterClickedEvent() {
        eventManager.loginReasonRegisterClicked()
    }

    private fun sendEmptyMobileNumberErrorEvent() {
        eventManager.mobileNumberError("emptyMobileNumberError")
    }

    private fun sendEnterCompleteMobileNumberErrorEvent() {
        eventManager.mobileNumberError("enterCompleteMobileNumberError")
    }

    private fun sendEnterMobileNumberWith09ErrorEvent() {
        eventManager.mobileNumberError("enterMobileNumberWith09Error")
    }

    private fun sendLetterInMobileNumberErrorEvent() {
        eventManager.mobileNumberError("letterInMobileNumberError")
    }

    private fun sendBackPressedOnMobileEntryPageEvent() {
        eventManager.backPressedOnMobileEntryPage()
    }

    private fun sendEmptyOTPCodeErrorEvent() {
        eventManager.emptyOTPCodeError()
    }

    private fun sendEnterCompleteOTPCodeErrorEvent() {
        eventManager.enterCompleteOTPCodeError()
    }

    private fun sendWrongOrExpiredOTPCodeErrorEvent() {
        eventManager.wrongOrExpiredOTPCodeError()
    }

    private fun sendUserRegisterDurationEvent() {
        eventManager.userRegisterDurationEvent(
            calculateTimeDifference(userRegisterStartTime, System.currentTimeMillis())
        )
    }

    fun sendOTPCodeAgainEvent() {
        eventManager.sendOTPCodeAgain()
    }

    private fun sendConfirmOTPCode() {
        eventManager.confirmOTPCode()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    private fun loginAsAdultEvent() {
        eventManager.loginAsAdult()
    }

    private fun loginAsOnlyChildEvent() {
        eventManager.loginAsOnlyChild()
    }

    fun selectFromChildrenEvent() {
        eventManager.selectFromChildren()
    }
}
