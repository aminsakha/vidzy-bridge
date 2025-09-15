package ir.vidzy.app.viewmodel

import UiState
import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error.EmptyResult
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.TimerModel
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    var loggedInChildProfile: MutableLiveData<UserModel> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    // favourites
    val favouritesVideos: MutableLiveData<MutableList<Video>> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()

    val remainTimer: MutableLiveData<TimerModel> = MutableLiveData()

    val purchasedSubscriptionName: MutableLiveData<String> = MutableLiveData()


    var authorizedChildrenList: List<UserModel> = emptyList()
    private val _childrenState =
        MutableStateFlow<UiState<List<UserModel>>>(UiState.NotLoading)
    val otherChildrenState: StateFlow<UiState<List<UserModel>>> =
        _childrenState.asStateFlow()

    val userSwitched: MutableLiveData<Boolean> = MutableLiveData()


    private var deviceId: String? = null

    enum class ProfileState { LOADING, NOT_LOGIN, CHILD_LOGIN, PARENT_LOGIN, NOT_LOADING }

    val pageState: MutableLiveData<ProfileState> = MutableLiveData()
    private fun setPageState(profileState: ProfileState) {
        pageState.value = profileState
    }


    init {
        enterProfilePage()
        getFirebaseToken()
    }

    fun getParentPhoneNumber() = profileRepositoryUseCase.getSavedMobileNumber()

    fun getChildProfile() {
        // no need to update from remote because updated in home page
        profileRepositoryUseCase.getUserProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    loggedInChildProfile.value = result.data.toPresentation()
                    handlePageStateBaseOnProfileData(result.data.toPresentation())
                }

                is Result.Error -> {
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


    fun getUserName(): String? = loggedInChildProfile.value?.name

    fun getUserAge(): Int = loggedInChildProfile.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = loggedInChildProfile.value?.avatar

    fun getChildSsoId() = loggedInChildProfile.value?.ssoId

    fun authorizedChildrenListIsLoaded() = authorizedChildrenList.size != 0


    // favourites
    fun getFavourites() {
        viewModelScope.launch {
            when (val result = favouriteRepositoryUseCase.getFavourites(1, 3)) {
                is Result.Success -> {
                    val list = result.data
                    Logger.d("favourites", "getFavourites size is : ${list.size} ")
                    if (!list.isNullOrEmpty()) {
                        favouritesVideos.value =
                            list.toMutableList()
                    } else {
                        favouritesVideos.value = arrayListOf()
                    }
                }

                is Result.Error -> {
                    if (result.error == EmptyResult)
                        favouritesVideos.value = arrayListOf()
                }
            }
        }
    }

    fun removeFromFavourites(entityId: Long, postId: Long) {
        viewModelScope.launch {
            startLoading()
            when (val result =
                favouriteRepositoryUseCase.removeFromFavourites(
                    entityId,
                    postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    messageEvent.postValue(MessageEvent(textRes = R.string.video_remove_from_favourite))
                    getFavourites()
                }

                is Result.Error -> {
                    handleError(result.error)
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
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = authRepositoryUseCase.revokeToken().also {
                withContext(Dispatchers.Main) {
                    loading.value = false
                }
            }) {
                is Result.Success -> {
                    withContext(Dispatchers.Main) {
                        userLoggedOut.value = true
                    }
                }

                is Result.Error -> withContext(Dispatchers.Main) { handleError(result.error) }
            }
        }
    }

    /**
     *  switch account
     */

    fun getAuthorizedChildren() {

        if (otherChildrenState.value.isLoading())
            return

        _childrenState.value = UiState.Loading
        viewModelScope.launch {
            when (val result =
                authRepositoryUseCase.getAuthorizedChildren(isLoginProcess = false)) {
                is Result.Success -> {
                    _childrenState.value =
                        UiState.Data(result.data.map { dependentUser -> dependentUser.toPresentation() })
                }

                is Result.Error -> {
                    _childrenState.value = UiState.Error(result.error)
                }
            }
        }
    }

    fun switchAuthorizedChild(ssoId: Long) {
        setPageState(ProfileState.LOADING)
        viewModelScope.launch {
            when (val result = authRepositoryUseCase.switchAuthorizedChild(ssoId, deviceId)
                .also { setPageState(ProfileState.NOT_LOADING) }) {
                is Result.Success -> {
                    getChildProfile()
                    childSwitchedSuccessfulEvent()
                    userSwitched.value = true
                }

                is Result.Error -> {
                    errorEvent.postValue(result.error.toEvent())
                }
            }

        }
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
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        if (isMute.value == false) {
            muteBackgroundMusic()
            isMute.value = true
            baseRepositoryUseCase.setMusicState(true)
        } else {
            unMuteBackgroundMusic()
            isMute.value = false
            baseRepositoryUseCase.setMusicState(false)
        }
    }

    /**
     * Background music initialization
     */
    fun initializeBackgroundMusicState(context: Context?) {
        context?.let {
            initializeMediaPlayer(it)
            isMute.value = baseRepositoryUseCase.readMusicState()
            if (isMute.value!!)
                muteBackgroundMusic()
            else
                unMuteBackgroundMusic()
        }

    }

    /**
     * Media player initialization
     */
    private fun initializeMediaPlayer(context: Context) {
        MusicManager.getInstance().initializeMediaPlayer(context, R.raw.home_audio, true)
    }

    private fun muteBackgroundMusic() {
        MusicManager.getInstance().muteMusic()
    }

    private fun unMuteBackgroundMusic() {
        MusicManager.getInstance().unMuteMusic()
    }


    /**
     * get subscription time ends onCreate
     */

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            getLastActiveSubscriptionOfUserRemainedTime()
            getSubscriptionTimeEnds()
            subscriptionRepositoryUseCase.updateSubscriptionStatus()
            getSubscriptionTimeEnds()
        }
    }

    private fun getLastActiveSubscriptionOfUserRemainedTime() {
        viewModelScope.launch {
            when (val result =
                subscriptionRepositoryUseCase.getActiveSubscriptionOfUserInfo()) {
                is Result.Success -> {
                    val purchasedSubscription = result.data
                    calculateSubscriptionTimer(purchasedSubscription.remained / 1000)
                    purchasedSubscriptionName.value = purchasedSubscription.name
                }

                else -> {

                }
            }
        }
    }

    private fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds.value = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()
    }

    fun isZypodCollaborationSubscription() =
        subscriptionRepositoryUseCase.isZypodCollaborationSubscription()


    fun subscriptionStatusIsConfirm(): Boolean =
        subscriptionRepositoryUseCase.subscriptionStatusIsConfirm()

    fun userHasSubscription(timeEnd: Long): Boolean {
        return (subscriptionStatusIsConfirm() && (timeEnd - System.currentTimeMillis() > 0))
    }

    fun getSupportNumber() = profileRepositoryUseCase.getSupportNumber()

    /**
     * Timer calculator
     */
    private fun calculateSubscriptionTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute =
            TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second =
            TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        remainTimer.value = TimerModel(day, hours, minute, second)
    }

    fun decreaseRemainingTimer() {
        val decreasedRemainingTimeSeconds = remainTimer.value?.getTimeSec()?.minus(1)
        decreasedRemainingTimeSeconds?.let {
            calculateSubscriptionTimer(decreasedRemainingTimeSeconds)
        }

    }

    /**
     * event
     */

    fun enterProfilePage() {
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

    fun clickOnMenuProfileEvent() {
        eventManager.clickOnMenuProfileEvent()
    }

    fun clickOnSwitchAccountEvent() {
        eventManager.clickOnSwitchAccount()
    }

    fun childSwitchedSuccessfulEvent() {
        eventManager.childSwitchedSuccessful()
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