package ir.vidzy.app.viewmodel

import android.os.Handler
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.UpdateInfoModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 3
        private const val OTP_CODE_LENGTH = 6
        private const val MAX_DEPENDENT_USERS_COUNT = 2

        private const val SEND_OTP_CODE_LIMIT = 120 //2 minutes
    }


    enum class LoginState { ENTER_PHONE_NUM, DEPENDENT_USERS_LOGIN, VALIDATE_OTP_CODE, SUCCESSFUL_LOGIN, ABOUT_US, PRIVACY_POLICY }


    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private val handler = Handler()

    val dependentUsers: MutableLiveData<MutableList<UserModel>> = MutableLiveData()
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

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val dataCleared: MutableLiveData<Boolean> = MutableLiveData()

    // errors
    val mobileError: MutableLiveData<Boolean> = MutableLiveData()


    init {
        getFirebaseToken()

        dependentUsers.value = arrayListOf()
        showEnterPhoneNum()
        getSavedLoggedInData()

        getAboutUsText()
        getPrivacyPolicyText()

        avatars.value = arrayListOf()
        getAvatarsFromServer()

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

    private fun changeLoginState(newState: LoginState) {
        currentState.value?.let {
            lastStates.add(it)
        }
        currentState.postValue(newState)
    }

    private fun backToTheLastState() {
        isUserExists = false
        secondsToSendCodeAgain = 0
        currentState.value = lastStates.last()
        lastStates.removeAt(lastStates.lastIndex)
    }

    private fun disableBackPressed() {
        backPressedDisabled.postValue(true)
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
     * Get children of parent in the new login flow
     */
    private fun getParentChildren() {
        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.getAuthorizedChildren(isLoginProcess = true)) {
                is Result.Success -> {
                    sendGetChildrenEvent()
                    handleAuthorizedChildrenBasedOnDataSize(result.data)
                }

                is Result.Error -> {
                    stopLoading()
                    if (result.error is Error.TestUser) {
                        // show successful login
                        showSuccessLogin()
                    } else {
                        errorEvent.value = result.error.toEvent()
                    }
                }
            }
        }
    }


    fun loginAuthorizedChild(ssoId: Long) {
        startLoading()
        viewModelScope.launch {
            when (val result = authRepositoryUseCase.loginAuthorizedChild(
                ssoId,
                deviceId
            ).also { stopLoading() }) {
                is Result.Success -> {
                    showSuccessLogin()
                }

                is Result.Error -> {
                    errorEvent.postValue(result.error.toEvent())
                }
            }
        }
    }

    /**
     * Request for OTP base on the login flow, new child login or the old one!
     */

    fun requestForOtpCode(parentPhoneNumber: String) {
        if (!canSendCodeAgain())
            return

        startListeningForOtp.value = true
        requestOtpForParent(parentPhoneNumber)
    }

    private fun requestOtpForParent(parentPhoneNumber: String) {
        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.requestOtpForParent(parentPhoneNumber)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    sendOtpCodeEvent()
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer()
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.TestUser -> {
                            showSuccessLogin()
                        }

                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        }
    }

    fun setRetrivedOtpCode(code: String) {
        retrivedOtpCode.value = code
    }

    fun handleAuthorizedChildrenBasedOnDataSize(childrenList: List<User>) {
        when {
            //there is no children , login as parent
            childrenList.isEmpty() -> {
                stopLoading()
                loginAsAdultEvent()
                showSuccessLogin()
            }

            // show children list to select one of them
            childrenList.size > 1 -> {
                stopLoading()
                dependentUsers.value = childrenList.map { dependentUser ->
                    dependentUser.toPresentation()
                }.toMutableList()
            }

            // there is only one child, login with that child
            else -> {
                loginAsOnlyChildEvent()
                val child = childrenList[0]
                loginAuthorizedChild(child.ssoId)
            }
        }

    }

    /**
     * Confirm OTP code
     */

    fun confirmParentOtpCode() {

        if (otpCode.isNullOrEmpty()) {
            errorEvent.postValue(ErrorEvent(textRes = R.string.activity_login_empty_otp_error))
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val response =
                authRepositoryUseCase.confirmParentOtpCode(otpCode, mobileNumber)) {
                is Result.Success -> {
                    response.data
                    getParentChildren()
                    sendSuccessOtpEvent()
                }

                is Result.Error -> {
                    stopLoading()
                    errorEvent.value = response.error.toEvent()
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
                else -> {}
            }
        }
    }

    fun isPrivacyTextEmpty(): Boolean = TextUtils.isEmpty(privacyText.value)

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getPrivacyText()) {
                is Result.Success -> privacyText.value = result.data
                else -> {}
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
     * Check For Update
     */

    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(
                BuildConfig.VERSION_CODE,
                BuildConfig.FLAVOR
            )) {
                is Result.Success -> {
                    val updateInfoModel = result.data.toPresentation()
                    if (updateInfoModel.isUpdateReady) {
                        updateReady.value = updateInfoModel
                    } else {
                        if (updateInfoModel.isForceUpdate) {
                            // if update not ready, but forceUpdate is true, means user data cleared
                            dataCleared.postValue(true)
                        }
                    }
                }

                is Result.Error -> {
                    Logger.d("Error in checking for update ")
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

    fun calculatePreviousState() {
        changeLoginState(LoginState.ENTER_PHONE_NUM)
    }

    fun sendClickOnNoUpdateDialog() {
        eventManager.clickOnNoUpdateDialog()
    }

    fun sendClickOnYesUpdateDialog() {
        eventManager.clickOnYesUpdateDialog()
    }

    private fun sendSuccessOtpEvent() {
        eventManager.sendSuccessOtp()
    }

    private fun sendGetChildrenEvent() {
        eventManager.sendGetChildren()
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