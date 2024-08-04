package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.exoplayer2.ExoPlayer
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import com.tonyodev.fetch2.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toDomain
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
    val tokenRefresher: TokenRefresher
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()


    val needWatchingPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needRegisterVideoPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needDownloadPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()


    val isVideoExitInDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val isNotCompletedVideo: MutableLiveData<Boolean> = MutableLiveData()
    val isDownloadedVideo: MutableLiveData<Boolean> = MutableLiveData()
    val downloadIsLoading: MutableLiveData<Boolean> = MutableLiveData()


    var isPermitToDownload: MutableLiveData<Boolean> = MutableLiveData()
    var downloadVideoSize: Long = 0


    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    val isMyketType = BuildConfig.FLAVOR == "myket"


    init {
        videoIsDownloading.value = false
        isNotCompletedVideo.value = false
    }


    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved


    fun isLoggedIn() = profileRepositoryUseCase.isLoggedIn()

    /**
     * Video player
     */
    fun setVideo(videoModel: VideoModel) {
        lastRegisterJob?.cancel()
        stopLoading()


        this.videoModel = videoModel

        videoTitleChanged.value = videoModel.title
        getFavFromDb()

        // reload related videos
        relativeVideosPageNumber = 1
        hasMoreRelatedVideo = true
        relativeVideos.value?.clear()


        registerAndGetRelativeVideos()

    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needRegisterVideoPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }


    private fun refreshTokenAndSetMediaSource() {
        val token = videoRepositoryUseCase.getToken()
        refreshTokenJob = viewModelScope.launch {
            when (val result =
                videoRepositoryUseCase.refreshToken()) {
                is Result.Success -> {
                    if (result.data != token) {
//                        podStreamer?.setToken(result.data)
                    }
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun refreshTokenChecking() {
        if (::refreshTokenJob.isInitialized) {
            if (!refreshTokenJob.isActive) {
                refreshTokenAndSetMediaSource()
            }
        } else {
            refreshTokenAndSetMediaSource()
        }
    }


    fun pauseVideo() {
        lastRegisterJob?.cancel()
        videoIsPlaying.postValue(false)
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()
        val needSubscribe = needRegisterVideoPremiumService.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoModel.entityId)
            }
        }

    }


    /**
     * Relative videos
     */
    fun isRelatedVideosLoading(): Boolean = relativeVideosLoading.value == true
    fun isRelatedFirstPage(): Boolean = relativeVideosPageNumber == 1

    private fun registerAndGetRelativeVideos() {
        // Its important to run getRelativeVideos firstly and then  registerVideo
        viewModelScope.launch {
            registerVideo(videoModel.entityId)
            getRelativeVideos()
        }
    }

    fun updateRelatedVideos() {
        viewModelScope.launch { getRelativeVideos() }
    }

    private suspend fun getRelativeVideos() {
        relativeVideosPageNumber = 1

        if (!hasMoreRelatedVideo)
            return


        relativeVideosLoading.value?.let {
            if (it)
                return
        }

        relativeEmptyState.postValue(EmptyStateCause.None)
        relativeVideosLoading.value = true

        when (val result = videoRepositoryUseCase.getRelatedVideos(
            videoModel.entityId,
            relativeVideosPageNumber
        ).also {
            relativeVideosLoading.value = false
        }) {
            is Result.Success ->
                if (result.data.isNotEmpty()) {
                    relativeVideos.value =
                        result.data.map { it.toPresentation() }.toMutableList()
                    relativeVideosPageNumber++
                } else {
//                    handleNoRelatedVideo()
                }

            is Result.Error -> {
                handleNoRelatedVideo(result.error)
            }
        }
    }

    private fun handleNoRelatedVideo(error: Error? = null) {
        if (relativeVideosPageNumber == 1) {
            relativeEmptyState.postValue(
                when (error) {
                    is Error.Internet -> EmptyStateCause.Internet
                    else -> EmptyStateCause.Server
                }
            )
        } else {
            error?.let { handleError(it) }
            hasMoreRelatedVideo = false
        }
    }

    fun registerVideo(entityId: Long) {

        if (!isLoggedIn()) {
            stopLoading()
            return
        }

        startLoading()
        lastRegisterJob = viewModelScope.launch {
            when (val result = videoRepositoryUseCase.registerVideoForStream(
                entityId,
                BuildConfig.FLAVOR
            ).also { stopLoading() }) {
                is Result.Success -> {
                    needRegisterVideoPremiumService.postValue(false)
                }

                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                            pauseVideo()
                            val needDialog: Boolean =
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                            needRegisterVideoPremiumService.value = true

                        }

                        else -> {
                            eventManager.videoErrorEvent()
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
                        }
                    }
                }
            }
        }
    }

    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        Logger.d("paymentUri is :  ${paymentUri.toString()} ")
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        val entityId: String? = paymentUri?.getQueryParameter("entityId")
        if ((!paid.isNullOrEmpty() && paid == "True") || isFree.toBoolean() || paidByWallet.toBoolean()) {
            secondsLeft?.let {
                subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
            }
            sendIsBoughtSubscription()
            if (::videoModel.isInitialized) {
                setVideo(videoModel)
                setVideo(videoModel)
            } else {
                entityId?.let {
                    getVideoData(entityId.toLong())
                }
            }

            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else {
            sendPaymentIsNotSuccessful()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
        }

    }

    /**
     * Fav & unFav
     */

    fun switchFavStatus() {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.please_wait)
            return
        }

        if (::videoModel.isInitialized) {
            if (isVideoFaved())
                removeFromFavourites()
            else
                addToFavourites()
        }
    }

    private fun addToFavourites() {
        viewModelScope.launch {
            startLoading()
            when (val result =
                favouriteRepositoryUseCase.addToFavourites(
                    videoModel.entityId,
                    videoModel.postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.insertFav(videoModel.postId)
                    sendClickOnFave(title = getVideoTitle())
                    messageEvent.value =
                        MessageEvent(textRes = R.string.video_added_to_favourite)
                    videoModel.isFaved = true
                    favedStateSwitched.value = true
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    private fun getFavFromDb() {
        viewModelScope.launch {
            when (favouriteRepositoryUseCase.isFav(videoModel.postId)) {
                true -> {
                    videoModel.isFaved = true
                    favedStateSwitched.value = true
                }

                false -> {
                    videoModel.isFaved = false
                    favedStateSwitched.value = false

                }
            }
        }
    }

    private fun removeFromFavourites() {
        viewModelScope.launch {
            startLoading()
            when (val result =
                favouriteRepositoryUseCase.removeFromFavourites(
                    videoModel.entityId,
                    videoModel.postId
                )
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.deleteFav(videoModel.postId)
                    messageEvent.value =
                        MessageEvent(textRes = R.string.video_remove_from_favourite)
                    videoModel.isFaved = false
                    favedStateSwitched.value = false
                }

                is Result.Error -> handleError(result.error)
            }
        }
    }

    /**
     * send events
     */

    fun sendStartDownloadVideo() {
        if (::videoModel.isInitialized) {
            eventManager.sendDownloadStart(videoModel.title)
        }
    }

    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)
        viewModelScope.launch {
            videoRepositoryUseCase.createPlayEvent(videoModel.entityId, videoModel.postId)
        }
    }


    /**
     * events
     */

    fun sendOpenSubscriptionFromSinglePage() {
        eventManager.openSubscriptionFromSinglePage()

    }

    private fun sendClickOnFave(title: String) {
        eventManager.clickOnFave(title)
    }

    fun sendEndVideoEvent() {
        eventManager.videoEndEvent()
    }

    fun sendEndAdsEvent(videoHash: String) {
        eventManager.endAdsSinglePage(videoHash)
    }

    fun sendClickOnShare() {
        eventManager.clickOnShare(getVideoTitle())
    }

    fun sendClickOnVideo(title: String, type: ProductType) {
        eventManager.clickOnVideo(title, type)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }

    fun sendClickOnDownloadIcon(name: String) {
        eventManager.clickOnDownloadIconSinglePage(name)
    }

    fun sendClickOnInternalDownloadIcon(name: String) {
        eventManager.clickOnInternalDownloadIconSinglePage(name)
    }

    fun sendClickOnSkippIcon(videoHash: String) {
        eventManager.clickOnSkippAdsSinglePage(videoHash)
    }

    fun sendClickOnAdsLink(link: String) {
        eventManager.clickOnAdsLinkSinglePage(link)
    }

    fun sendClickOnYesPremiumTimeDialog() {
        eventManager.clickOnYesPremiumTimeDialog()
    }

    fun sendClickOnNoPremiumTimeDialog() {
        eventManager.clickOnNoPremiumTimeDialog()
    }

    fun sendClickOnYesPremiumDownloadDialog() {
        eventManager.clickOnYesPremiumDownloadDialog()
    }

    fun sendClickOnNoPremiumDownloadDialog() {
        eventManager.clickOnNoPremiumDownloadDialog()
    }

    fun sendClickOnRelatedVideo() {
        eventManager.clickOnRelatedVideo()
    }

    fun sendClickOnPlayButtonEvent() {
        eventManager.clickOnPlayButtonEvent(videoModel.title)
    }


    fun getDownloadDetail() {
        viewModelScope.launch(Dispatchers.IO) {

            downloadIsLoading.postValue(true)
            when (val result =
                videoRepositoryUseCase.downloadRequest(videoModel.entityId, BuildConfig.FLAVOR)
                    .also {
                        downloadIsLoading.postValue(false)
                    }) {
                is Result.Success -> {
                    result.data.let {
                        isPermitToDownload.postValue(it)
                    }
                }

                is Result.Error -> {
                    Log.d("DownloadHelper", "getDownloadDetail  : msg ${result.error}")
                    isPermitToDownload.postValue(false)
                    when (result.error) {
                        Error.AccessDenied -> {
                            needDownloadPremiumService.postValue(true)
                        }

                        else -> {
                            errorEvent.postValue(result.error.toEvent())
                        }
                    }

                }
            }
        }
    }


    fun isDownloaded(videoHash: String, fetch: Fetch?) {
        var isDownloaded = false
        fetch?.getDownloadsWithStatus(Status.COMPLETED) { downloads ->
            for (download in downloads) {
                if (download.extras.getString("videoHash", "") == videoHash) {
                    isDownloaded = true
                }
            }
            isDownloadedVideo.postValue(isDownloaded)
        }
    }

    fun getSavedMobileNumber() = profileRepositoryUseCase.getSavedMobileNumber()

    /**
     * update subscription status each time main opens
     */

    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.updateSubscriptionStatus()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data > 0
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
    }

}