package ir.vidzy.app.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.*
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val serialRepositoryUseCase: SerialRepositoryUseCase,
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager,
    private val preferences: VidzyPreferences,
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    //serials
    val serialsLoading: MutableLiveData<Boolean> = MutableLiveData()
    private val serials: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialsUpdated: MutableLiveData<MutableList<SerialModel>> = MutableLiveData()
    val serialEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var serialPageNum = 1

    private var hasMoreSerials = true

    //videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<HomeGroupModel>> = MutableLiveData()
    val videosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val dataCleared: MutableLiveData<Boolean> = MutableLiveData()
    val promotionReady: MutableLiveData<PromotionModel> = MutableLiveData()

    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    private var canSendHomeListEvent = true
    private var canSendBannerListEvent = true


    init {
        // set initial value
        isMute.value = false
        homeVideos.value = arrayListOf()
        serials.value = arrayListOf()

    }


    fun getProfile() {
        viewModelScope.launch {
            when (val result = profileRepositoryUseCase.getProfile(true)) {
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

    /**
     * Get home page lists
     */

    fun loadHomeData() {
        viewModelScope.launch {
            if (homeVideos.value.isNullOrEmpty()) {
                hasMoreVideos = true
                videosPageNumber = 1
                getHomeData()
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

    private fun getHomeData() {

        if (!hasMoreVideos)
            return

        videosLoading.value = true
        videoEmptyState.postValue(EmptyStateCause.None)

        viewModelScope.launch {
            when (val response = videoRepositoryUseCase.getHomeData(1)) {
                is Result.Success -> {
                    if (!response.data.isNullOrEmpty()) {
                        homeVideos.value = response.data.map { it.toPresentation() }.toMutableList()
                        videosPageNumber += 1
                    } else {
                        handleNoVideo()
                    }
                }
                is Result.Error -> {
                    handleNoVideo(response.error)
                }
            }
            videosLoading.value = false
        }
    }

    private fun handleNoVideo(error: Error? = null) {
        if (videosPageNumber == 1) {
            videoEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreVideos = false
        }
    }

    /**
     * Get main menu's items
     */

    private fun getAllSerials() {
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
                        handleNoSerials()
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        serials.value?.addAll(result)
                        serialsUpdated.value = result.toMutableList()
                        serialPageNum += 1
                    }
                }
                is Result.Error -> handleNoSerials(response.error)
            }
        }
    }

    private fun handleNoSerials(error: Error? = null) {
        if (serialPageNum == 1) {
            serialEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreSerials = false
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
            }
            sendIsBoughtSubscription()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else {
            sendPaymentIsNotSuccessful()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
        }
    }


    /**
     * update subscription status each time main opens
     */

    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            subscriptionRepositoryUseCase.updateSubscriptionStatus()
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
                    } else {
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
     * Firebase send events methods
     */

    fun sendClickOnVideo(title: String) {
        eventManager.clickOnVideo(title)
    }


    /**
     * Media player initialization
     */
    private fun initializeMediaPlayer(context: Context) {
        MusicManager.getInstance().initializeMediaPlayer(context, R.raw.home_audio, true)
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

    private fun muteBackgroundMusic() {
        MusicManager.getInstance().muteMusic()
    }

    private fun unMuteBackgroundMusic() {
        MusicManager.getInstance().unMuteMusic()
    }

    fun isUserLoggedIn(): Boolean {
        return preferences.isUserLoggedIn()
    }

    fun showSubscriptionActivity(context: Context) {
        val intent = Intent(context, SubscriptionActivity::class.java)
        context.startActivity(intent)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }


    /**
     * Firebase send events methods
     */
    fun sendHomeScreenEndListEvent() {
        if (canSendHomeListEvent) {
            eventManager.homeScreenEndList()
            canSendHomeListEvent = false
        }
    }

    /**
     * Firebase send events methods
     */
    fun sendClickOnHomeBanner(parameter: String) {
        eventManager.clickOnHomeBannerEvent(parameter)
    }

    /**
     * Firebase send events methods
     */
    fun sendHomeBannerEndList() {
        if (canSendBannerListEvent) {
            eventManager.scrolledToEndHomeEndList()
            canSendBannerListEvent = false
        }
    }


}