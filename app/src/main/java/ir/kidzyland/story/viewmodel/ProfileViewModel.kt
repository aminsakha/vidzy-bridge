package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.AuthRepositoryUseCase
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.UserModel
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val favouriteRepositoryUseCases: FavouriteRepositoryUseCases,
    private val eventManager: EventManager
) : BaseViewModel() {

    var profile: UserModel? = null
    val name: MutableLiveData<String?> = MutableLiveData()
    val avatar: MutableLiveData<String?> = MutableLiveData()

    val emptyNameError: MutableLiveData<Boolean> = MutableLiveData()
    val zeroAgeError: MutableLiveData<Boolean> = MutableLiveData()

    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val closeProfileActivity: MutableLiveData<Boolean> = MutableLiveData()
    val profileNoDataViewStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()


    var authorizedChildrenList: MutableLiveData<List<UserModel>> = MutableLiveData()
    var childrenIsLoading = MutableLiveData<Boolean>()
    val userSwitched: MutableLiveData<Boolean> = MutableLiveData()


    private var deviceId: String? = null

    enum class ProfileState { LOADING, NOT_LOGIN, CHILD_LOGIN, PARENT_LOGIN, NOT_LOADING }


    val pageState: MutableLiveData<ProfileState> = MutableLiveData()
    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }


    init {
        getChildProfile()
        zeroAgeError.value = false
        emptyNameError.value = false

        getFirebaseToken()
    }

    fun getUserPhoneNumber() = profile?.phoneNumber

    fun getChildProfile() {
        profileRepositoryUseCase.getUserProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    profile = result.data.toPresentation()
                    handlePageStateBaseOnProfileData(result.data.toPresentation())
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        setPageState(ProfileState.NOT_LOGIN)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun handlePageStateBaseOnProfileData(userModel: UserModel) {
        if (userModel.isParentLoggedIn()) {
            setPageState(ProfileState.PARENT_LOGIN)
        }
        if (userModel.isChildLoggedIn())
            setPageState(ProfileState.CHILD_LOGIN)
    }

    fun getUserName(): String? = profile?.name

    fun getUserAge(): Int = profile?.age ?: 0

    fun getUserAvatar(): String? = profile?.avatar

    private fun isAgeOk(): Boolean {
        profile?.let {
            profile!!.age?.let {
                return (profile!!.age!! > 0)
            }
        }
        return false
    }

    fun authorizedChildrenListIsLoaded(): Boolean {
        return authorizedChildrenList.value?.isNotEmpty() == true
    }

    private fun isNameOk(): Boolean {
        profile?.let {
            return !TextUtils.isEmpty(profile!!.name)
        }
        return false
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

    /**
     *  switch account
     */

    fun getAuthorizedChildren() {

        if (childrenIsLoading.value == true)
            return

        childrenIsLoading.value = true
        viewModelScope.launch {
            delay(5000)
            when (val result =
                authRepositoryUseCase.getAuthorizedChildren(isLoginProcess = false)
                    .also { childrenIsLoading.value = false }) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        //there is not authorized children
                        authorizedChildrenList.value = emptyList<UserModel>()
                    } else {
                        //check is child logged in or not, if not , must login with first child
                        authorizedChildrenList.value = result.data.map { dependentUser ->
                            dependentUser.toPresentation()
                        }.toMutableList()
                    }
                }

                is Result.Error -> {
                    stopLoading()
                    when (result.error) {
                        Error.NotLoggedIn -> {
                            setPageState(ProfileState.NOT_LOGIN)
                        }

                        else -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }

                else -> {}
            }
        }
    }

    fun switchAuthorizedChild(ssoId: Long) {
        setPageState(ProfileState.LOADING)
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.switchAuthorizedChild(ssoId, deviceId ?: "").also {
                    setPageState(ProfileState.NOT_LOADING)
                }) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) {
                        setPageState(ProfileState.CHILD_LOGIN)
                        delay(100)
                        getChildProfile()
                        userSwitched.value = true
                    }
                }

                is Result.Error -> {
                    errorEvent.postValue(result.error.toEvent())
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
                    resetNightMode()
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

    private fun resetNightMode() {
        profileRepositoryUseCase.setNightMode(NightMode.AUTO.name)
    }
}