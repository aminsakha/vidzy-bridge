package ir.kidzyland.story.viewmodel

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

    var profile: UserModel? = null
    val name: MutableLiveData<String?> = MutableLiveData()
    val age: MutableLiveData<Int?> = MutableLiveData()
    val avatar: MutableLiveData<String?> = MutableLiveData()

    val emptyNameError: MutableLiveData<Boolean> = MutableLiveData()
    val zeroAgeError: MutableLiveData<Boolean> = MutableLiveData()

    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()
    val avatarsHash: MutableLiveData<MutableList<String>> = MutableLiveData()
    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val profileEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun setNewName(name: String?) {
        profile?.let {
            profile!!.fullName = name
        }
    }

    fun setNewAge(age: Int?) {
        profile?.let {
            profile!!.age = age
        }
        this.age.value = age
    }

    fun setNewAvatar(avatar: String?) {
        profile?.let {
            profile!!.avatar = avatar
        }
        this.avatar.value = avatar
    }

    init {
        getProfile()
        zeroAgeError.value = false
        emptyNameError.value = false
    }

    fun getProfile() {
        profileRepositoryUseCase.getProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false

                    profile = result.data.toPresentation()

                    profile?.let {
                        this.name.value = profile!!.fullName
                        this.age.value = profile!!.age
                        this.avatar.value = profile!!.avatar
                    }
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun getUserAge(): Int {
        val number = profile!!.age ?: kotlin.run { 1 }
        return if (number == 0)
            1
        else
            number
    }

    private fun getUserAvatar(): String? = profile?.avatar

    fun avatarsIsLoaded() = !avatarsHash.value.isNullOrEmpty()


    private fun isAgeOk(): Boolean {
        profile?.let {
            profile!!.age?.let {
                return (profile!!.age!! > 0)
            }
        }
        return false
    }

    private fun isNameOk(): Boolean {
        profile?.let {
            return !TextUtils.isEmpty(profile!!.fullName)
        }
        return false
    }

    fun updateProfile() {
        if (isLoading())
            return

        if ((!isNameOk()).also { emptyNameError.value = it }) {
            return
        }

        if ((!isAgeOk()).also { zeroAgeError.value = it }) {
            return
        }

        startLoading()
        viewModelScope.launch {
            when (val result =
                profileRepositoryUseCase.updateProfile(
                    profile?.fullName!!,
                    getUserAge(),
                    getUserAvatar()
                )) {
                is Result.Success -> {
                    messageEvent.value =
                        MessageEvent(textRes = R.string.profile_updated_successfully)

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


    fun checkNightMode() {
        updateNightMode(
            profileRepositoryUseCase.getNightMode(),
            profileRepositoryUseCase.getStartDay(),
            profileRepositoryUseCase.getEndDay()
        )
    }
}