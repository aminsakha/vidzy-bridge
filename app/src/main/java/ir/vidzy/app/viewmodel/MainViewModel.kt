package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.hilt.lifecycle.ViewModelInject
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.*
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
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
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    //serials
    val serialsLoading: MutableLiveData<Boolean> = MutableLiveData()
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    private var serialPageNum = 1
    private var hasMoreSerials = true

    //videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<VideoGroupModel>> = MutableLiveData()
    val videosLoading: MutableLiveData<Boolean> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val dataCleared: MutableLiveData<Boolean> = MutableLiveData()
    val promotionReady: MutableLiveData<PromotionModel> = MutableLiveData()

    private var subscriptionTimeEnds: Long = 0
    val subscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()


    init {
        // set initial value
        isMute.value = false
        homeVideos.value = arrayListOf()
        serials.value = arrayListOf()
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
     * Get home page lists
     */

    fun loadHomeData() {
        viewModelScope.launch {
            if (homeVideos.value.isNullOrEmpty()) {
                hasMoreVideos = true
                videosPageNumber = 1
                getHomeVideos()
            }

            delay(3000)

            if (serials.value.isNullOrEmpty()) {
                hasMoreSerials = true
                serialPageNum = 1
                getAllSerials()
            }
        }
    }

    fun isHomeDataLoaded(): Boolean = !homeVideos.value.isNullOrEmpty()

    private fun getHomeVideos() {
        if (!hasConnection())
            return

        if (!hasMoreVideos)
            return

        videosLoading.value = true
        noConnectionError.value = false
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getHomePageVideos(videosPageNumber)) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        homeVideos.value = result.data.map { it.toPresentation() }.toMutableList()
                        videosPageNumber += 1
                    } else {
                        handleNoVideo()
                    }
                }
                is Result.Error -> {
                    handleNoVideo()
                    handleError(result.error)
                }
            }
            videosLoading.value = false
        }
    }

    private fun handleNoVideo() {
        if (videosPageNumber == 1) {
            noConnectionError.value = true
        }
        hasMoreVideos = false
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

    /**
     * Load home data
     */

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

    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            val response = subscriptionRepositoryUseCase.getSubscriptionStatus()
            if (response is Result.Success) {
                subscriptionTimeEnds = response.data
                if (subscriptionTimeEnds - System.currentTimeMillis() > 0)
                    subscriptionActivated.value = true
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
                    val updateInfoModel = result.data.toPresentation()
                    if (updateInfoModel.isUpdateReady) {
                        updateReady.value = updateInfoModel
                    }else{
                        if (updateInfoModel.isForceUpdate) {
                            // if update not ready, but forceUpdate is true, means user data cleared
                            dataCleared.postValue(true)
                        } else {
                            getPromotionBanner()
                        }
                    }
                }
                is Result.Error -> {
//                    getPromotionBanner()
                }
            }
            updateActiveSubscriptionStatus()
        }
    }

    /**
     * Promotion
     */

    private fun getPromotionBanner() {
        viewModelScope.launch {
            val result = baseRepositoryUseCase.checkForPromotion()
            if (result is Result.Success) {
                promotionReady.value = result.data.toPresentation()
            }
        }
    }

    fun sendBannerClickedEvent() {
        eventManager.clickOnBannerEvent()
    }

    fun seenThePromotion(id: String) = baseRepositoryUseCase.seeThePromotion(id)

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
            isMute.value = true
        } else {
            MusicManager.getInstance().unMuteMusic()
            isMute.value = false
        }
    }

    /**
     * Firebase send events methods
     */

    fun sendClickOnVideo(title: String) {
        eventManager.clickOnVideo(title)
    }


}