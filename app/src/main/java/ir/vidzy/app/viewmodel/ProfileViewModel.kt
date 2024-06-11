package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.AvatarsModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.extension.containForbiddenNames
import ir.vidzy.app.util.extension.containPhoneNumber
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val USERNAME_MIN_LENGTH = 3
    }

    val profile: MutableLiveData<UserModel> = MutableLiveData()
    val newProfile: MutableLiveData<UserModel> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()
    val dismissAvatarsPopup: MutableLiveData<Boolean> = MutableLiveData()

    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()

    fun isThereChange(): Boolean {
        return profile.value != newProfile.value
    }

    fun setNewName(newName: String) {
        newProfile.value?.fullName = newName
        newProfile.apply {
            value = value
        }
    }

    fun setNewAge(newAge: Int) {
        newProfile.value?.age = newAge
        newProfile.apply {
            value = value
        }
    }

    fun setNewAvatar(newAvatar: String?) {
        newProfile.value?.avatar = newAvatar
        newProfile.apply {
            value = value
        }
    }

    init {
        profile.value = UserModel(0, null, null, 1)
        newProfile.value = UserModel(0, null, null, 1)
    }

    fun getProfile() {
        viewModelScope.launch {
            // no need to update from remote because updated in home page
            profileRepositoryUseCase.getProfile(false).onEach { result ->
                when (result) {
                    is Result.Success -> {
                        notLoggedIn.value = false
                        profile.value = result.data.toPresentation()
                        newProfile.value = result.data.toPresentation()
                    }

                    is Result.Error -> {
                        if (result.error is Error.NotLoggedIn)
                            notLoggedIn.value = true
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    fun getUserName(context: Context): String? = profile.value?.getDisplayName(context)
    fun getNewUserName(context: Context): String? = newProfile.value?.getDisplayName(context)

    fun getUserAge(): Int = profile.value?.age ?: kotlin.run { 0 }
    fun getNewUserAge(): Int = newProfile.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = profile.value?.avatar
    fun getNewUserAvatar(): String? = newProfile.value?.avatar


    private fun isAgeOk(age: Int): Boolean = age > 0

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)

    fun updateProfile(loginSuccessString: String) {
        val newUserName = newProfile.value?.fullName ?: kotlin.run { "" }
        if (!isNameOk(newUserName)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_name)
            return
        } else if (newUserName.length < USERNAME_MIN_LENGTH) {
            errorEvent.value = ErrorEvent(textRes = R.string.login_username_error_short)
            return
        } else if (newUserName.onlyContainNumber()) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_number_error)
            return
        } else if (newUserName.containPhoneNumber()) {
            errorEvent.value =
                ErrorEvent(textRes = R.string.dialog_update_profile_mobile_number_error)
            return
        } else if (newUserName.containForbiddenNames()) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_admin_error)
            return
        }

        if (!isAgeOk(getNewUserAge())) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_age)
            return
        }

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                profileRepositoryUseCase.updateProfile(
                    newUserName,
                    getNewUserAge(),
                    getNewUserAvatar()
                )) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    messageEvent.value = MessageEvent(text = loginSuccessString)
                    // set new age
                    /*                    val currentProfile = UserModel(
                                            profile.value!!.userId,
                                            newUserName,
                                            getUserAvatar(),
                                            getUserAge()
                                        )

                                        profile.value = currentProfile
                                        newProfile.value = currentProfile*/
                    dismissAvatarsPopup.value = true
                }

                is Result.Error -> handleError(result.error)
            }
            stopLoading()
        }
    }

    fun getAvatars() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getAvatars()) {
                is Result.Success -> {
                    val avatarCats = result.data.map { it.toPresentation() }.toMutableList()
                    avatars.value = avatarCats
                }

                else -> {
                    avatars.value = arrayListOf()
                }
            }
        }
    }

    /**
     * Log out
     */
    fun logout() {
        if (isLoading())
            return

        loading.value = true
        viewModelScope.launch {
            when (val result = authRepositoryUseCase.revokeToken()) {
                is Result.Success -> {
                    userLoggedOut.value = true
                }

                is Result.Error -> handleError(result.error)
            }
            loading.value = false
        }
    }


    /**
     * get subscription time ends onCreate
     */

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            getSubscriptionTimeEnds()
            subscriptionRepositoryUseCase.updateSubscriptionStatus()
            getSubscriptionTimeEnds()
        }
    }

    private fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds.value = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()
    }

    fun getSubscriptionPlanPercentage() =
        subscriptionRepositoryUseCase.getSubscriptionPlanPercentage()


    fun hasSubscription(): Boolean = subscriptionRepositoryUseCase.hasSubscription()

    fun getSupportNumber() = profileRepositoryUseCase.getSupportNumber()

    /**
     * event
     */

    fun enterProfilePage(){
        eventManager.enterProfilePage()
    }
    fun sendOpenSubscriptionFromProfilePage() {
        eventManager.openSubscriptionFromProfilePage()
    }

    fun sendClickOnSetting() {
        eventManager.clickOnSettingIconProfilePage()
    }

    fun sendClickOnSettingParent() {
        eventManager.clickOnParentSettingIconProfilePage()
    }

    /**
     * setting
     */
    fun settingIconIsClicked(): Boolean {
        return profileRepositoryUseCase.settingIconIsClicked()
    }

    fun setSettingIconIsClicked() {
        profileRepositoryUseCase.setSettingIconIsClicked()
    }


}