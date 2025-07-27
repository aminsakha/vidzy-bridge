package ir.vidzy.app.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toDomain
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.ActivityInfoModel
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.downloader.DownloadForegroundService
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    private var lastRegisterJob: Job? = null

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()


    val needTryAgainToWatch: MutableLiveData<Boolean> = MutableLiveData()
    val needPremiumSubscriptionToWatch: MutableLiveData<Boolean> = MutableLiveData()

    // MediatorLiveData to combine A and B
    val userCanWatch = MediatorLiveData<Pair<Boolean?, Boolean?>>().apply {
        addSource(needTryAgainToWatch) { value = Pair(it, needPremiumSubscriptionToWatch.value) }
        addSource(needPremiumSubscriptionToWatch) { value = Pair(needTryAgainToWatch.value, it) }
    }


    val needDownloadPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true

    val activityInfoModel: MutableLiveData<ActivityInfoModel> = MutableLiveData()
    val isActivityInfoIsLoading: MutableLiveData<Boolean> = MutableLiveData()


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()


    val isVideoExitInDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val isDownloadedVideo: MutableLiveData<Boolean> = MutableLiveData()


    var isPermitToDownload: MutableLiveData<Boolean> = MutableLiveData()


    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()


    init {
        videoIsDownloading.value = false
    }

    fun isVideoModelInitialized() = ::videoModel.isInitialized

    fun getVideoEntityId(): Long = videoModel.entityId

    fun getVideoPostId(): Long = videoModel.postId

    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isMovie(): Boolean = videoModel.isFilm()

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved


    fun isLoggedIn() = profileRepositoryUseCase.isLoggedIn()

    fun isUserActivityDataLoaded() = this.activityInfoModel.value != null

    /**
     * Video Detail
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


        checkWatchingAndGetRelativeVideos()
        enterSinglePage(videoModel.title)
    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needPremiumSubscriptionToWatch.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }


    fun pauseVideo() {
        lastRegisterJob?.cancel()
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()
        val needSubscribe = needPremiumSubscriptionToWatch.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                userCanWatch(videoModel.entityId)
            }
        }

    }


    /**
     * Relative videos
     */

    fun checkWatchingAndGetRelativeVideos() {
        viewModelScope.launch {
            userCanWatch(videoModel.entityId)
            getRelativeVideos()
            getActivityInfo()
        }
    }


    private suspend fun getRelativeVideos() {
        relativeVideosPageNumber = 1

        if (!hasMoreRelatedVideo)
            return


        relativeVideosLoading.value?.let {
            if (it)
                return
        }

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
                relativeVideos.value = arrayListOf()
            }
        }
    }

    fun userCanWatch(entityId: Long) {


        if (!isLoggedIn()) {
            needTryAgainToWatch.value = false
            needPremiumSubscriptionToWatch.value = false
            return
        }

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
                    needPremiumSubscriptionToWatch.postValue(false)
                    needTryAgainToWatch.postValue(false)
                }

                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            needTryAgainToWatch.value = true
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                            needPremiumSubscriptionToWatch.value = true
                        }

                        else -> {
                            eventManager.videoErrorEvent()
                            needTryAgainToWatch.value = true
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
                    withContext(Dispatchers.IO) {
                        favouriteRepositoryUseCase.insertFav(videoModel.postId)
                    }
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
        viewModelScope.launch(Dispatchers.IO) {
            when (favouriteRepositoryUseCase.isFav(videoModel.postId)) {
                true -> {
                    withContext(Dispatchers.Main) {
                        favedStateSwitched.value = true
                        videoModel.isFaved = true
                    }
                }

                false -> {
                    withContext(Dispatchers.Main) {
                        favedStateSwitched.value = false
                        videoModel.isFaved = false
                    }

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
                    withContext(Dispatchers.IO) {
                        favouriteRepositoryUseCase.deleteFav(videoModel.postId)
                    }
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
     * activity info
     */

    fun getActivityInfo() {
        isActivityInfoIsLoading.value = true
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getUserActivityInfo(videoModel.entityId)) {
                is Result.Success -> {
                    activityInfoModel.value = result.data.toPresentation()
                    isActivityInfoIsLoading.value = false
                }

                else -> {
                    isActivityInfoIsLoading.value = false
                }
            }
        }
    }


    fun likeOrRemoveProduct() {
        if (isLoggedIn()) {
            activityInfoModel.value?.let { activityInfoModel ->
                viewModelScope.launch {
                    when (val result =
                        if (activityInfoModel.liked) videoRepositoryUseCase.removeLikeProduct(
                            activityInfoModel.postId
                        ) else videoRepositoryUseCase.likeProduct(
                            activityInfoModel.postId
                        ).also { isActivityInfoIsLoading.value = false }) {
                        is Result.Success -> {
                            if (activityInfoModel.liked)
                                activityInfoModel.removeLike()
                            else
                                activityInfoModel.like()

                            this@SingleVideoViewModel.activityInfoModel.value = activityInfoModel
                        }

                        is Result.Error -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        } else {
            errorEvent.value = ErrorEvent(textRes = R.string.serial_must_login)
        }
    }


    fun dislikeOrRemoveProduct() {
        if (isLoggedIn()) {
            activityInfoModel.value?.let { activityInfoModel ->
                viewModelScope.launch {
                    when (val result =
                        if (activityInfoModel.disliked) videoRepositoryUseCase.removeDislikeProduct(
                            activityInfoModel.postId
                        ) else videoRepositoryUseCase.dislikeProduct(
                            activityInfoModel.postId
                        )
                            .also { isActivityInfoIsLoading.value = false }) {
                        is Result.Success -> {
                            if (activityInfoModel.disliked)
                                activityInfoModel.removeDisLike()
                            else
                                activityInfoModel.disLike()

                            this@SingleVideoViewModel.activityInfoModel.value = activityInfoModel
                        }

                        is Result.Error -> {
                            errorEvent.value = result.error.toEvent()
                        }
                    }
                }
            }
        } else {
            errorEvent.value = ErrorEvent(textRes = R.string.serial_must_login)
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

    fun sendOpenSubscriptionFromSinglePage() {
        eventManager.openSubscriptionFromSinglePage()
    }

    private fun sendClickOnFave(title: String) {
        eventManager.clickOnFave(title)
    }

    fun sendClickOnShare() {
        eventManager.clickOnShare(getVideoTitle())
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

    fun enterSinglePage(name: String?) {
        eventManager.enterSinglePage(name)
    }

    fun clickOnTeaserSinglePage(name: String) {
        eventManager.clickOnTeaserSinglePage(name)
    }


    fun getDownloadDetail() {
        viewModelScope.launch(Dispatchers.IO) {

            when (val result =
                videoRepositoryUseCase.downloadRequest(videoModel.entityId, BuildConfig.FLAVOR)) {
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
                if (download.extras.getString(
                        DownloadForegroundService.VIDEO_HASH,
                        ""
                    ) == videoHash
                ) {
                    isDownloaded = true
                }
            }
            isDownloadedVideo.postValue(isDownloaded)
        }
    }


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