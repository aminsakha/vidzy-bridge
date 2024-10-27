package ir.kidzyland.story.viewmodel

import android.os.Handler
import android.text.TextUtils
import android.util.Log
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.AuthRepositoryUseCase
import ir.kidzyland.domain.usecases.BaseInfoRepositoryUseCase
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.DependentUserModel
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.view.utils.extension.containForbiddenNames
import ir.kidzyland.story.view.utils.extension.containPhoneNumber
import ir.kidzyland.story.view.utils.extension.onlyContainNumber
import ir.kidzyland.story.view.utils.extension.toErrorEvent
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val baseRepositoryUseCase: BaseInfoRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
) : BaseViewModel() {

    companion object {
        private const val MOBILE_NUMBER_LENGTH = 11
        private const val USERNAME_MIN_LENGTH = 3
        private const val MAX_DEPENDENT_USERS_COUNT = 2
        private const val OTP_CODE_LENGTH = 6

        private const val SEND_OTP_CODE_LIMIT = 120 //2 minutes

        var userRegisterStartTime: Long = 0
    }


    enum class LoginState { SHOW_LOGIN_INFO, ENTER_PHONE_NUM, DEPENDENT_USERS_LOGIN, ENTER_USER_DATA, VALIDATE_OTP_CODE, SUCCESSFUL_LOGIN, ABOUT_US, PRIVACY_POLICY }


    private var childLoginProcess: Boolean = false

    var storyModel: StoryModel? = null
    var storyId: Long? = null
    var guestPlayRemainCount: Int = 0

    var currentState: MutableLiveData<LoginState> = MutableLiveData()
    private var lastStates: MutableList<LoginState> = mutableListOf()

    private val handler = Handler()

    val dependentUsers: MutableLiveData<MutableList<DependentUserModel>> = MutableLiveData()
    var isNewUser: Boolean = true

    private var parentToken = ""
    private var idToken = ""
    var ssoId: Long = 0
        private set
    var username = ""
        private set
    var mobileNumber = ""
    var nickname: MutableLiveData<String> = MutableLiveData("")
    var freePlayRemainingCount: MutableLiveData<Int> = MutableLiveData(0)
    var canPlay = false
    var userAge = 0
    var userAvatar = ""
    var otpCode = ""

    private var isUserExists = false
    private var deviceId = ""

    fun setUserData(ssoId: Long, username: String) {
        this.ssoId = ssoId
        this.username = username
    }

    //timer
    var secondsToSendCodeAgain = 0
    val timerUpdated: MutableLiveData<Int> = MutableLiveData()
    val clearOtpView: MutableLiveData<Boolean> = MutableLiveData()

    var aboutUsText: MutableLiveData<String> = MutableLiveData()
    var privacyText: MutableLiveData<String> = MutableLiveData()
    var reasonText: MutableLiveData<String> = MutableLiveData()

    val avatars: MutableLiveData<MutableList<String>> = MutableLiveData()

    var backPressedDisabled = MutableLiveData<Boolean>()

    val startListeningForOtp: MutableLiveData<Boolean> = MutableLiveData()
    val retrivedOtpCode: MutableLiveData<String> = MutableLiveData()

    // errors
    val mobileError: MutableLiveData<Boolean> = MutableLiveData()
    val usernameError: MutableLiveData<Boolean> = MutableLiveData()

    var advertingId: String? = null

    init {
        advertingId = profileRepositoryUseCase.getAdvertisingId()
        childLoginProcess = false
        getFirebaseToken()
        showLoginInfo()
        dependentUsers.value = arrayListOf()
        getSavedLoggedInData()

        getAboutUsText()
        getPrivacyPolicyText()
        getLoginReasonText()

        avatars.value = arrayListOf()
        getAvatarsFromServer()
    }

    fun isNightMode(): Boolean {
        return profileRepositoryUseCase.getNightMode() == NightMode.NIGHT.name
    }

    /**
     * Handle flow of login
     */
    fun requestOtpOrLoginChild() {
        if (childLoginProcess)
            childLogin()
        else
            requestForOtp()
    }

    fun sendOtpOrCreateChild() {
        if (childLoginProcess)
            createNewChild()
        else
            sendOtpCode()
    }

    fun confirmOtpOrVerifyParent() {
        if (childLoginProcess)
            verifyOtpForParent()
        else
            confirmOtpCode()
    }

    fun requestOtpForChildOrParent() {
        if (childLoginProcess)
            requestForOtpForParent()
        else
            requestForOtp()
    }

    fun canCreateNewUser() = dependentUsers.value?.size!! < MAX_DEPENDENT_USERS_COUNT

    private fun getSavedLoggedInData() {
        viewModelScope.launch {
            authRepositoryUseCase.getSavesMobileNumber()?.let {
                mobileNumber = it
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

    fun isEnterUserDataState(): Boolean = currentState.value == LoginState.ENTER_USER_DATA

    fun showEnterUserData() {
        isUserExists = false
        secondsToSendCodeAgain = 0
        changeLoginState(LoginState.ENTER_USER_DATA)
    }

    private fun isValidateOtpState(): Boolean = currentState.value == LoginState.VALIDATE_OTP_CODE
    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)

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
        if (currentState.value == LoginState.ENTER_PHONE_NUM)
            sendBackPressedOnMobileEntryPageEvent()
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

    private fun isNicknameValid(): Boolean {
        when {
            TextUtils.isEmpty(nickname.value) -> {
                errorEvent.value = R.string.login_username_error_empty.toErrorEvent()
            }

            nickname.value!!.length < USERNAME_MIN_LENGTH -> {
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
            sendEmptyAgeErrorEvent()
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


    fun clearFields() {
        // because it called each time view created
        errorEvent.value = ErrorEvent(text = "")
    }


    fun setRetivedOtpCode(code: String) {
        retrivedOtpCode.value = code
    }

    /**
     * Login api
     */
    fun getMyChildren() {
        viewModelScope.launch {
            when (val result = mobileNumber.let {
                authRepositoryUseCase.getMyChildren(
                    parentToken,
                    mobileNumber = it
                )
            }.also { stopLoading() }) {
                is Result.Success -> {
                    resetAndStartTimer()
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

    fun askForGuestCredit(androidId: String) {

        startLoading()
        viewModelScope.launch {

            when (val result = profileRepositoryUseCase.askForGuestCredit(
                androidId
            )) {
                is Result.Success -> {
                    if ((profileRepositoryUseCase.getGuestPlayLimitCount() - result.data.listenedCount) > 0)
                        freePlayRemainingCount.value =
                            profileRepositoryUseCase.getGuestPlayLimitCount() - result.data.listenedCount
                    else
                        freePlayRemainingCount.value = 0

                    canPlay = result.data.canPlay
                }

                is Result.Error -> {
                    when (result.error) {
                        else -> {
                            freePlayRemainingCount.value = 0
                            canPlay = false
                        }
                    }
                }

                else -> {
                    freePlayRemainingCount.value = 0
                    canPlay = false
                }
            }
            stopLoading()
        }
    }

    fun setAdvertisingId(advertingId: String?) {
        profileRepositoryUseCase.setAdvertisingId(advertingId)
        this.advertingId = advertingId
    }

    fun getDependentUsers() {
        if (!isMobileNumberValid())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result = mobileNumber.let {
                authRepositoryUseCase.getDependentUsers(
                    mobileNumber = it
                )
            }) {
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

                        is Error.UpgradeRequiredClient -> {
                            childLoginProcess = true
                            requestForOtpForParent()
                        }

                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
            stopLoading()
        }
    }

    fun requestForOtpForParent() {

        Log.d("MOBILE_NUMBER", "requestForOtpForParent = $mobileNumber")

        if (!canSendCodeAgain())
            return
        startLoading()
        viewModelScope.launch {
            startListeningForOtp.value = true
            when (val result =
                authRepositoryUseCase.requestOTPForParent(
                    mobileNumber = mobileNumber
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    sendOtpCodeEvent()
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    fun requestForOtp() {
        if (!canSendCodeAgain())
            return
        viewModelScope.launch {
            val childUserName = when (isNewUser) {
                true -> {
                    ""
                }

                else -> {
                    username
                }
            }
            Logger.d("requestForOtp : childUserName $childUserName")
            startListeningForOtp.value = true
            when (val result =
                authRepositoryUseCase.requestOTP(
                    childName = childUserName,
                    mobileNumber = mobileNumber
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    sendOtpCodeEvent()
                    if (!isValidateOtpState()) {
                        showValidateOtp()
                    }
                    resetAndStartTimer()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                }
            }
        }
    }

    private fun verifyOtpForParent() {
        if (!isOTPCodeValid()) {
            return
        }

        if (isLoading()) {
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.verifyOtpForParent(
                    mobileNumber = mobileNumber,
                    code = otpCode
                )) {
                is Result.Success -> {
                    parentToken = result.data.parentToken
                    idToken = result.data.idToken
                    getMyChildren()
                }

                is Result.Error -> {
                    stopLoading()
                    errorEvent.value = result.error.toEvent()
                    sendWrongOrExpiredOTPCodeErrorEvent()
                }
            }
        }
    }

    fun confirmOtpCode() {
        if (!isOTPCodeValid())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.confirmOTP(
                    code = otpCode,
                    mobileNumber = mobileNumber,
                    name = nickname.value.toString(),
                    age = userAge,
                    avatar = userAvatar,
                    deviceId = deviceId,
                    isNewUser = isNewUser
                )) {
                is Result.Success -> {
                    getTokenEvent()
                    showSuccessLogin()
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()
                    sendWrongOrExpiredOTPCodeErrorEvent()
                }
            }
            stopLoading()
        }
    }


    fun createNewChild() {
        val newName = nickname.value.toString()
        if (!isNameOk(newName)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_name)
            sendEmptyNameErrorEvent()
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

        if (!isUserAgeValid() || !isMobileNumberValid() || !isNicknameValid() || !isUserAvatarValid())
            return

        sendUserInfoEvent()
        createChild()
    }

    fun sendOtpCode() {
        val newName = nickname.value.toString()
        if (!isNameOk(newName)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_name)
            sendEmptyNameErrorEvent()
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

        if (!isUserAgeValid() || !isMobileNumberValid() || !isNicknameValid() || !isUserAvatarValid())
            return

        if (isLoading())
            return

        startLoading()
        sendUserInfoEvent()
        requestForOtp()
    }

    fun createChild() {
        if (isLoading())
            return
        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.createChild(
                    parentToken = parentToken,
                    mobileNumber = mobileNumber,
                    nickname = nickname.value.toString(),
                    idToken = idToken,
                    deviceId = deviceId,
                    avatar = userAvatar,
                    age = userAge
                )) {
                is Result.Success -> {
                    showSuccessLogin()
                    sendRegisteredChildAgeEvent(userAge.toString())
                }

                is Result.Error -> {
                    errorEvent.value = result.error.toEvent()

                    if (result.error.toString().contains("برای ثبت بیش از 2 فرزند")) {
                        sendMoreThanTwoChildrenLimitEvent()
                    }
                }
            }
            stopLoading()
        }
    }

    fun childLogin() {
        startLoading()
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.childLogin(
                    parentToken = parentToken,
                    mobileNumber = mobileNumber,
                    tokenId = idToken,
                    ssoId = ssoId,
                    deviceId = deviceId
                )) {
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

    @VisibleForTesting
    internal fun isOTPCodeValid(): Boolean {
        when {
            TextUtils.isEmpty(otpCode) -> {
                errorEvent.value = R.string.login_otp_code_error_empty.toErrorEvent()
                sendEmptyOTPCodeErrorEvent()
            }

            otpCode.length < OTP_CODE_LENGTH -> {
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
            when (val result = baseRepositoryUseCase.getAboutUsContent()) {
                is Result.Success -> aboutUsText.value = result.data
                else -> {}
            }
        }
    }

    fun isPrivacyTextEmpty(): Boolean = TextUtils.isEmpty(privacyText.value)

    fun getPrivacyText(): String? = privacyText.value

    private fun getPrivacyPolicyText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getPrivacyPolicyContent()) {
                is Result.Success -> privacyText.value = result.data
                else -> {}
            }
        }
    }

    private fun getLoginReasonText() {
        viewModelScope.launch {
            when (val result = baseRepositoryUseCase.getLoginReasonContent()) {
                is Result.Success -> reasonText.value = result.data
                else -> reasonText.value = ""
            }
        }
    }

    /**
     * Avatars
     */

    private var isAvatarsLoading: Boolean = false


    fun getAvatars(): MutableList<String> {
        return if (avatars.value.isNullOrEmpty()) {
            getAvatarsFromServer()
            mutableListOf()
        } else {
            avatars.value!!
        }
    }

    private fun getAvatarsFromServer() {
        if (isAvatarsLoading)
            return
        viewModelScope.launch {
            isAvatarsLoading = true
            when (val result =
                profileRepositoryUseCase.getAvatarsForLogin().also { isAvatarsLoading = false }) {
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

//    fun getGuestPlayRemainCount(): Int {
//        return profileRepositoryUseCase.getGuestPlayRemainCount()
//    }
//
//    fun isGuestAllowedToPlayStory(): Boolean {
//        return getGuestPlayRemainCount() > 0
//    }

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

    private fun sendUserInfoEvent() {
        eventManager.sendUserInfo()
    }

    fun sendLoginReasonDismissedEvent(
        remainingFreeStory: Int,
        entityId: Long = 0,
        title: String = "",
    ) {
        eventManager.loginReasonDismissed(remainingFreeStory, entityId, title)
    }

    fun sendPlayStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.playStoryByStationEvent(title, stationType)
    }

    fun sendLoginReasonOpenEvent() {
        eventManager.loginReasonOpen()
    }

    fun sendLoginReasonRegisterClickedEvent(
        remainingFreeStory: Int,
        entityId: Long = 0,
        title: String = "",
    ) {
        eventManager.loginReasonRegisterClicked(remainingFreeStory, entityId, title)
    }

    private fun sendRegisteredChildAgeEvent(age: String) {
        eventManager.registeredChildAge(age)
    }

    fun sendGuestWantToPlayMoreFreeStoryEvent() {
        eventManager.guestWantToPlayMoreFreeStoryEvent()
    }

    private fun sendEmptyNameErrorEvent() {
        eventManager.emptyNameError()
    }

    private fun sendEmptyAgeErrorEvent() {
        eventManager.emptyAgeError()
    }

    private fun sendMoreThanTwoChildrenLimitEvent() {
        eventManager.moreThanTwoChildrenLimit()
    }

    private fun sendEmptyMobileNumberErrorEvent() {
        eventManager.emptyMobileNumberError()
    }

    private fun sendEnterCompleteMobileNumberErrorEvent() {
        eventManager.enterCompleteMobileNumberError()
    }

    private fun sendEnterMobileNumberWith09ErrorEvent() {
        eventManager.enterMobileNumberWith09Error()
    }

    private fun sendLetterInMobileNumberErrorEvent() {
        eventManager.letterInMobileNumberError()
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

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}