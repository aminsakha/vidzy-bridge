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
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PurchaseHistory
import ir.vidzy.domain.model.TimerModel
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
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

    val profile: MutableLiveData<UserModel> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()
    val dismissAvatarsPopup: MutableLiveData<Boolean> = MutableLiveData()

    // favourites
    val favouritesVideos: MutableLiveData<MutableList<Video>> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    val subscriptionTimeEnds: MutableLiveData<Long> = MutableLiveData()

    val remainTimer: MutableLiveData<TimerModel> = MutableLiveData()

    val purchasedSubscriptionName: MutableLiveData<String> = MutableLiveData()

    val isUserLoggedIn: MutableLiveData<Boolean> = MutableLiveData()


    init {
        profile.value = UserModel(0, null, null, 1)
        enterProfilePage()
    }

    fun checkUserLogin() {
        isUserLoggedIn.value = profileRepositoryUseCase.isLoggedIn()
    }

    fun getUserProfile() {
        viewModelScope.launch {
            // no need to update from remote because updated in home page
            profileRepositoryUseCase.getProfile(false).flowOn(Dispatchers.IO).onEach { result ->
                when (result) {
                    is Result.Success -> {
                        notLoggedIn.value = false
                        profile.value = result.data.toPresentation()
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


    private fun isAgeOk(age: Int): Boolean = age > 0

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)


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
                    if (result.error == Error.EmptyResult)
                        favouritesVideos.value = arrayListOf()
                }
            }
        }
    }

    fun removeFromFavourites(entityId: Long, postId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) { startLoading() }
            when (val result =
                favouriteRepositoryUseCase.removeFromFavourites(
                    entityId,
                    postId
                )
                    .also { withContext(Dispatchers.Main) { stopLoading() } }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.deleteFav(postId)
                    // delete
                    messageEvent.postValue(MessageEvent(textRes = R.string.video_remove_from_favourite))

                    getFavourites()
                }

                is Result.Error -> withContext(Dispatchers.Main) { handleError(result.error) }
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
    fun initializeBackgroundMusicState(context: Context) {
        initializeMediaPlayer(context)
        isMute.value = baseRepositoryUseCase.readMusicState()
        if (isMute.value!!)
            muteBackgroundMusic()
        else
            unMuteBackgroundMusic()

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
            when (val result = subscriptionRepositoryUseCase.getActiveSubscriptionOfUserInfo()) {
                is Result.Success -> {
                    val purchasedSubscription = result.data
                    calculateLeagueTimer(purchasedSubscription.remained / 1000)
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


    fun hasSubscription(): Boolean = subscriptionRepositoryUseCase.hasSubscription()

    fun getSupportNumber() = profileRepositoryUseCase.getSupportNumber()

    /**
     * Timer calculator
     */
    private fun calculateLeagueTimer(seconds: Long) {
        val day = TimeUnit.SECONDS.toDays(seconds).toInt()
        val hours = TimeUnit.SECONDS.toHours(seconds) - day * 24
        val minute = TimeUnit.SECONDS.toMinutes(seconds) - TimeUnit.SECONDS.toHours(seconds) * 60
        val second = TimeUnit.SECONDS.toSeconds(seconds) - TimeUnit.SECONDS.toMinutes(seconds) * 60
        remainTimer.value = TimerModel(day, hours, minute, second)
    }

    fun decreaseRemainingTimer() {
        val decreasedRemainingTimeSeconds = remainTimer.value?.getTimeSec()?.minus(1)
        decreasedRemainingTimeSeconds?.let {
            calculateLeagueTimer(decreasedRemainingTimeSeconds)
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


    fun sendClickOnEditProfile() {
        eventManager.clickOnEditProfile()
    }

    fun clickOnMenuProfileEvent() {
        eventManager.clickOnMenuProfileEvent()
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