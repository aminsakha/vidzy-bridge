package ir.vidzy.app.viewmodel

import android.os.Handler
import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.DependentUserModel
import ir.vidzy.app.util.extension.*
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val vidzyPref: VidzyPreferences,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 3
        private const val OTP_CODE_LENGTH = 6
        private const val MAX_DEPENDENT_USERS_COUNT = 2

        private const val SEND_OTP_CODE_LIMIT = 120 //2 minutes
    }


    enum class LoginState { ENTER_PHONE_NUM, DEPENDENT_USERS_LOGIN, ENTER_USER_DATA, VALIDATE_OTP_CODE, SUCCESSFUL_LOGIN, ABOUT_US, PRIVACY_POLICY }


    /**
     * new log in parameters
     */
    var isInNewLoginFlow: Boolean
    private var parentToken: String = ""
    private var parentAccessToken: String = ""
    private var ssoId: Long = 0


    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private val handler = Handler()

    val dependentUsers: MutableLiveData<MutableList<DependentUserModel>> = MutableLiveData()
    private var isNewUser: Boolean = true


    var mobileNumber = ""
    var username = ""
    var userAge = 1
    var userAvatar = ""
    var otpCode = ""
    private var deviceId: String? = null

    private var isUserExists = false

    //timer
    var secondsToSendCodeAgain = 0
    val timerUpdated: MutableLiveData<Int> = MutableLiveData()
    val clearOtpView: MutableLiveData<Boolean> = MutableLiveData()

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    val avatars: MutableLiveData<MutableList<String>> = MutableLiveData()

    var backPressedDisabled = MutableLiveData<Boolean>()

    val startListeningForOtp: MutableLiveData<Boolean> = MutableLiveData()
    val retrivedOtpCode: MutableLiveData<String> = MutableLiveData()

    // errors
    val mobileError: MutableLiveData<Boolean> = MutableLiveData()
    val usernameError: MutableLiveData<Boolean> = MutableLiveData()

    // free subscription plan
    var isActivatedFreePlan: Boolean = false

    init {
        getFirebaseToken()

        dependentUsers.value = arrayListOf()
        showEnterPhoneNum()
        getSavedLoggedInData()

        getAboutUsText()
        getPrivacyPolicyText()

        avatars.value = arrayListOf()
        getAvatarsFromServer()

        isActivatedFreePlan = false

        isInNewLoginFlow = false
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

    fun canCreateNewUser(): Boolean {
        return dependentUsers.value?.let {
            it.size < MAX_DEPENDENT_USERS_COUNT
        } ?: kotlin.run { true }
    }

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            authRepositoryUseCase.getSavesMobileNumber()?.let {
                mobileNumber = it
            }

            authRepositoryUseCase.getSavesUserName()?.let {
                username = it
            }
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
        isNewUser = false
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
        isNewUser = true
        changeLoginState(LoginState.ENTER_USER_DATA)
    }

    fun isValidateOtpState(): Boolean = currentState.value == LoginState.VALIDATE_OTP_CODE

    private fun showValidateOtp() {
        otpCode = ""
        changeLoginState(LoginState.VALIDATE_OTP_CODE)
    }

    fun isAboutUsState(): Boolean = currentState.value == LoginState.ABOUT_US

    fun showAboutUs() {
        eventManager.clickOnAboutUs()
        changeLoginState(LoginState.ABOUT_US)
    }

    fun isPrivacyState(): Boolean = currentState.value == LoginState.PRIVACY_POLICY

    fun showPrivacyPolicy() {
        eventManager.clickOnAboutUsOnPrivacy()
        changeLoginState(LoginState.PRIVACY_POLICY)
    }

    private fun showSuccessLogin() {
        changeLoginState(LoginState.SUCCESSFUL_LOGIN)
        disableBackPressed()
    }

    public fun changeLoginState(newState: LoginState) {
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
                    when (result.error) {
                        is Error.TestUser -> {
                            // show successful login
                            stopLoading()
                            showSuccessLogin()
                        }
                        is Error.UpgradeNeed -> {
                            isInNewLoginFlow = true
                            requestOtpForParent(mobileNumber)
                        }
                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        }
    }

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)


    fun chooseNewUseFlow() {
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

        if (isLoading())
            return

        startLoading()
        sendUserInfoEvent()
        if (!isInNewLoginFlow) {
            requestForOtp()
        } else {
            createChild(userAge, newName, userAvatar, 0,parentToken,mobileNumber)
        }
    }

    private fun createChild(
        age: Int,
        nickname: String,
        avatar: String,
        gender: Int,
        parentIdToken: String,
        mobile: String
    ) {
        startLoading()
        viewModelScope.launch {
            val keyId = vidzyPref.keyId
            when (val result =
                authRepositoryUseCase.createChild(parentAccessToken, age, nickname, avatar, gender,keyId!!, parentIdToken, mobile)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    if (result.data)
                        isActivatedFreePlan = true

                    showSuccessLogin()
                }
                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    fun requestForOtpCode() {

        if (!canSendCodeAgain())
            return

        startListeningForOtp.value = true

        if (!isInNewLoginFlow) {
            requestForOtp()
        } else {
            requestOtpForParent(mobileNumber)
        }

    }

    fun requestForOtp() {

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

    fun setRetivedOtpCode(code: String) {
        retrivedOtpCode.value = code
    }

    fun confirmOtpCode() {
        if (!isOTPCodeValid())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result = authRepositoryUseCase.confirmOTP(
                otpCode,
                mobileNumber,
                username,
                userAge,
                userAvatar,
                isNewUser,
                deviceId
            )) {
                is Result.Success -> {

                    if (result.data)
                        isActivatedFreePlan = true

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


    /**
     *  send events methods
     */

    fun sendOpenAppLoginModeEvent() {
        eventManager.openAppLoginMode()
    }

    private fun sendMobileNumberEvent() {
        eventManager.sendMobileNumber()
    }

    fun selectUserFromList() {
        eventManager.selectUserFromList()
    }

    private fun sendOtpCodeEvent() {
        eventManager.sendOtpCode()
    }


    private fun sendUserInfoEvent() {
        eventManager.sendUserInfo()
    }


    private fun requestOtpForParent(parentPhoneNumber: String) {
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.requestOtpForParent(parentPhoneNumber, deviceId!!)) {
                is Result.Success -> {
                    sendOtpCodeEvent()
                    Log.d(
                        "dependentUserModel",
                        "getDependentUsers   : keyId    :   ${vidzyPref.keyId}"
                    )
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer()
                }
                is Result.Error -> errorEvent.value = result.error.toEvent()
            }
        }
    }

    fun confirmParentOtpCode() {
        startLoading()
        viewModelScope.launch {
            when (val response =
                authRepositoryUseCase.confirmParentOtpCode(otpCode, mobileNumber)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    parentToken = response.data.parentTokenId
                    parentAccessToken = response.data.parentAccessToken
                    response.data
                    getParentChildren()
                }
                is Result.Error -> {
                    errorEvent.value = response.error.toEvent()
                }
            }
        }
    }

    private fun getParentChildren() {
        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.getParentChildren(parentAccessToken).also { stopLoading() }) {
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

    fun clickOnChild(dependentUserModel: DependentUserModel) {
        if (!isInNewLoginFlow) {
            requestForOtp()
        } else {
            // log in
            childLogin(dependentUserModel.ssoId)
        }
    }

    private fun childLogin(ssoId: Long) {
        startLoading()
        viewModelScope.launch {
            when (val result = authRepositoryUseCase.childLogin(
                mobileNumber,
                parentToken,
                ssoId,
                false,
                deviceId!!
            ).also { stopLoading() }) {
                is Result.Success -> {
                    if (result.data)
                        isActivatedFreePlan = true

                    showSuccessLogin()
                }
                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    fun confirmOtp() {
        if (!isInNewLoginFlow) {
            confirmOtpCode()
        } else {
            confirmParentOtpCode()
        }
    }

    fun calculatePreviousState() {
        if (!isInNewLoginFlow) {
            backToTheLastState()
        } else {
            changeLoginState(LoginState.ENTER_PHONE_NUM)
        }
    }

}