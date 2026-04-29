package ir.vidzy.app.viewmodel

import android.os.Handler
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.UpdateInfoUiModel
import ir.vidzy.app.model.UserUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.downloader.DownloadController
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.app.util.extension.toErrorEvent
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.model.UserType
import ir.vidzy.domain.usecase.authentication.ConfirmParentOtpCodeUseCase
import ir.vidzy.domain.usecase.authentication.GetSavesMobileNumberUseCase
import ir.vidzy.domain.usecase.authentication.GetSavesUserNameUseCase
import ir.vidzy.domain.usecase.authentication.LoginAuthorizedChildUseCase
import ir.vidzy.domain.usecase.authentication.RequestParentOtpUseCase
import ir.vidzy.domain.usecase.general.CheckUpdateUseCase
import ir.vidzy.domain.usecase.general.GetAboutUsUseCase
import ir.vidzy.domain.usecase.general.GetPrivacyUseCase
import ir.vidzy.domain.usecase.profile.GetAuthorizedChildrenUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel
@Inject
constructor(
    private val getSavesMobileNumberUseCase: GetSavesMobileNumberUseCase,
    private val getSavesUserNameUseCase: GetSavesUserNameUseCase,
    private val requestParentOtpUseCase: RequestParentOtpUseCase,
    private val confirmParentOtpCodeUseCase: ConfirmParentOtpCodeUseCase,
    private val loginAuthorizedChildUseCase: LoginAuthorizedChildUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase,
    private val getAboutUsUseCase: GetAboutUsUseCase,
    private val getPrivacyUseCase: GetPrivacyUseCase,
    private val checkUpdateUseCase: CheckUpdateUseCase,
    private val downloadController: DownloadController,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 3
        private const val OTP_CODE_LENGTH = 6
        private const val MAX_DEPENDENT_USERS_COUNT = 2

        private const val SEND_OTP_CODE_LIMIT = 120 // 2 minutes
    }

    enum class LoginState {
        ENTER_PHONE_NUM,
        DEPENDENT_USERS_LOGIN,
        VALIDATE_OTP_CODE,
        SUCCESSFUL_LOGIN,
        ABOUT_US,
        PRIVACY_POLICY,
    }

    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private val handler = Handler()

    val dependentUsers: MutableLiveData<MutableList<UserUiModel>> = MutableLiveData()
    private var isNewUser: Boolean = true

    var mobileNumber = ""
    var username = ""
    var otpCode = ""
    private var deviceId: String? = null

    private var isUserExists = false

    // timer
    var secondsToSendCodeAgain = 0
    val timerUpdated: MutableLiveData<Int> = MutableLiveData()
    val clearOtpView: MutableLiveData<Boolean> = MutableLiveData()

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()

    var backPressedDisabled = MutableLiveData<Boolean>()
    var showDownloadDialog = MutableLiveData<Boolean>()

    val startListeningForOtp: MutableLiveData<Boolean> = MutableLiveData()
    val retrivedOtpCode: MutableLiveData<String> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoUiModel> = MutableLiveData()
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
    }

    private fun getFirebaseToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                task.result?.let { deviceId = it }
            }
        }
    }

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            getSavesMobileNumberUseCase()?.let { mobileNumber = it }

            getSavesUserNameUseCase()?.let { username = it }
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
        currentState.value?.let { lastStates.add(it) }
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

    private fun isOTPCodeValid(): Boolean {
        when {
            TextUtils.isEmpty(otpCode) -> {
                errorEvent.value = R.string.login_otp_code_error_empty.toErrorEvent()
                return false
            }

            otpCode.length < OTP_CODE_LENGTH -> {
                errorEvent.value = R.string.login_otp_code_error_short.toErrorEvent()
                return false
            }

            else -> {
                return true
            }
        }
    }

    fun clearFields() {
        // because it called each time view created
        errorEvent.value = ErrorEvent(text = "")
    }

    /** Get children of parent in the new login flow */
    private fun getParentChildren() {
        startLoading()
        viewModelScope.launch {
            when (val result = getAuthorizedChildrenUseCase()) {
                is Result.Success -> {
                    handleAuthorizedChildrenBasedOnDataSize(result.data)
                }

                is Result.Error -> {
                    when (result.error) {
                        Error.TestUser -> showSuccessLogin()
                        Error.EmptyResult -> {
                            showSuccessLogin()
                        }

                        else -> handleLoginErrorForDownloadDialog(result.error)
                    }
                    stopLoading()
                }
            }
        }
    }

    fun loginAuthorizedChild(ssoId: Long) {
        startLoading()
        viewModelScope.launch {
            when (
                val result = loginAuthorizedChildUseCase(ssoId, deviceId).also { stopLoading() }
            ) {
                is Result.Success -> {
                    onSelectChildClick()
                    sendLoginResultEvent(userType = UserType.CHILD, isSuccess = true)
                }

                is Result.Error -> {
                    sendLoginResultEvent(
                        userType = UserType.CHILD,
                        isSuccess = false,
                        errorMessage = result.error.message ?: ""
                    )
                    handleLoginErrorForDownloadDialog(result.error)
                }
            }
        }
    }

    /** Request for OTP base on the login flow, new child login or the old one! */
    fun requestForOtpCode(parentPhoneNumber: String) {

        if (!canSendCodeAgain()) return

        if (!isMobileNumberValid()) return

        startListeningForOtp.value = true
        requestOtpForParent(parentPhoneNumber)
    }

    private fun requestOtpForParent(parentPhoneNumber: String) {
        startLoading()
        viewModelScope.launch {
            when (val result = requestParentOtpUseCase(parentPhoneNumber).also { stopLoading() }) {
                is Result.Success -> {
                    sendRequestOtpEvent()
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
                            handleLoginErrorForDownloadDialog(result.error)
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
            // show children list to select one of them
            childrenList.size > 1 -> {
                stopLoading()
                dependentUsers.value =
                    childrenList
                        .map { dependentUser -> dependentUser.toPresentation() }
                        .toMutableList()
                showDependentUsersLogin()
            }
            // there is only one child, login with that child
            else -> {
                val child = childrenList[0]
                loginAuthorizedChild(child.ssoId)
            }
        }
    }

    /** Confirm OTP code */
    fun confirmParentOtpCode() {

        if (!isOTPCodeValid()) {
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val response = confirmParentOtpCodeUseCase(otpCode, mobileNumber)) {
                is Result.Success -> {
                    response.data
                    getParentChildren()
                    sendConfirmOTPCodeEvent()
                }

                is Result.Error -> {
                    stopLoading()
                    handleLoginErrorForDownloadDialog(response.error)
                }
            }
        }
    }

    private fun handleLoginErrorForDownloadDialog(error: Error) {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                if (downloads.isEmpty()) {
                    errorEvent.value = error.toEvent()
                    return@collect
                }

                if (error is Error.Unknown) {
                    showDownloadDialog.value = true
                } else {
                    errorEvent.value = error.toEvent()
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
        if (secondsToSendCodeAgain > 0) startSendAgainTimer()
    }

    /** About Us & Privacy Policy */
    private fun getAboutUsText() {
        viewModelScope.launch {
            when (val result = getAboutUsUseCase()) {
                is Result.Success -> aboutUsText.value = result.data
                else -> {}
            }
        }
    }

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = getPrivacyUseCase()) {
                is Result.Success -> privacyText.value = result.data
                else -> {}
            }
        }
    }

    /** Check For Update */
    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = checkUpdateUseCase(BuildConfig.VERSION_CODE, BuildConfig.FLAVOR)) {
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

    /** send events methods */
    fun sendStartLoginFlowEvent() {
        sendEventUseCase(
            AppAnalyticsEvents.StartLogin(AppAnalyticsEvents.LoginType.MANUAL)
        )
    }

    private fun sendRequestOtpEvent() {
        sendEventUseCase(AppAnalyticsEvents.RequestOtp)
    }

    private fun sendConfirmOTPCodeEvent() {
        sendEventUseCase(AppAnalyticsEvents.VerifyOtp)
    }

    private fun onSelectChildClick() {
        sendEventUseCase(AppAnalyticsEvents.SelectChild(AppAnalyticsEvents.SourceScreens.LOGIN))
    }

    private fun sendLoginResultEvent(
        userType: UserType,
        isSuccess: Boolean,
        errorMessage: String = ""
    ) {
        sendEventUseCase(
            AppAnalyticsEvents.LoginResult(
                userType = userType.name.lowercase(),
                isSuccess = isSuccess,
                errorMessage = errorMessage
            )
        )
    }

    fun calculatePreviousState() {
        changeLoginState(LoginState.ENTER_PHONE_NUM)
    }
}
