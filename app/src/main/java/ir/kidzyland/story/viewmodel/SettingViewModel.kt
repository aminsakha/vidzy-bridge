package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.util.messageHandler.MessageEvent
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    var profile: UserModel? = null
    val name: MutableLiveData<String?> = MutableLiveData()
    val age: MutableLiveData<Int?> = MutableLiveData()
    val avatar: MutableLiveData<String?> = MutableLiveData()
    var nightModeSwitch: MutableLiveData<String> = MutableLiveData()


    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val profileEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()


    init {
        getProfile()
    }

    fun getProfile() {
        profileRepositoryUseCase.getProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false

//                    profile = result.data.toPresentation()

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

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    fun setNighMode(nightMode: NightMode) {
        profileRepositoryUseCase.setNightMode(nightMode.name)
        nightModeSwitch.value = nightMode.name
        checkNightMode()
    }

    fun checkNightMode() {
        nightModeSwitch.value = profileRepositoryUseCase.getNightMode()
        updateNightMode(
            profileRepositoryUseCase.getNightMode(),
            profileRepositoryUseCase.getStartDay(),
            profileRepositoryUseCase.getEndDay()
        )
    }
}