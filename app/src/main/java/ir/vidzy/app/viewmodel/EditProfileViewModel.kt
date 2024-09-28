package ir.vidzy.app.viewmodel

import android.content.Context
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val USERNAME_MIN_LENGTH = 3
    }

    val profileIsUpdated: MutableLiveData<Boolean> = MutableLiveData()


    val profile: MutableLiveData<UserModel> = MutableLiveData()
    var newProfile: UserModel? = null
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()

    init {
        getAvatars()
        getUserProfile()
    }

    fun getUserProfile() {
        viewModelScope.launch {
            // no need to update from remote because updated in home page
            profileRepositoryUseCase.getProfile(false).flowOn(Dispatchers.IO).onEach { result ->
                when (result) {
                    is Result.Success -> {
                        notLoggedIn.value = false
                        profile.value = result.data.toPresentation()
                        newProfile = result.data.toPresentation()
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

    fun getUserAge(): Int = profile.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = profile.value?.avatar

    fun setNewAge(newAge: Int) {
        newProfile?.age = newAge
    }

    fun setNewName(name: String) {
        newProfile?.fullName = name
    }

    fun setNewAvatar(selectedAvatar: String) {
        newProfile?.avatar = selectedAvatar
    }

    private fun isAgeOk(age: Int): Boolean = age > 0

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)

    fun updateProfile(loginSuccessString: String) {
        val newUserName = newProfile?.fullName ?: kotlin.run { "" }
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

        if (!isAgeOk(getUserAge())) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_age)
            return
        }

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch(Dispatchers.IO) {
            when (val result =
                profileRepositoryUseCase.updateProfile(
                    newUserName,
                    newProfile?.age ?: run { 0 },
                    newProfile?.avatar
                ).also {
                    withContext(Dispatchers.Main) {
                        stopLoading()
                    }
                }) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) {
                        notLoggedIn.value = false
                        profileIsUpdated.value = true
                        messageEvent.value = MessageEvent(text = loginSuccessString)
                    }
                }

                is Result.Error -> withContext(Dispatchers.Main) { handleError(result.error) }
            }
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
     *  Events
     */

    fun confirmEditProfileEvent() {
        eventManager.confirmEditProfile()
    }


}