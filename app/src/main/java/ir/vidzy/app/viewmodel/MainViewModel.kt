package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.text.TextUtils
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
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

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    init {
        // set initial value
        isMute.value = false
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

    fun getUserAvatar(): String? = profileUpdated.value?.avatar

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
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let { seconds ->
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(seconds.toInt() * 1000L)
                subscriptionTimeEnds = seconds.toLong()
            }
            subscriptionActivated.value = true
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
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

    private fun sendOpenAppLoginModeEvent() {
        firebaseEvent.openAppLoginMode()
    }


    fun sendOpenSubscriptionFromProfilePage() {
        firebaseEvent.openSubscriptionFromProfilePage()
    }

    /**
     * Metrix send events methods
     */

    private fun sendMetrixOpenAppLoginModeEvent() {
        metricsEvent.openAppLoginMode()
    }

    fun sendMetrixOpenSubscriptionFromProfilePage() {
        metricsEvent.openSubscriptionFromProfilePage()
    }


    fun sendClickOnVideo(title: String) {
        firebaseEvent.clickOnVideo(title)
        metricsEvent.clickOnVideo(title)
    }


}