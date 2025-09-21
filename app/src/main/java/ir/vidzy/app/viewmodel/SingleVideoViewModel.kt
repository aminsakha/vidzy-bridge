package ir.vidzy.app.viewmodel

import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2.Status
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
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
import ir.vidzy.domain.usecase.DownloadVideoRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val downloadVideoRepositoryUseCase: DownloadVideoRepositoryUseCase,
    private val fetch: Fetch,
    private val eventManager: EventManager
) : BaseViewModel(), FetchListener {

    private var registerVideoJob: Job? = null

    private var videoModel: VideoModel? = null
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

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()


    val dpadIsSelected: MutableLiveData<Boolean> = MutableLiveData()

    private val _playMode = MutableLiveData<PlayMode<VideoModel>>()
    val playMode: LiveData<PlayMode<VideoModel>> = _playMode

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

        fun isDownloaded(): Boolean =
            this is Completed

        fun isExistInPausedDownloadList(): Boolean = this is Paused

        fun isExistInDownloadingList(): Boolean = this is IsDownloading
    }


    init {
        videoIsDownloading.value = false
        fetch.addListener(this)
    }

    fun getVideoModel() = this.videoModel

    fun getVideoTitle(): String? = videoModel?.title

    fun getVideoImage(): String? = videoModel?.image

    fun getVideoHash() = videoModel?.videoHash

    fun isVideoFaved(): Boolean = videoModel?.isFaved ?: false


    fun isNotUserLoggedIn(): Boolean {
        notLoggedIn.value = !profileRepositoryUseCase.isLoggedIn()
        return notLoggedIn.value ?: true
    }

    fun isUserActivityDataLoaded() = this.activityInfoModel.value != null

    /**
     * Video Detail
     */
    fun setVideo(videoModel: VideoModel) {
        registerVideoJob?.cancel()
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
        registerVideoJob?.cancel()
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()

        val userNeedsSubscribe = needPremiumSubscriptionToWatch.value ?: false
        val job = registerVideoJob
        val videoIsMissing = videoModel == null
        val jobIsInvalid = job == null || job.isCancelled

        if (videoIsMissing || jobIsInvalid || userNeedsSubscribe) {
            return
        }

        userCanWatch()

    }


    /**
     * Relative videos
     */

    fun checkWatchingAndGetRelativeVideos() {
        viewModelScope.launch {
            userCanWatch()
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

        videoModel?.let {
            relativeVideosLoading.value = true

            when (val result = videoRepositoryUseCase.getRelatedVideos(
                it.entityId,
                relativeVideosPageNumber
            ).also {
                relativeVideosLoading.value = false
            }) {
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

    /**
     * play
     */
    fun userCanWatch() {

        startLoading()
        videoModel?.let { videoModel ->
            registerVideoJob = viewModelScope.launch {
                when (val result = videoRepositoryUseCase.registerVideoForStream(
                    videoModel.entityId,
                    BuildConfig.FLAVOR
                ).also { stopLoading() }) {
                    is Result.Success -> {
                        needPremiumSubscriptionToWatch.postValue(false)
                        needTryAgainToWatch.postValue(false)
                    }

                    is Result.Error -> {
                        when (result.error) {
                            Error.NotLoggedIn -> {
                                needTryAgainToWatch.value = false
                                needPremiumSubscriptionToWatch.value = false
                                stopLoading()
                            }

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
    }

    fun handleNextStepAfterClickingOnPlayButton() {
        if (isNotUserLoggedIn()) return

        val shouldRetry = needTryAgainToWatch.value == true
        if (shouldRetry) {
            checkWatchingAndGetRelativeVideos()
            return
        }

        sendClickOnPlayButtonEvent()

        val video = videoModel ?: return

        _playMode.value = if (isDownloadedVideo()) {
            PlayMode.PlayOffline(video)
        } else {
            PlayMode.PlayOnline(video)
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
            videoModel?.let {
                setVideo(it)
            } ?: run {
                entityId?.let { entityId ->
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
     * download
     */


    private fun isDownloadedVideo() = videoDownloadState.value?.isDownloaded() ?: false

    private fun isExistInPausedDownloadList() =
        videoDownloadState.value?.isExistInPausedDownloadList() ?: false

    private fun isExistInDownloadingList() =
        videoDownloadState.value?.isExistInDownloadingList() ?: false

    fun getDownloadDetail() {
        downloadRequestLoading.value = true
        viewModelScope.launch {
            videoModel?.let { videoModel ->
                when (val result =
                    downloadVideoRepositoryUseCase.downloadRequest(
                        videoModel.entityId,
                        BuildConfig.FLAVOR
                    ).also { downloadRequestLoading.value = false }) {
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

                            else -> {
                                errorEvent.postValue(result.error.toEvent())
                            }
                        }

                    }
                }

            }
        }
    }

    fun checkVideoModelDownloadState() {
        fetch.getDownloads { downloads ->
            val currentVideoHash = videoModel?.videoHash ?: return@getDownloads

            downloads.forEach { download ->
                val downloadHash = download.extras.getString(
                    DownloadForegroundService.VIDEO_HASH, ""
                )

                if (downloadHash == currentVideoHash) {
                    videoDownloadState.value = when (download.status) {
                        Status.COMPLETED -> VideoDownloadState.Completed
                        Status.DOWNLOADING -> VideoDownloadState.IsDownloading
                        else -> VideoDownloadState.Paused
                    }
                    return@forEach
                }
            }
        }
    }

    fun handleClickOnDownloadButton() {
        if (isNotUserLoggedIn()) {
            return
        }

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


    /**
     * Fav & unFav
     */

    fun switchFavStatus() {

        if (isNotUserLoggedIn())
            return

        if (isLoading()) {
            messageEvent.value = MessageEvent(textRes = R.string.please_wait)
            return
        }

        if (isVideoFaved())
            removeFromFavourites()
        else
            addToFavourites()

    }

    private fun addToFavourites() {
        viewModelScope.launch {
            videoModel?.let { videoModel ->
                startLoading()
                when (val result =
                    favouriteRepositoryUseCase.addToFavourites(
                        videoModel.entityId,
                        videoModel.postId
                    )
                        .also { stopLoading() }) {
                    is Result.Success -> {
                        sendClickOnFave(title = getVideoTitle() ?: "")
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
            videoModel?.let { videoModel ->
                when (favouriteRepositoryUseCase.isFav(videoModel.postId)) {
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
        videoModel?.let { videoModel ->
            viewModelScope.launch {
                startLoading()
                when (val result =
                    favouriteRepositoryUseCase.removeFromFavourites(
                        videoModel.entityId,
                        videoModel.postId
                    )
                        .also { stopLoading() }) {
                    is Result.Success -> {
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

    /**
     * activity info
     */
    fun getActivityInfo() {
        videoModel?.let { videoModel ->
            isActivityInfoIsLoading.value = true
            viewModelScope.launch {
                when (val result =
                    videoRepositoryUseCase.getUserActivityInfo(videoModel.entityId)) {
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
    }

    fun likeOrRemoveProduct() {

        if (isNotUserLoggedIn())
            return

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
    }

    fun dislikeOrRemoveProduct() {

        if (isNotUserLoggedIn())
            return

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
    }

    /**
     * send events
     */
    fun sendStartDownloadVideo() {
        eventManager.sendDownloadStart(videoModel?.title ?: "")
    }

    fun sendOpenSubscriptionFromSinglePage() {
        eventManager.openSubscriptionFromSinglePage()
    }

    private fun sendClickOnFave(title: String) {
        eventManager.clickOnFave(title)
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
        eventManager.clickOnDownloadIconSinglePage(videoModel?.title ?: "")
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
        eventManager.clickOnPlayButtonEvent(videoModel?.title ?: "")
    }

    fun enterSinglePage(name: String?) {
        eventManager.enterSinglePage(name)
    }

    fun clickOnTeaserSinglePage(name: String) {
        eventManager.clickOnTeaserSinglePage(name)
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

    /**
     * download listeners
     */
    override fun onAdded(download: Download) {
        Logger.d("single_download", "onAdded")
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        Logger.d("single_download", "onQueued")
    }

    override fun onWaitingNetwork(download: Download) {
        Logger.d("single_download", "onWaitingNetwork")
    }

    override fun onCompleted(download: Download) {
        Logger.d("single_download", "onCompleted")
        if (isTheSame(getVideoModel(), download))
            videoDownloadState.value = VideoDownloadState.Completed
    }

    override fun onError(
        download: Download,
        error: com.tonyodev.fetch2.Error,
        throwable: Throwable?
    ) {
        Logger.d("single_download", "onError")
        if (isTheSame(getVideoModel(), download))
            videoDownloadState.value = VideoDownloadState.Paused
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        Logger.d("single_download", "onDownloadBlockUpdated")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        Logger.d("single_download", "onStarted")
        if (isTheSame(getVideoModel(), download)) {
            videoDownloadState.value = VideoDownloadState.IsDownloading
            videoModel?.downloadId = download.id
        }
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {
        Logger.d("single_download", "onProgress")
        if (isTheSame(getVideoModel(), download)) {
            videoDownloadState.value = VideoDownloadState.IsDownloading
            videoModel?.downloadId = download.id
        }
    }

    override fun onPaused(download: Download) {
        Logger.d("single_download", "onPaused")
        if (isTheSame(getVideoModel(), download))
            videoDownloadState.value = VideoDownloadState.Paused
    }

    override fun onResumed(download: Download) {
        Logger.d("single_download", "onResumed")
    }

    override fun onCancelled(download: Download) {
        Logger.d("single_download", "onCancelled")
    }

    override fun onRemoved(download: Download) {
        Logger.d("single_download", "onRemoved")
    }

    override fun onDeleted(download: Download) {
        Logger.d("single_download", "onDeleted")
    }

    private fun isTheSame(videoModel: VideoModel?, download: Download): Boolean {
        if (videoModel == null) return false
        val entityId = download.extras.getString(DownloadForegroundService.ENTITY_ID, "").toLong()
        return videoModel.entityId == entityId
    }

}