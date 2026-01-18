package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.PromotionModel
import ir.vidzy.app.model.SubscriptionModel
import ir.vidzy.app.model.UpdateInfoModel
import ir.vidzy.app.model.UserModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.SingleLiveEvent
import ir.vidzy.app.util.extension.vpnIsConnected
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.PeriodType
import ir.vidzy.domain.model.UsageSubscriptionStatus
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.BaseRepositoryUseCase
import ir.vidzy.domain.usecase.GetAuthorizedChildrenUseCase
import ir.vidzy.domain.usecase.GetUserProfileUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SettingRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import ir.vidzy.domain.usecase.UpdateUserProfileUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val updateRepositoryUseCases: UpdateRepositoryUseCases,
    private val baseRepositoryUseCase: BaseRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val eventManager: EventManager,
    private val settingRepositoryUseCase: SettingRepositoryUseCase,
    private val authRepositoryUseCase: AuthRepositoryUseCase,
    private val getAuthorizedChildrenUseCase: GetAuthorizedChildrenUseCase
) : BaseViewModel() {

    val profileUpdated: MutableLiveData<UserModel> = MutableLiveData()

    // update
    val updateReady: MutableLiveData<UpdateInfoModel> = MutableLiveData()
    val dataCleared: MutableLiveData<Boolean> = MutableLiveData()
    val promotionReady: SingleLiveEvent<PromotionModel> = SingleLiveEvent()
    val userLoggedOut: MutableLiveData<Boolean> = MutableLiveData()

    //subscription
    val userUsageSubscriptionStatus: MutableLiveData<UsageSubscriptionStatus> = MutableLiveData()

    val zypodCollaborationSubscriptionActivated: MutableLiveData<Boolean> = MutableLiveData()

    // It is false by default. It will be set to true when the app starts from the splash screen,
    // and then it will be set back to false after checking for authorized children on the home page.
    var needToCheckAuthorizedChildren: Boolean = false
    val needForceLogout: MutableLiveData<Boolean> = MutableLiveData()



    val isMute: MutableLiveData<Boolean> = MutableLiveData()

    val vpnIsConnected: MutableLiveData<Boolean> = MutableLiveData()

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    val mainPageState: MutableLiveData<MainPageState> = MutableLiveData()

    val isPaymentSuccess: MutableLiveData<Boolean> = MutableLiveData()
    val isPaymentFailed: MutableLiveData<Boolean> = MutableLiveData()
    var selectedPlane: SubscriptionModel? = null

    enum class MainPageState {
        PROFILE, HOME, DOWNLOAD, CHALLENGE
    }


    init {
        // set initial value
        updateProfile()
        isMute.value = true
        vpnIsConnected.value = false
        setMainPageState(MainPageState.HOME)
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
    fun isChallengePageState() = mainPageState.value == MainPageState.CHALLENGE


    fun checkProgressiveDownloaderFiles(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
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

    private fun updateProfile() {
        viewModelScope.launch {
            when (updateUserProfileUseCase()) {
                is Result.Success -> {}
                is Result.Error -> {}
            }
        }
    }

    fun getProfile() {
        getUserProfileUseCase().onEach { result ->
            if (result == null) {
                notLoggedIn.value = true
                return@onEach
            }

            notLoggedIn.value = false
            profileUpdated.value = result.toPresentation()

            // check children authorization
            val isNotCached = !result.isCached
            val isUnauthorized = profileUpdated.value?.isAuthorized == false
            val isChild = profileUpdated.value?.isChildLoggedIn() == true

            if (isNotCached && isUnauthorized && isChild) {
                logout()
                return@onEach
            }

            if (isNotCached && isUnauthorized && needToCheckAuthorizedChildren) {
                getAuthorizedChildren()
            }
        }.launchIn(viewModelScope)
    }

    private fun getAuthorizedChildren() {
        viewModelScope.launch {
            when (val response = getAuthorizedChildrenUseCase().also {
                needToCheckAuthorizedChildren = false
            }) {
                is Result.Success -> {
                    if (response.data.isNotEmpty()) {
                        needForceLogout.value = true
                    }
                }

                else -> {
                    //do nothing
                }
            }


        }
    }

    fun mustCheckAuthorizedChildren() {
        needToCheckAuthorizedChildren = true
    }


    fun checkFirstTimeGettingPatentSetting() {
        viewModelScope.launch(Dispatchers.IO) {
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

                else -> {}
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
        val productName = paymentUri?.getQueryParameter("name")
        val price = paymentUri?.getQueryParameter("price")
        val trackingId = paymentUri?.getQueryParameter("trackingId")

        selectedPlane = SubscriptionModel(
            name = productName ?: "",
            price = price?.toInt() ?: 0,
            voucher = trackingId,
            id = 0,
            periodType = PeriodType.DAILY,
            periodCount = 0,
            taxRate = 0f,
            seconds = 0L,
            cafeBazarProductId = "",
            myketProductId = "",
            productId = 0L,
            imageHash = null,
            beforeDiscountPrice = 0,
            discountPrice = 0
        )

        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let { seconds ->
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(seconds.toInt() * 1000L)
            }
            sendIsBoughtSubscription()
            isPaymentSuccess.value = true
        } else {
            sendPaymentIsNotSuccessful()
            isPaymentFailed.value = true
        }
    }


    /**
     * update subscription status each time main opens
     */

    fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data - System.currentTimeMillis() > 0
                    if (!hasPremiumService.value!!)
                        checkAndActiveZypodCollaborationSubscription()
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }

                else -> {}
            }
        }
    }

    /**
     * Check For Update
     */

    fun checkForSubscriptionAndAppUpdate(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = updateRepositoryUseCases.checkForUpdate(
                BuildConfig.VERSION_CODE,
                BuildConfig.FLAVOR
            )) {
                is Result.Success -> {
                    if (result.data.needForceLogout && isUserLoggedIn()) {
                        userLoggedOut.postValue(true)
                    }
                    val updateInfoModel = result.data.toPresentation()
                    if (updateInfoModel.isUpdateReady) {
                        updateReady.postValue(updateInfoModel)
                    } else {
                        if (updateInfoModel.isForceUpdate) {
                            // if update not ready, but forceUpdate is true, means user data cleared
                            dataCleared.postValue(true)
                        } else {
                            delay(3000)
                            getPromotionBanner(context)
                        }
                    }
                }

                is Result.Error -> {
                    Logger.d("Error in checking for update ")
                }

                else -> {}
            }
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

    fun showPromotionBannerEvent() {
        eventManager.showPromotionBannerEvent()
    }

    fun endPromotionVideoBannerEvent() {
        eventManager.endPromotionVideoBannerEvent()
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

    fun clickOnDownloadIconHomePage() {
        eventManager.clickOnDownloadIconHomePage()
    }

    fun clickOnHomeIconNavigation() {
        eventManager.clickOnHomeIconNavigation()
    }

    fun clickOnProfileIconHomePage() {
        eventManager.clickOnProfileIconHomePage()
    }

    fun sendClickOnNoUpdateDialog() {
        eventManager.clickOnNoUpdateDialog()
    }

    fun sendClickOnYesUpdateDialog() {
        eventManager.clickOnYesUpdateDialog()
    }

    fun clickOnChallengeIconHomePage() {
        eventManager.clickOnChallengeTabEvent()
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

    private fun isUserLoggedIn(): Boolean {
        return profileRepositoryUseCase.isLoggedIn()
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
     * zypod collaboration
     */

    private fun checkAndActiveZypodCollaborationSubscription() {
        viewModelScope.launch {
            when (val result =
                subscriptionRepositoryUseCase.checkAndActiveZypodCollaborationSubscription()) {
                is Result.Success -> {
                    zypodCollaborationSubscriptionActivated.value = result.data
                }

                else -> {
                    zypodCollaborationSubscriptionActivated.value = false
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
}
