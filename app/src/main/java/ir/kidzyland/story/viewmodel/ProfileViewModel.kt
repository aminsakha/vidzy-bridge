package ir.kidzyland.story.viewmodel

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.AvatarsModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val eventManager: EventManager
) : BaseViewModel() {

    companion object {
        private const val USERNAME_MIN_LENGTH = 3
    }

    val profile: MutableLiveData<UserModel> = MutableLiveData()
    val newName: MutableLiveData<String?> = MutableLiveData()
    val newAge: MutableLiveData<Int?> = MutableLiveData()
    val newAvatar: MutableLiveData<String?> = MutableLiveData()

    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()
    val avatarsHash: MutableLiveData<MutableList<String>> = MutableLiveData()
    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val showAvatars: MutableLiveData<Boolean> = MutableLiveData()
    val hashes: MutableList<String> = arrayListOf()
    var counter = 0
    var wheelSize = hashes.size
    val avatarsDrawable: MutableList<Drawable> = arrayListOf()

    val profileEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

//    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()
//    fun profileIsLoaded() = profile.value != null

    fun setNewName(name: String?) {
            newName.value = name
    }

    fun setNewAge(age: Int?) {
            newAge.value = age!!
    }

    fun setNewAvatar(avatar: String?) {
        newAvatar.value = avatar
    }

    init {
        showAvatars.value = false
        getProfile()
    }

    fun getProfile() {
        profileRepositoryUseCase.getProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profile.value = result.data.toPresentation()

                    setNewName(profile.value!!.fullName)
                    setNewAge(profile.value!!.age)
                    setNewAvatar(profile.value!!.avatar)

                }
                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
    }

    fun getUserName(context: Context): String? = profile.value?.getDisplayName(context)

    fun getUserAge(): Int {
        val number = profile.value?.age ?: kotlin.run { 1 }
        return if (number == 0)
            1
        else
            number
    }

    fun getUserAvatar(): String? = profile.value?.avatar

    fun avatarsIsLoaded() = !avatarsHash.value.isNullOrEmpty()


    private fun isAgeOk(age: Int): Boolean = age > 0

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)

    fun updateProfile(context: Context) {
        var newUserName = profile.value?.fullName ?: kotlin.run { "" }
        if (newUserName.length > 20) {
            newUserName = context.getString(R.string.default_username)
        }
        /*if (!isNameOk(newUserName)) {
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
        }*/

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                profileRepositoryUseCase.updateProfile(
                    newUserName,
                    getUserAge(),
                    getUserAvatar()
                )) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    messageEvent.value =
                        MessageEvent(textRes = R.string.profile_updated_successfully)
                    // set new age
                    val currentProfile = profile.value!!
                    currentProfile.age = getUserAge()
                    currentProfile.fullName = newUserName
                    currentProfile.avatar = getUserAvatar()

                    profile.value = currentProfile
                    closeProfileActivity.value = true
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.Internet -> profileNoDataViewStateCause.postValue(EmptyStateCause.Internet)
                        is Error.ServerError -> profileNoDataViewStateCause.postValue(
                            EmptyStateCause.Server
                        )

                        else -> handleError(result.error)
                    }
                }
            }
            stopLoading()
        }
    }

    fun getAvatars() {
        startLoading()
        profileEmptyStateCause.postValue(EmptyStateCause.None)
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getAvatars()) {
                is Result.Success -> {
                    val avatarCats = result.data.map { it.toPresentation() }.toMutableList()
                    avatars.value = avatarCats
                }

                is Result.Error -> {
                    when (result.error) {
                        is Error.Internet -> profileEmptyStateCause.postValue(EmptyStateCause.Internet)
                        is Error.Unknown -> profileEmptyStateCause.postValue(EmptyStateCause.Server)
                        is Error.NotFound -> profileEmptyStateCause.postValue(EmptyStateCause.Data)
                        else -> handleError(result.error)
                    }
                }
            }
        }
    }

    fun getAvatarsFromServer() {
//        if (isAvatarsLoading)
//            return

        viewModelScope.launch {
//            isAvatarsLoading = true
            startLoading()
            when (val result =
                profileRepositoryUseCase.getAvatarsForLogin().also {
//                    isAvatarsLoading = false
                    stopLoading()
                }) {
                is Result.Success -> {
                    val avatarList = result.data.map { it.toPresentation() }.toMutableList()
                    avatarsHash.value = avatarList
                }

                else -> {
                    avatarsHash.value = arrayListOf()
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
            when (val result = profileRepositoryUseCase.logout()) {
                is Result.Success -> {
                    favouriteRepositoryUseCases.deleteAllFav()
                    userLoggedOut.value = true
                    sendLogOutEvent()
                }

                is Result.Error -> handleError(result.error)
            }
            loading.value = false
        }
    }

    private fun sendLogOutEvent() {
        eventManager.logOut()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}