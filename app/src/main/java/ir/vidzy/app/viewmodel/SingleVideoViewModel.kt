package ir.vidzy.app.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.ActivityInfoUiModel
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.model.toPresentation
import ir.vidzy.app.util.downloader.DownloadController
import ir.vidzy.app.util.downloader.getEntityId
import ir.vidzy.app.util.extension.toEvent
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.favorite.AddToFavoritesUseCase
import ir.vidzy.domain.usecase.favorite.IsFavUseCase
import ir.vidzy.domain.usecase.favorite.RemoveFromFavoritesUseCase
import ir.vidzy.domain.usecase.subscription.SaveSubscriptionTimeEndsUseCase
import ir.vidzy.domain.usecase.subscription.UpdateSubscriptionStatusUseCase
import ir.vidzy.domain.usecase.video.DislikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.GetRelatedVideosUseCase
import ir.vidzy.domain.usecase.video.GetUserProductInfoUseCase
import ir.vidzy.domain.usecase.video.GetVideoUseCase
import ir.vidzy.domain.usecase.video.LikeProductToggleActionUseCase
import ir.vidzy.domain.usecase.video.UserCanWatchUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SingleVideoViewModel
@Inject
constructor(
    private val dislikeProductToggleActionUseCase: DislikeProductToggleActionUseCase,
    private val getVideoUseCase: GetVideoUseCase,
    private val getRelatedVideosUseCase: GetRelatedVideosUseCase,
    private val userCanWatchUseCase: UserCanWatchUseCase,
    private val getUserProductInfoUseCase: GetUserProductInfoUseCase,
    private val likeProductToggleActionUseCase: LikeProductToggleActionUseCase,
    private val isFavUseCase: IsFavUseCase,
    private val addToFavoritesUseCase: AddToFavoritesUseCase,
    private val removeFromFavoritesUseCase: RemoveFromFavoritesUseCase,
    private val updateSubscriptionStatusUseCase: UpdateSubscriptionStatusUseCase,
    private val saveSubscriptionTimeEndsUseCase: SaveSubscriptionTimeEndsUseCase,
    private val downloadRequestUseCase: DownloadRequestUseCase,
    private val downloadController: DownloadController,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    private var registerVideoJob: Job? = null

    private var videoUiModel: VideoUiModel? = null
    val video: MutableLiveData<VideoUiModel> = MutableLiveData()

    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()

    private val needTryAgainToWatch: MutableLiveData<Boolean> = MutableLiveData()
    private val needPremiumSubscriptionToWatch: MutableLiveData<Boolean> = MutableLiveData()

    // MediatorLiveData to combine A and B
    val userCanWatch =
        MediatorLiveData<Pair<Boolean?, Boolean?>>().apply {
            addSource(needTryAgainToWatch) {
                value = Pair(it, needPremiumSubscriptionToWatch.value)
            }
            addSource(needPremiumSubscriptionToWatch) {
                value = Pair(needTryAgainToWatch.value, it)
            }
        }

    val needDownloadPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()
    val navigateToDownload = MutableLiveData<Boolean>()
    private var isDownloadStarting = false

    val relativeVideos: MutableLiveData<MutableList<VideoUiModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true

    val activityInfoUiModel: MutableLiveData<ActivityInfoUiModel> = MutableLiveData()
    val isActivityInfoIsLoading: MutableLiveData<Boolean> = MutableLiveData()

    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    private val _playMode = MutableLiveData<PlayMode<VideoUiModel>>()
    val playMode: LiveData<PlayMode<VideoUiModel>> = _playMode

    sealed class PlayMode<out T> {
        data class PlayOffline<out T>(val data: T) : PlayMode<T>()

        data class PlayOnline<out T>(val data: T) : PlayMode<T>()
    }

    var isPermitToDownload: MutableLiveData<Boolean> = MutableLiveData()
    var downloadRequestLoading: MutableLiveData<Boolean> = MutableLiveData()
    val isExistInPausedDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val isExistInDownloadingDownloadList: MutableLiveData<Boolean> = MutableLiveData()
    val needDownloadConformation: MutableLiveData<Boolean> = MutableLiveData()
    val videoDownloadState: MutableLiveData<VideoDownloadState> =
        MutableLiveData(VideoDownloadState.NotExist)

    sealed class VideoDownloadState {
        object Completed : VideoDownloadState()

        object Paused : VideoDownloadState()

        object IsDownloading : VideoDownloadState()

        object NotExist : VideoDownloadState()

        fun isDownloaded(): Boolean = this is Completed

        fun isExistInPausedDownloadList(): Boolean = this is Paused

        fun isExistInDownloadingList(): Boolean = this is IsDownloading
    }

    init {
        videoIsDownloading.value = false
        observeDownloads()
    }

    fun getVideoModel() = this.videoUiModel

    fun getVideoTitle(): String? = videoUiModel?.title

    fun getVideoImage(): String? = videoUiModel?.image

    fun getVideoHash() = videoUiModel?.videoHash

    fun isVideoFaved(): Boolean = videoUiModel?.isFaved ?: false

    fun isUserActivityDataLoaded() = this.activityInfoUiModel.value != null

    /** Video Detail */
    fun setVideo(videoUiModel: VideoUiModel) {
        registerVideoJob?.cancel()
        stopLoading()

        this.videoUiModel = videoUiModel

        videoTitleChanged.value = videoUiModel.title
        getFavFromDb()

        // reload related videos
        relativeVideosPageNumber = 1
        hasMoreRelatedVideo = true
        relativeVideos.value?.clear()

        getRelativeVideosAndUserActivity()
        enterSinglePage(videoUiModel.title)
    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = getVideoUseCase(videoId)) {
                is Result.Success -> {
                    val data = result.data.toPresentation()
                    needPremiumSubscriptionToWatch.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = data

                    sendVideoDetailViewEvent(data.title, data.type.name.lowercase())
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun pauseVideo() {
        registerVideoJob?.cancel()
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()

        val userNeedsSubscribe = needPremiumSubscriptionToWatch.value ?: false
        val job = registerVideoJob
        val videoIsMissing = videoUiModel == null
        val jobIsInvalid = job == null || job.isCancelled

        if (videoIsMissing || jobIsInvalid || userNeedsSubscribe) {
            return
        }

        userCanWatch()
    }

    /** Relative videos */
    private fun getRelativeVideosAndUserActivity() {
        viewModelScope.launch {
            getRelativeVideos()
            getActivityInfo()
        }
    }

    private suspend fun getRelativeVideos() {
        relativeVideosPageNumber = 1

        if (!hasMoreRelatedVideo) return

        relativeVideosLoading.value?.let { if (it) return }

        videoUiModel?.let {
            relativeVideosLoading.value = true

            when (
                val result =
                    getRelatedVideosUseCase(it.entityId, relativeVideosPageNumber).also {
                        relativeVideosLoading.value = false
                    }
            ) {
                is Result.Success ->
                    if (result.data.isNotEmpty()) {
                        relativeVideos.value =
                            result.data.map { it.toPresentation() }.toMutableList()
                        relativeVideosPageNumber++
                    }

                is Result.Error -> {
                    relativeVideos.value = arrayListOf()
                }
            }
        }
    }

    /** play */
    private fun userCanWatch() {
        startLoading()
        videoUiModel?.let { videoModel ->
            registerVideoJob =
                viewModelScope.launch {
                    when (
                        val result =
                            userCanWatchUseCase(videoModel.entityId, BuildConfig.FLAVOR).also {
                                stopLoading()
                            }
                    ) {
                        is Result.Success -> {
                            val userCanWatch = result.data
                            if (userCanWatch) _playMode.value = PlayMode.PlayOnline(videoModel)
                            else needPremiumSubscriptionToWatch.value = true
                        }

                        is Result.Error -> {
                            errorEvent.value = result.error.toEvent()
                            when (result.error) {
                                Error.AccessDenied -> {
                                    needPremiumSubscriptionToWatch.value = true
                                }

                                Error.NotLoggedIn -> notLoggedIn.value = true

                                else -> {
                                    eventManager.videoErrorEvent()
                                    needTryAgainToWatch.value = true
                                }
                            }
                        }
                    }
                }
        }
    }

    fun handleNextStepAfterClickingOnPlayButton() {
        val shouldRetry = needTryAgainToWatch.value == true
        if (shouldRetry) {
            userCanWatch()
            return
        }

        sendClickOnPlayButtonEvent()

        val video = videoUiModel ?: return

        if (isDownloadedVideo()) {
            _playMode.value = PlayMode.PlayOffline(video)
        } else {
            userCanWatch()
        }
    }

    /** handle payment */
    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
        Logger.d("paymentUri is :  ${paymentUri.toString()} ")
        val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
        val paid = paymentUri?.getQueryParameter("paid")
        val isFree = paymentUri?.getQueryParameter("isFree")
        val paidByWallet = paymentUri?.getQueryParameter("paidByWallet")
        val entityId: String? = paymentUri?.getQueryParameter("entityId")
        if (
            (!paid.isNullOrEmpty() && paid == "True") ||
                isFree.toBoolean() ||
                paidByWallet.toBoolean()
        ) {
            secondsLeft?.let { saveSubscriptionTimeEndsUseCase(it.toInt() * 1000L) }
            sendIsBoughtSubscription()
            videoUiModel?.let { setVideo(it) }
                ?: run { entityId?.let { entityId -> getVideoData(entityId.toLong()) } }

            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
        } else {
            sendPaymentIsNotSuccessful()
            messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)
        }
    }

    /** download */
    private fun isDownloadedVideo() = videoDownloadState.value?.isDownloaded() ?: false

    private fun isExistInPausedDownloadList() =
        videoDownloadState.value?.isExistInPausedDownloadList() ?: false

    private fun isExistInDownloadingList() =
        videoDownloadState.value?.isExistInDownloadingList() ?: false

    fun getDownloadDetail() {
        downloadRequestLoading.value = true
        viewModelScope.launch {
            videoUiModel?.let { videoModel ->
                when (
                    val result =
                        downloadRequestUseCase(videoModel.entityId, BuildConfig.FLAVOR).also {
                            downloadRequestLoading.value = false
                        }
                ) {
                    is Result.Success -> {
                        result.data.let {
                            isPermitToDownload.postValue(it)
                            videoDownloadState.value = VideoDownloadState.IsDownloading
                        }
                    }

                    is Result.Error -> {
                        Log.d("DownloadHelper", "getDownloadDetail  : msg ${result.error}")
                        isPermitToDownload.postValue(false)
                        when (result.error) {
                            Error.AccessDenied -> {
                                needDownloadPremiumService.postValue(true)
                            }

                            Error.NotLoggedIn -> notLoggedIn.value = true

                            else -> {
                                errorEvent.postValue(result.error.toEvent())
                            }
                        }
                    }
                }
            }
        }
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                val entityId = getVideoModel()?.entityId ?: return@collect
                val download = downloads.firstOrNull { it.getEntityId() == entityId }
                videoDownloadState.value =
                    download?.let { toVideoDownloadState(it) } ?: VideoDownloadState.NotExist
            }
        }
    }

    private fun toVideoDownloadState(download: Download): VideoDownloadState {
        return when (download.state) {
            Download.STATE_COMPLETED -> VideoDownloadState.Completed
            Download.STATE_DOWNLOADING,
            Download.STATE_QUEUED,
            Download.STATE_RESTARTING -> VideoDownloadState.IsDownloading
            Download.STATE_STOPPED -> VideoDownloadState.Paused
            Download.STATE_FAILED -> VideoDownloadState.Paused
            else -> VideoDownloadState.Paused
        }
    }

    fun startDownload() {
        val storyModel = getVideoModel() ?: return
        viewModelScope.launch {
            if (isDownloadStarting) return@launch
            isDownloadStarting = true
            loading.value = true
            try {
                val handshakeSuccess = downloadController.startDownload(storyModel)
                if (!handshakeSuccess) {
                    loading.value = false
                    return@launch
                }
                loading.value = false
                navigateToDownload.value = false
                navigateToDownload.value = true
            } catch (_: Exception) {
                loading.value = false
            } finally {
                isDownloadStarting = false
            }
        }
    }

    fun resumeDownload() {
        val storyModel = getVideoModel() ?: return
        downloadController.resumeDownload(storyModel.entityId)
    }

    fun pauseDownload() {
        val storyModel = getVideoModel() ?: return
        downloadController.pauseDownload(storyModel.entityId)
    }

    fun handleClickOnDownloadButton() {
        if (isDownloadedVideo()) {
            errorEvent.value = ErrorEvent(textRes = R.string.activity_single_already_download)
            return
        }

        if (isExistInPausedDownloadList()) {
            isExistInPausedDownloadList.value = true
            return
        }

        if (isExistInDownloadingList()) {
            isExistInDownloadingDownloadList.value = true
            return
        }

        needDownloadConformation.value = true
    }

    /** Fav & unFav */
    fun switchFavStatus() {
        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.please_wait)
            return
        }

        if (isVideoFaved()) removeFromFavourites() else addToFavourites()
    }

    private fun addToFavourites() {
        viewModelScope.launch {
            videoUiModel?.let { videoModel ->
                startLoading()
                when (
                    val result =
                        addToFavoritesUseCase(videoModel.entityId, videoModel.postId).also {
                            stopLoading()
                        }
                ) {
                    is Result.Success -> {
                        sendFavoriteAddedEvent(videoModel.title, videoModel.type.name.lowercase())
                        messageEvent.value =
                            MessageEvent(textRes = R.string.video_added_to_favourite)
                        videoModel.isFaved = true
                        favedStateSwitched.value = true
                    }

                    is Result.Error -> handleError(result.error)
                }
            }
        }
    }

    private fun getFavFromDb() {
        viewModelScope.launch {
            videoUiModel?.let { videoModel ->
                when (isFavUseCase(videoModel.postId)) {
                    true -> {
                        favedStateSwitched.value = true
                        videoModel.isFaved = true
                    }

                    false -> {
                        favedStateSwitched.value = false
                        videoModel.isFaved = false
                    }
                }
            }
        }
    }

    private fun removeFromFavourites() {
        videoUiModel?.let { videoModel ->
            viewModelScope.launch {
                startLoading()
                when (
                    val result =
                        removeFromFavoritesUseCase(videoModel.entityId, videoModel.postId).also {
                            stopLoading()
                        }
                ) {
                    is Result.Success -> {
                        sendRemoveFavoriteEvent(videoModel.title, videoModel.type.name.lowercase())
                        messageEvent.value =
                            MessageEvent(textRes = R.string.video_remove_from_favourite)
                        videoModel.isFaved = false
                        favedStateSwitched.value = false
                    }

                    is Result.Error -> handleError(result.error)
                }
            }
        }
    }

    /** activity info */
    fun getActivityInfo() {
        videoUiModel?.let { videoModel ->
            isActivityInfoIsLoading.value = true
            viewModelScope.launch {
                when (val result = getUserProductInfoUseCase(videoModel.entityId)) {
                    is Result.Success -> {
                        activityInfoUiModel.value = result.data.toPresentation()
                        isActivityInfoIsLoading.value = false
                    }

                    else -> {
                        isActivityInfoIsLoading.value = false
                    }
                }
            }
        }
    }

    fun likeOrRemoveProduct() {
        activityInfoUiModel.value?.let { activityInfoModel ->
            viewModelScope.launch {
                when (
                    val result =
                        likeProductToggleActionUseCase(
                                postId = activityInfoModel.postId,
                                isLiked = activityInfoModel.liked,
                            )
                            .also { isActivityInfoIsLoading.value = false }
                ) {
                    is Result.Success -> {
                        if (activityInfoModel.liked) activityInfoModel.removeLike()
                        else activityInfoModel.like()

                        this@SingleVideoViewModel.activityInfoUiModel.value = activityInfoModel
                    }

                    is Result.Error -> {
                        likeDislikeHandelError(result.error)
                    }
                }
            }
        }
    }

    fun dislikeOrRemoveProduct() {
        activityInfoUiModel.value?.let { activityInfoModel ->
            viewModelScope.launch {
                when (
                    val result =
                        dislikeProductToggleActionUseCase(
                                postId = activityInfoModel.postId,
                                isDisliked = activityInfoModel.disliked,
                            )
                            .also { isActivityInfoIsLoading.value = false }
                ) {
                    is Result.Success -> {
                        if (activityInfoModel.disliked) activityInfoModel.removeDisLike()
                        else activityInfoModel.disLike()

                        this@SingleVideoViewModel.activityInfoUiModel.value = activityInfoModel
                    }

                    is Result.Error -> {
                        likeDislikeHandelError(result.error)
                    }
                }
            }
        }
    }

    private fun likeDislikeHandelError(e: Error) {
        if (e == Error.NotLoggedIn)
            errorEvent.value = ErrorEvent(textRes = R.string.serial_must_login)
        else errorEvent.value = e.toEvent()
    }

    /** send events */
    fun sendSubscriptionViewEvent() {
        sendEventUseCase(AppAnalyticsEvents.SubscriptionView(SourceScreens.DETAIL))
    }

    private fun sendVideoDetailViewEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.VideoDetailView(
                contentTitle = contentTitle,
                contentType = contentType,
                sourceScreen = SourceScreens.DEEPLINK
            )
        )
    }

    private fun sendFavoriteAddedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(AppAnalyticsEvents.FavoriteAdd(contentTitle, contentType))
    }

    private fun sendRemoveFavoriteEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(
            AppAnalyticsEvents.FavoriteRemove(
                contentTitle = contentTitle,
                contentType = contentType
            )
        )
    }

    fun sendClickOnShare() {
        eventManager.clickOnShare(getVideoTitle() ?: "")
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }

    fun sendClickOnDownloadIcon() {
        eventManager.clickOnDownloadIconSinglePage(videoUiModel?.title ?: "")
    }

    fun sendClickOnNoPremiumDownloadDialog() {
        eventManager.clickOnNoPremiumDownloadDialog()
    }

    fun sendClickOnRelatedVideo() {
        eventManager.clickOnRelatedVideo()
    }

    fun sendClickOnPlayButtonEvent() {
        eventManager.clickOnPlayButtonEvent(videoUiModel?.title ?: "")
    }

    fun enterSinglePage(name: String?) {
        eventManager.enterSinglePage(name)
    }

    /** update subscription status each time main opens */
    private fun updateActiveSubscriptionStatus() {
        viewModelScope.launch {
            when (val result = updateSubscriptionStatusUseCase()) {
                is Result.Success -> {
                    hasPremiumService.value = result.data > 0
                }

                is Result.Error -> {
                    hasPremiumService.value = false
                }
            }
        }
    }
}
