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
import ir.vidzy.app.util.SingleLiveEvent
import ir.vidzy.app.util.extension.deleteFile
import ir.vidzy.app.util.extension.vpnIsConnected
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SubscriptionActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Film
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.usecase.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val settingRepositoryUseCase: SettingRepositoryUseCase
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    //videos
    private var videosPageNumber = 1
    private var hasMoreVideos = true
    val homeVideos: MutableLiveData<MutableList<HomeGroupModel>> = MutableLiveData()
    val videosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val dataCleared: MutableLiveData<Boolean> = MutableLiveData()
    val promotionReady: SingleLiveEvent<PromotionModel> = SingleLiveEvent()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    //subscription
    val userUsageSubscriptionStatus: MutableLiveData<UsageSubscriptionStatus> = MutableLiveData()


    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    val vpnIsConnected: MutableLiveData<Boolean> = MutableLiveData()

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    private var canSendHomeListEvent = true
    private var canSendBannerListEvent = true

    val mainPageState: MutableLiveData<MainPageState> = MutableLiveData()

    enum class MainPageState {
        PROFILE, HOME, DOWNLOAD
    }


    init {
        // set initial value
        isMute.value = false
        vpnIsConnected.value = false

        setMainPageState(MainPageState.HOME)


        //TODO has not been tested , so it was commented.
//        getUsageSubscriptionStatus()
    }

    /**
     * page state
     */
    fun setMainPageState(mainPageState: MainPageState) {
        this.mainPageState.value = mainPageState
    }

    fun isHomePageState() = mainPageState.value == MainPageState.HOME
    fun isProfilePageState() = mainPageState.value == MainPageState.PROFILE
    fun isDownloadsPageState() = mainPageState.value == MainPageState.DOWNLOAD


    fun checkProgressiveDownloaderFiles(context: Context) {
        viewModelScope.launch {
            if (!updateRepositoryUseCases.isDeletedProgressiveDownloaderFiles()) {
                //todo find and delete files
                context.filesDir.listFiles()?.let { files ->
                    for (file in files) {
                        Logger.d(
                            "downloadedFile",
                            "file name is : ${file.name} and size is : ${file.length()}"
                        )
                        if (file.isFile && file.length() > 10 * 1024 * 1024) {
                            try {
                                context.deleteFile(file.name)
                            } catch (exception: Exception) {
                                Logger.d(
                                    "downloadedFile",
                                    "delete exception : ${exception.message}"
                                )
                            }
                        }
                    }
                    updateRepositoryUseCases.setDeletedProgressiveDownloaderFiles()
                }
            }
        }

    }


    fun getProfile() {
        profileRepositoryUseCase.getProfile(true).flowOn(Dispatchers.IO).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    profileUpdated.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn)
                        notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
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

    fun checkFirstTimeGettingPatentSetting() {
        viewModelScope.launch {
            settingRepositoryUseCase.checkFirstTimeGettingPatentSetting()
        }
    }

    //TODO has not been tested , so it was commented.
    private fun getUsageSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.checkUserUsageSubscriptionStatus()) {
                is Result.Success -> {
                    userUsageSubscriptionStatus.value = result.data
                }

                is Result.Error -> {
                    Logger.d("Error , getting user usage subscription status ")
                }
            }
        }
    }

    private fun handleNoVideo(error: Error? = null) {
        if (videosPageNumber == 1) {
            when (error) {
                is Error.Internet -> {
                    setNoInternet()
                }

                else -> videoEmptyState.postValue(EmptyStateCause.Server)
            }

        } else {
            error?.let { handleError(it) }
            hasMoreVideos = false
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
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data - System.currentTimeMillis() > 0
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }

    /**
     * Check For Update
     */

    fun checkForUpdate(context: Context) {
        viewModelScope.launch {
            when (val result = updateRepositoryUseCases.checkForUpdate(
                BuildConfig.VERSION_CODE,
                BuildConfig.FLAVOR
            )) {
                is Result.Success -> {
                    if (result.data.needForceLogout && isUserLoggedIn()) {
                        userLoggedOut.value = true
                    }
                    val updateInfoModel = result.data.toPresentation()
                    if (updateInfoModel.isUpdateReady) {
                        updateReady.value = updateInfoModel
                    } else {
                        if (updateInfoModel.isForceUpdate) {
                            // if update not ready, but forceUpdate is true, means user data cleared
                            dataCleared.postValue(true)
                        } else {
                            getPromotionBanner(context)
                        }
                    }
                }

                is Result.Error -> {
                    Logger.d("Error in checking for update ")
                }
            }
            updateActiveSubscriptionStatus()
        }
    }

    /**
     * Promotion
     */

    private fun getPromotionBanner(context: Context) {
        viewModelScope.launch {
            val result = baseRepositoryUseCase.checkForPromotion().also { isVpnConnected(context) }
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

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    fun clickOnPremiumIconHomePage() {
        eventManager.clickOnPremiumIconHomePage()
    }

    fun clickOnDownloadIconHomePage() {
        eventManager.clickOnDownloadIconHomePage()
    }

    fun clickOnProfileIconHomePage() {
        eventManager.clickOnProfileIconHomePage()
    }

    fun sendClickOnFilmIconHomePage() {
        eventManager.clickOnFilmIconHomePage()
    }

    fun sendClickOnCollectionIconHomePage() {
        eventManager.clickOnCollectionIconHomePage()
    }

    fun sendClickOnSearchIconHomePage() {
        eventManager.clickOnSearchIconHomePage()
    }

    fun sendClickOnNoUpdateDialog() {
        eventManager.clickOnNoUpdateDialog()
    }

    fun sendClickOnYesUpdateDialog() {
        eventManager.clickOnYesUpdateDialog()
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

    fun resumeBackgroundMusicState() {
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

    fun isVpnConnected(context: Context) {
        viewModelScope.launch {
            delay(500)
            Log.d("isVpnConnected", "isVpnConnected  :  ${context.vpnIsConnected()}")
            vpnIsConnected.value = context.vpnIsConnected()
        }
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