package ir.vidzy.app.viewmodel

import android.os.Handler
import android.text.TextUtils
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.DependentUserModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.launch


class LoginViewModel @ViewModelInject constructor(
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val metricsEvent: MetricsEvent,
    private val firebaseEvent: FirebaseEvent
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 3
        private const val OTP_CODE_LENGTH = 6
        private const val MAX_DEPENDENT_USERS_COUNT = 5

        private const val SEND_OTP_CODE_LIMIT = 180 //3 minutes
    }


    enum class LoginState { ENTER_PHONE_NUM, DEPENDENT_USERS_LOGIN, ENTER_USER_DATA, VALIDATE_OTP_CODE, SUCCESSFUL_LOGIN, ABOUT_US, PRIVACY_POLICY }


    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private val handler = Handler()

    val dependentUsers: MutableLiveData<MutableList<DependentUserModel>> = MutableLiveData()
    var isNewUser: Boolean = true


    var mobileNumber = ""
    var username = ""
    var userAge = 1
    var userAvatar = ""
    var otpCode = ""

    private var isUserExists = false

    //timer
    var secondsToSendCodeAgain = 0
    val timerUpdated: MutableLiveData<Int> = MutableLiveData()
    val clearOtpView: MutableLiveData<Boolean> = MutableLiveData()

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    val avatars: MutableLiveData<MutableList<String>> = MutableLiveData()

    var backPressedDisabled = MutableLiveData<Boolean>()

    // errors
    val mobileError: MutableLiveData<Boolean> = MutableLiveData()
    val usernameError: MutableLiveData<Boolean> = MutableLiveData()

    init {
        dependentUsers.value = arrayListOf()
        showEnterPhoneNum()
        getSavedLoggedInData()

        getAboutUsText()
        getPrivacyPolicyText()

        avatars.value = arrayListOf()
        getAvatarsFromServer()
    }

    fun canCreateNewUser() = dependentUsers.value?.size!! <= MAX_DEPENDENT_USERS_COUNT

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            authRepositoryUseCase.getSavesMobileNumber()?.let {
                mobileNumber = it
            }

            authRepositoryUseCase.getSavesUserName()?.let { username = it }
        }
    }


    fun resetLoginProcess() {
        if (currentState.value == LoginState.SUCCESSFUL_LOGIN)
            return

        mobileNumber = ""
        username = ""
        userAvatar = ""
        userAge = 0
        lastStates = mutableListOf()
        currentState.value = LoginState.ENTER_PHONE_NUM
    }


    // navigation through fragments
    private fun showDependentUsersLogin() {
        changeLoginState(LoginState.DEPENDENT_USERS_LOGIN)
    }

    fun isEnterPhoneNumState(): Boolean = currentState.value == LoginState.ENTER_PHONE_NUM

    private fun showEnterPhoneNum() {
        secondsToSendCodeAgain = 0
        changeLoginState(LoginState.ENTER_PHONE_NUM)
    }

    fun isDependentUsersState(): Boolean = currentState.value == LoginState.DEPENDENT_USERS_LOGIN

    fun isEnterUserDataState(): Boolean = currentState.value == LoginState.ENTER_USER_DATA

    fun showEnterUserData() {
        isUserExists = false
        secondsToSendCodeAgain = 0
        changeLoginState(LoginState.ENTER_USER_DATA)
    }

    fun isValidateOtpState(): Boolean = currentState.value == LoginState.VALIDATE_OTP_CODE

    private fun showValidateOtp() {
        otpCode = ""
        changeLoginState(LoginState.VALIDATE_OTP_CODE)
    }

    fun isAboutUsState(): Boolean = currentState.value == LoginState.ABOUT_US

    fun showAboutUs() {
        metricsEvent.clickOnAboutUs()
        firebaseEvent.clickOnAboutUs()
        changeLoginState(LoginState.ABOUT_US)
    }

    fun isPrivacyState(): Boolean = currentState.value == LoginState.PRIVACY_POLICY

    fun showPrivacyPolicy() {
        metricsEvent.clickOnAboutUsOnPrivacy()
        firebaseEvent.clickOnAboutUsOnPrivacy()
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
        isUserExists = false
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
            }
            !mobileNumber.startsWith("09") -> {
                errorEvent.value = R.string.login_mobile_error_without_zero.toErrorEvent()
            }
            mobileNumber.length < MOBILE_NUMBER_LENGTH -> {
                errorEvent.value = R.string.login_mobile_error_short.toErrorEvent()
            }
            !mobileNumber.onlyContainNumber() -> {
                errorEvent.value = R.string.login_mobile_error_not_number.toErrorEvent()
            }
            else -> {
                mobileError.value = false
                return true
            }
        }

        mobileError.value = true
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
                usernameError.value = false
                return true
            }
        }

        usernameError.value = true
        return false
    }

    private fun isUserAgeValid(): Boolean {
        if (userAge == 0) {
            errorEvent.value = R.string.login_user_age_error.toErrorEvent()
            return false
        }
        return true
    }

    private fun isUserAvatarValid(): Boolean {
        if (userAvatar.isNullOrBlank()) {
            errorEvent.value = R.string.login_user_avatar_error.toErrorEvent()
            return false
        }
        return true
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


    /**
     * Login API
     */

    fun isUserExists() {
        if (!isUsernameValid() || !isMobileNumberValid())
            return

        if (noConnection())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            isUserExists = authRepositoryUseCase.isUserExists(mobileNumber, username)
            if (isUserExists) {
                // user exists, request for otp and go to validate code
                requestForOtp()
            } else {
                stopLoading()
                showEnterUserData()
            }
        }
    }


    fun getDependentUsers() {
        if (!isMobileNumberValid())
            return

        if (!hasConnection())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result = mobileNumber.let {
                authRepositoryUseCase.getDependentUsers(mobileNumber = it)
            }.also { stopLoading() }) {
                is Result.Success -> {
                    sendMobileNumberEvent()
                    if (result.data.isNullOrEmpty()) {
                        showEnterUserData()
                    } else {
                        dependentUsers.value = result.data.map { dependentUser ->
                            dependentUser.toPresentation()
                        }.toMutableList()

                        showDependentUsersLogin()
                    }
                }
                is Result.Error -> {
                    if (result.error is Error.TestUser) {
                        // show successful login
                        stopLoading()
                        showSuccessLogin()
                    } else {
                        errorEvent.value = result.error.toEvent()
                    }
                }
            }
        }
    }

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)


    fun sendOtpCode() {
        val newName = username
        if (!isNameOk(newName)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_name)
            return
        } else if (newName.onlyContainNumber()) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_number_error)
            return
        } else if (newName.containPhoneNumber()) {
            errorEvent.value =
                ErrorEvent(textRes = R.string.dialog_update_profile_mobile_number_error)
            return
        } else if (newName.containForbiddenNames()) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_admin_error)
            return
        }

        if (!isUserAgeValid() || !isMobileNumberValid() || !isUsernameValid() || !isUserAvatarValid())
            return

        if (!hasConnection())
            return

        if (isLoading())
            return

        startLoading()
        sendUserInfoEvent()
        requestForOtp()
    }

    fun requestForOtp() {
        if (!canSendCodeAgain())
            return
        val childUserName = when (isNewUser) {
            true -> {
                ""
            }
            else -> {
                username
            }
        }
        Logger.d("requestForOtp : childUserName $childUserName")
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.requestOTP(mobileNumber, childUserName)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    sendOtpCodeEvent()
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer()
                }
                is Result.Error -> errorEvent.value = result.error.toEvent()
            }
        }
    }

    fun confirmOtpCode() {
        if (!isOTPCodeValid())
            return

        if (!hasConnection())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.confirmOTP(
                    otpCode,
                    mobileNumber,
                    username,
                    userAge,
                    userAvatar,
                    isNewUser
                )) {
                is Result.Success -> {
                    getTokenEvent()
                    getFavouritesFromServerAndSaveInDb()
                }
                is Result.Error -> {
                    stopLoading()
                    errorEvent.value = result.error.toEvent()
                }
            }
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

    private fun resetAndStartTimer() {
        // reset send again timer
        clearOtpView.value = true
        secondsToSendCodeAgain = SEND_OTP_CODE_LIMIT
        timerUpdated.value = secondsToSendCodeAgain
        startSendAgainTimer()
    }

    private fun startSendAgainTimer() {
        handler.postDelayed(updateSendAgainTimer, 1000)
    }

    private val updateSendAgainTimer = Runnable {
        secondsToSendCodeAgain -= 1
        timerUpdated.value = secondsToSendCodeAgain
        if (secondsToSendCodeAgain > 0)
            startSendAgainTimer()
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
            when (val result = baseRepositoryUseCase.getAboutUsText()) {
                is Result.Success -> aboutUsText.value = result.data
            }
        }
    }

    fun isPrivacyTextEmpty(): Boolean = TextUtils.isEmpty(privacyText.value)

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getPrivacyText()) {
                is Result.Success -> privacyText.value = result.data
            }
        }
    }

    /**
     * Avatars
     */
    fun getAvatars(): MutableList<String> {
        return if (avatars.value.isNullOrEmpty()) {
            getAvatarsFromServer()
            mutableListOf()
        } else {
            avatars.value!!
        }
    }

    private fun getAvatarsFromServer() {
        if (!hasConnection())
            return
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getAvatarsForLogin()) {
                is Result.Success -> {
                    val avatarList = result.data.map { it.toPresentation() }.toMutableList()
                    avatars.value = avatarList
                }
                else -> {
                    avatars.value = arrayListOf()
                }
            }
        }
    }

    private fun getFavouritesFromServerAndSaveInDb() {
        viewModelScope.launch {
            when (val response = videoRepositoryUseCase.getFavourites(pageNum = 1, pageSize = 100)) {
                is Result.Success -> {
                    val faves = response.data.map {
                        it.postId
                    }
                    videoRepositoryUseCase.insertAllFav(faves)
                }
                is Result.Error -> handleError(response.error)
            }
            stopLoading()
            showSuccessLogin()
        }
    }


    /**
     *  send events methods
     */

    fun sendOpenAppLoginModeEvent() {
        firebaseEvent.openAppLoginMode()
        metricsEvent.openAppLoginMode()
    }

    private fun sendMobileNumberEvent() {
        firebaseEvent.sendMobileNumber()
        metricsEvent.sendMobileNumber()
    }

    fun selectUserFromList() {
        firebaseEvent.selectUserFromList()
        metricsEvent.selectUserFromList()
    }

    private fun sendOtpCodeEvent() {
        firebaseEvent.sendOtpCode()
        metricsEvent.sendOtpCode()
    }

    private fun getTokenEvent() {
        firebaseEvent.getToken()
        metricsEvent.getToken()
    }

    private fun sendUserInfoEvent() {
        firebaseEvent.sendUserInfo()
        metricsEvent.sendUserInfo()
    }

}