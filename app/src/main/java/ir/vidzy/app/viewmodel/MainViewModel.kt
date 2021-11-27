package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.text.TextUtils
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.*
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.extension.containForbiddenNames
import ir.vidzy.app.util.extension.containPhoneNumber
import ir.vidzy.app.util.extension.onlyContainNumber
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.FirebaseEvent
import ir.vidzy.data.firebase.MetricsEvent
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.domain.usecase.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

class MainViewModel @ViewModelInject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val firebaseEvent: FirebaseEvent,
    private val metricsEvent: MetricsEvent
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    //serials
    val serialsLoading: MutableLiveData<Boolean> = MutableLiveData()
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    private var serialPageNum = 1
    private var hasMoreSerials = true

    //videos
    val newQueryVideos: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()
    val newTagsVideos: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()
    val videosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private val videoGroups: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()

    // edit profile dialog
    val avatars: MutableLiveData<MutableList<AvatarsModel>> = MutableLiveData()
    val dismissEditProfilePopup: MutableLiveData<Boolean> = MutableLiveData()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    init {
        // set initial value
        isMute.value = false
        profileUpdated.value = UserModel(0, null, null, 0)

        serials.value = arrayListOf()
        videoGroups.value = arrayListOf()
        EventBus.getDefault().register(this)
    }


    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile()) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    notLoggedIn.value = true
                }
            }
        }
    }

    fun getUserName(context: Context): String? = profileUpdated.value?.getDisplayName(context)

    fun getUserAge(): Int = profileUpdated.value?.age ?: kotlin.run { 0 }

    fun getUserAvatar(): String? = profileUpdated.value?.avatar

    private fun isAgeOk(age: Int): Boolean = age > 0

    private fun isNameOk(name: String): Boolean = !TextUtils.isEmpty(name)

    fun hasActiveSubscription(): Boolean = subscriptionTimeEnds > 0

    fun getSubscriptionTimeLeft(): Long = subscriptionTimeEnds

    fun updateProfile(newUserName: String, newAge: Int, newAvatar: String?) {
        if (!isNameOk(newUserName)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_name)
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

        if (!isAgeOk(newAge)) {
            errorEvent.value = ErrorEvent(textRes = R.string.dialog_update_profile_no_age)
            return
        }

        if (!hasConnection())
            return

        if (isLoading())
            return

        startLoading()
        viewModelScope.launch {
            when (val result =
                profileRepositoryUseCase.updateProfile(newUserName, newAge, newAvatar)) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    messageEvent.value =
                        MessageEvent(textRes = R.string.profile_updated_successfully)
                    // set new age
                    val currentProfile = profileUpdated.value!!
                    currentProfile.age = newAge
                    currentProfile.fullName = newUserName
                    currentProfile.avatar = newAvatar

                    profileUpdated.value = currentProfile
                }
                is Result.Error -> handleError(result.error)
            }
            dismissEditProfilePopup.value = true
            stopLoading()
        }
    }

    fun getAvatars() {
        if (!hasConnection())
            return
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
     * Get main menu's items
     */

    private fun getAllSerials() {
        if (!hasConnection())
            return

        serialsLoading.value?.let {
            if (it)
                return
        }

        if (!hasMoreSerials)
            return

        serialsLoading.value = true
        viewModelScope.launch {
            when (val response = serialRepositoryUseCase.getAllSerials(page = serialPageNum)
                .also { serialsLoading.value = false }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        hasMoreSerials = false
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        serials.value?.addAll(result)
                        serialsUpdated.value = result.toMutableList()
                        serialPageNum += 1
                    }
                }
                is Result.Error -> handleError(response.error)
            }
        }
    }

    /**
     * Get home page lists
     */

    fun loadHomeData(refresh: Boolean = false) {
        viewModelScope.launch {
            if (videoGroups.value.isNullOrEmpty()) {
                getAllQueryVideos(refresh)
                delay(1000)
                getAllTagsVideos(refresh)

            }

            delay(3000)
            if (serials.value.isNullOrEmpty()) {
                hasMoreSerials = true
                serialPageNum = 1
                getAllSerials()
            }
        }
    }

    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        secondsLeft?.let {
            subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
            subscriptionTimeEnds = it.toLong()
        }
        subscriptionActivated.value = true
        messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        sendOpenSubscriptionFromProfilePageBuy()
        sendMetrixOpenSubscriptionFromProfilePageBuy()
    }

    fun isHomeDataLoaded(): Boolean = !videoGroups.value.isNullOrEmpty()

    fun refreshHomeData() {
        newQueryVideos.value?.clear()
        newTagsVideos.value?.clear()
        videoGroups.value?.clear()
        loadHomeData(true)
    }

    private fun getAllQueryVideos(refresh: Boolean) {
        if (!hasConnection())
            return

        noConnectionError.value = false
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getMainPageQueryVideos(refresh)) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        val newVideos = result.data.map { it.toPresentation() }.toMutableList()
                        newQueryVideos.value = newVideos
                        videoGroups.value!!.addAll(0, newVideos)
                    }
                }
                is Result.Error -> {
                    noConnectionError.value = true
                    handleError(result.error)
                }
            }
        }
    }

    private fun getAllTagsVideos(refresh: Boolean) {
        if (!hasConnection())
            return

        videosLoading.value = true
        noConnectionError.value = false
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getMainPageTagsVideos(refresh)) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        val tagVideos = result.data.map { it.toPresentation() }.toMutableList()
                        newTagsVideos.value = tagVideos
                        videoGroups.value!!.addAll(tagVideos)
                        videosLoading.value = false
                    }
                }
                is Result.Error -> {
                    videosLoading.value = false
                    noConnectionError.value = true
                    handleError(result.error)
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onOneTagDataReceived(videoGroup: VideoGroup) {
        if (videosLoading.value == true)
            videosLoading.value = false
        noConnectionError.value = false
        val tagVideos = videoGroup.toPresentation()
        newTagsVideos.value = mutableListOf(tagVideos)
        videoGroups.value!!.add(tagVideos)
    }

    /**
     * get subscription time ends onResume
     */

    fun getSubscriptionTimeEnds() {
        subscriptionTimeEnds = subscriptionRepositoryUseCase.getSubscriptionTimeEnds()
        if (subscriptionTimeEnds - System.currentTimeMillis() > 0)
            subscriptionActivated.value = true
    }

    /**
     * update subscription status each time main opens
     */

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val response = subscriptionRepositoryUseCase.getSubscriptionStatus()) {
                is Result.Success -> {
                    subscriptionTimeEnds = response.data
                    if (subscriptionTimeEnds - System.currentTimeMillis() > 0)
                        subscriptionActivated.value = true
                }
            }
        }
    }

    /**
     * Check For Update
     */

    fun checkForUpdate() {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(BuildConfig.VERSION_CODE)) {
                is Result.Success -> {
                    updateReady.value = result.data.toPresentation()
                }
            }
        }
    }

    /**
     * Log out
     */
    fun logout() {
        if (!hasConnection())
            return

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
     * start playing song
     */
    fun playMainIntro(context: Context) {
        viewModelScope.launch {
            if (MusicManager.getInstance().mediaPlayer == null) {
                delay(500)
                MusicManager.getInstance().play(context, R.raw.home_audio, true)
            }
        }
    }

    fun stopMainInto() {
        MusicManager.getInstance().stopMusic()
    }

    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
        } else {
            MusicManager.getInstance().unMuteMusic()
        }
        isMute.value = MusicManager.getInstance().isMute
    }

    override fun onCleared() {
        EventBus.getDefault().unregister(this)
        super.onCleared()
    }

    /**
     * Firebase send events methods
     */

    private fun sendOpenAppLoginModeEvent(id: Long) {
        Logger.d("firebase sendOpenAppLoginModeEvent")
        firebaseEvent.openAppLoginMode(id = id)
    }

    private fun sendNotLoadingHomePageListsEvent(){
        Logger.d("firebase sendNotLoadingHomePageListsEvent")
        firebaseEvent.notLoadingHomePageListsEvent()
    }

    fun sendOpenSubscriptionFromProfilePage (){
        Logger.d("firebase sendOpenSubscriptionFromProfilePage")
        firebaseEvent.openSubscriptionFromProfilePage()
    }
    private fun sendOpenSubscriptionFromProfilePageBuy (){
        Logger.d("firebase sendOpenSubscriptionFromProfilePageBuy")
        firebaseEvent.openSubscriptionFromProfilePageBuy()
    }

    /**
     * Metrix send events methods
     */

    private fun sendMetrixOpenAppLoginModeEvent(id: Long) {
        Logger.d("Metrix sendOpenAppLoginModeEvent")
        metricsEvent.openAppLoginMode(id = id)
    }

    private fun sendMetrixNotLoadingHomePageListsEvent(){
        Logger.d("Metrix sendNotLoadingHomePageListsEvent")
        metricsEvent.notLoadingHomePageListsEvent()
    }

    fun sendMetrixOpenSubscriptionFromProfilePage (){
        Logger.d("Metrix sendOpenSubscriptionFromProfilePage")
        metricsEvent.openSubscriptionFromProfilePage()
    }
    private fun sendMetrixOpenSubscriptionFromProfilePageBuy (){
        Logger.d("Metrix sendOpenSubscriptionFromProfilePageBuy")
        metricsEvent.openSubscriptionFromProfilePageBuy()
    }

}