package ir.vidzy.app.viewmodel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.view.activity.SettingActivity.Companion.LEAST_SETTING_CHARACTER_LENGTH
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UserSetting
import ir.vidzy.domain.usecase.SettingRepositoryUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val settingRepositoryUseCase: SettingRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    public enum class SettingDialogState {
        BASE, ENTER_PASSWORD, CREATE_PASSWORD, PASSWORD_CREATED, FORGET_PASSWORD, FINISH
    }


    var currentState: MutableLiveData<SettingDialogState> = MutableLiveData()

    var userSetting: UserSetting? = null
    val newUserSetting: MutableLiveData<UserSetting> = MutableLiveData()

    val passwordIsWrong: MutableLiveData<Boolean> = MutableLiveData()
    val settingSaved: MutableLiveData<Boolean> = MutableLiveData()

    var newPassword = ""
    var confirmNewPassword = ""
    var enteredPreviousPassword = ""

    val getSettingState: MutableLiveData<SettingState> = MutableLiveData()

    enum class SettingState {
        Success,
        Failure
    }


    init {
//        getUserSetting()
    }


    /**
     * Setting Dialog function
     */

    fun checkMultiplePassword(text: CharSequence?, correctAnswer: Int) {
        if (text.toString() == correctAnswer.toString()) {
            //change state
            currentState.value = SettingDialogState.FINISH
        } else {
            errorEvent.value = ErrorEvent("جواب نادرست است")
        }
    }

    fun setCurrentState(settingDialogState: SettingDialogState) {
        currentState.value = settingDialogState
    }


    fun resetViewModel() {
        setCurrentState(SettingDialogState.BASE)
    }

    //    fun isSetPassword() = false
    fun isSetPassword() = settingRepositoryUseCase.isSetPassword()

    private fun getSettingPassword() = settingRepositoryUseCase.getSettingPassword()

    fun checkPasswordValidation(
        context: Context,
        password: String,
        confirmPassword: String,
        previousPassword: String?
    ) {
        if (password != confirmPassword) {
            throw Exception("رمز عبور با تکرار رمز عبور مطابقت ندارد ")
        }

        previousPassword?.let {
            if (it != getSettingPassword()) {
                throw Exception("رمز عبور قبلی را اشتباه وارد کرده اید ")
            }
        }

        if (password.length < LEAST_SETTING_CHARACTER_LENGTH) {
            throw Exception("رمز عبور وارد شده حداقل باید دارای 6 کاراکتر باشد")
        }

        if (confirmPassword.length < LEAST_SETTING_CHARACTER_LENGTH) {
            throw java.lang.Exception("رمز عبور وارد شده حداقل باید دارای 6 کاراکتر باشد")

        }
    }

    fun setPassword(password: String, confirmPassword: String) {


        if (password == confirmPassword) {
            var setting = newUserSetting.value
            setting?.let {
                setting?.password = password
            } ?: kotlin.run {
                setting = UserSetting(null, null, null, password)
            }
            newUserSetting.value = setting
            saveSettingChanges(true)
        } else {
            errorEvent.value = ErrorEvent("عدم تطابق رمز عبور و تکرار رمز عبور")
        }


    }

    fun getUserSettings() {

        startLoading()

        viewModelScope.launch {
            when (val result = settingRepositoryUseCase.getUserSetting().also { stopLoading() }) {
                is Result.Success -> {
                    Logger.d("getUserSetting", "Success")
                    userSetting = result.data
                    newUserSetting.value = result.data
                    getSettingState.value = SettingState.Success

                }

                is Result.Error -> {
                    Logger.d("getUserSetting", "Error , ${result.error}")
                    getSettingState.value = SettingState.Failure
                }
            }
        }
    }

    fun forgetSettingPassword() {
        viewModelScope.launch {
            when (val result = settingRepositoryUseCase.forgetSettingPassword()) {
                is Result.Success -> {
                    errorEvent.value =
                        ErrorEvent(textRes = R.string.setting_dialog_forgetPassword_send)
                    setCurrentState(SettingDialogState.FORGET_PASSWORD)
                }

                is Result.Error -> {
                    errorEvent.value =
                        ErrorEvent(textRes = R.string.setting_dialog_forgetPassword_not_send)
                }
            }
        }
    }

    fun checkAndSaveSettingChanges(context: Context) {
        try {
            if (newPassword.isNotEmpty() || confirmNewPassword.isNotEmpty()) {
                if (isSetPassword()) {
                    if (enteredPreviousPassword != getSettingPassword()) {
                        passwordIsWrong.value = true
                        stopLoading()
                        throw Exception(context.getString(R.string.setting_activity_wrong_previous_password))
                    }
                } else {
                    checkPasswordValidation(context, newPassword, confirmNewPassword, null)
                }
            }
        } catch (e: Exception) {
            errorEvent.value = ErrorEvent(text = e.message.toString())
        }

        if (newPassword.isNotEmpty() && newPassword == confirmNewPassword) {
            val setting = newUserSetting.value
            setting?.password = newPassword
            newUserSetting.value = setting
        }

        saveSettingChanges(false)
    }

    private fun saveSettingChanges(isDialogState: Boolean) {
        startLoading()

        viewModelScope.launch {
            when (val result =
                newUserSetting.value?.let {
                    settingRepositoryUseCase.saveSettingChanges(
                        newUserSetting.value!!
                    )
                }) {

                is Result.Success -> {
                    if (isDialogState) {
                        setCurrentState(SettingDialogState.PASSWORD_CREATED)
                    }
                    errorEvent.value = ErrorEvent(textRes = R.string.setting_activity_changes_saved)
                    settingSaved.value = true
                    stopLoading()
                }

                else -> {
                    stopLoading()
                    errorEvent.value =
                        ErrorEvent(textRes = R.string.setting_activity_changes_not_saved)
                }

            }
        }
    }

    fun checkSettingPassword(password: String) {
        if (settingRepositoryUseCase.checkSettingPassword(password)) {
            setCurrentState(SettingDialogState.FINISH)
        } else {
            passwordIsWrong.value = true
        }
    }

    fun settingHasChanges(): Boolean {
        return if (newUserSetting.value != null && userSetting != null)
            return newUserSetting.value!! != userSetting
        else
            false
    }

    fun getUsedUsageTime() = settingRepositoryUseCase.getUsedUsageTime()
    fun getWholeUsageTime() = settingRepositoryUseCase.getWholeUsageTime()
}