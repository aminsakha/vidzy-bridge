package ir.vidzy.app.viewmodel

import android.net.Uri
import android.util.Log
import android.webkit.WebView
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fanap.podstream.listeners.EventListener
import com.fanap.podstream.streamer.PlayMediaRequest
import com.fanap.podstream.streamer.PodStreamer
import com.fanap.podstream.util.ServerType
import com.google.android.exoplayer2.SimpleExoPlayer
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.StreamType
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.coroutines.*
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel(), EventListener {

    private var streamIsReady: Boolean = false
    private var lastRegisterJob: Job? = null
    private lateinit var refreshTokenJob: Job

    lateinit var videoModel: VideoModel
    val video: MutableLiveData<VideoModel> = MutableLiveData()

    private var podStreamer: PodStreamer? = null
    val videoIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val videoTitleChanged: MutableLiveData<String> = MutableLiveData()
    var needRegisterAgain: MutableLiveData<Boolean> = MutableLiveData()


    val needPremiumService: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()


    val hlsControllerIsVisible: MutableLiveData<Boolean> = MutableLiveData()
    var hlsVideoPlayer: SimpleExoPlayer? = null


    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true

    private var resetStreamPlayer = false

    private var isAllowedRefreshToken = true

    val playerType: MutableLiveData<StreamType> = MutableLiveData()

    var hlsStream: MutableLiveData<Stream> = MutableLiveData()


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloaded: MutableLiveData<Boolean> = MutableLiveData()


    val isVideoExitInDB: MutableLiveData<Boolean> = MutableLiveData()
    val isNotCompletedVideo: MutableLiveData<Boolean> = MutableLiveData()

    var videoDownloadLink: MutableLiveData<String?> = MutableLiveData()
    var downloadVideoSize: Int = 0

    private enum class SingleActivityType { ONLINE, OFFLINE }

    private var activityType: SingleActivityType = SingleActivityType.ONLINE
    private var exoPlayer: SimpleExoPlayer? = null


    private var timerJob: Job? = null
    private var watchTime: Long = 0
    private var hlsWatchTime: Long = 0

    val hasPremiumService: MutableLiveData<Boolean> = MutableLiveData()

    var hasAdVideo: Boolean = false
    lateinit var videoStream: Stream
    val isVideoStreamInitialized get() = this::videoStream.isInitialized


    init {
        videoIsDownloading.value = false
        needRegisterAgain.value = false
        isNotCompletedVideo.value = false

    }

    fun setSingleActivityType(activityType: String) {
        when (activityType) {
            SingleVideoActivity.ONLINE_PLAYER_TYPE -> {
                this.activityType = SingleActivityType.ONLINE
            }
            SingleVideoActivity.OFFLINE_PLAYER_TYPE -> {
                this.activityType = SingleActivityType.OFFLINE
            }
        }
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
        podStreamer?.pause()

        hlsStream.value = null

        if (activityType == SingleActivityType.ONLINE) {
            this.videoModel = videoModel

/*            runBlocking {
                if (isVideoExist(videoModel.entityId).await()) {

                } else {
                    initialPlayer(videoWebView!!)
                }
            }*/

            videoTitleChanged.value = videoModel.title
            getFavFromDb()

            // reload related videos
            relativeVideosPageNumber = 1
            hasMoreRelatedVideo = true
            relativeVideos.value?.clear()

            videoIsLoading.value = true

            registerAndGetRelativeVideos()


        } else {

/*            this.videoModel = videoModel
            context?.let {

                val file = File(context.filesDir.path)

                val player: SimpleExoPlayer = SimpleExoPlayer.Builder(context).build()

                val mediaItem: MediaItem =
                    MediaItem.fromUri("${file.path}/${videoModel.videoHash}")
                player.setMediaItem(mediaItem)
                player.prepare()

                offlineVideoView!!.clipToOutline = true
                offlineVideoView.controllerAutoShow = true
                offlineVideoView.useController = true

                player.playWhenReady = true
                offlineVideoView.player = player

            }*/
        }
    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun getNextVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getNextVideo(videoId)) {
                is Result.Success -> {
                    needPremiumService.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    playRelativeVideo()
                }
            }
        }
    }

    private fun playRelativeVideo() {
        relativeVideos.value?.let { playList ->
            val currentlyPlayedVideo = findVideoHashInRelatedVideos(videoModel.videoHash!!)
            Logger.d("currently played video is $currentlyPlayedVideo and playlist last index is : ${playList.lastIndex}")
            val nextVideo = if (currentlyPlayedVideo >= 0) {
                if (currentlyPlayedVideo > playList.lastIndex)
                    null
                else
                    playList[currentlyPlayedVideo + 1]
            } else {
                // play first related video
                playList[0]
            }

            nextVideo?.let {
                playNextVideo(nextVideo)
            } ?: kotlin.run {
                // exit fullscreen and stop loading
                videoIsLoading.value = false
                videoIsPlaying.value = false
                pauseVideo()
                fullscreenStateChanged.postValue(false)

            }
        }
    }

    fun initialPlayer(videoWebView: WebView) {
        streamIsReady = false
        podStreamer = PodStreamer(videoWebView, this)
        val token = videoRepositoryUseCase.getToken()
        token?.let {
            podStreamer!!.setToken(it)
        }

    }

    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")
        this.videoModel = videoModel
        videoTitleChanged.postValue(videoModel.title)
        getFavFromDb()
        getPlayerType(videoModel.videoHash!!)
    }

    override fun onStartRegister(content: String) {
        Logger.d("Stream onStartRegister!")
    }

    override fun onStreamReady() {
        Logger.d("Stream Ready!")
        podStreamer?.setBaseUrl(if (BuildConfig.DEBUG) ServerType.SANDBOX else ServerType.MAIN)
        streamIsReady = true
    }

    override fun onStreamerExpired() {
        Logger.d("Stream Expired!")
    }

    override fun onTotalWatchTime(totalWatchTime: Long) {
        Logger.d("javad", "onTotalWatchTime : $totalWatchTime")
        Logger.d("javad", "sending parameter is  : $totalWatchTime")

        saveWatchTime(totalWatchTime - watchTime)
        watchTime = totalWatchTime
    }

    private fun saveWatchTime(desiredWatchTime: Long) {
        Logger.d("javad", "desiredWatchTime is $desiredWatchTime")
        viewModelScope.launch {
            when (val result = subscriptionRepositoryUseCase.saveWatchTime(
                videoModel.entityId,
                desiredWatchTime, BuildConfig.FLAVOR
            )
            ) {
                is Result.Success -> {
                    Logger.d("javad", "result.data is ${result.data}")
                    needPremiumService.value = !result.data
                    podStreamer?.pause()
                }
                is Result.Error -> {
                    Logger.d("javad", "error message is : ${result.error}")
                }
            }

        }

    }

    override fun onVideoPause() {
        Logger.d("video paused!")
    }

    override fun onRegister(content: String) {
        Logger.d("video onRegister!")
    }

    override fun onVideoPlaying() {
        Logger.d("on video playing")
        videoIsLoading.postValue(false)
        videoIsPlaying.postValue(true)
    }

    override fun onConnectionConnected() {
        Logger.d("onConnection Connected")
    }

    override fun onConnectionLost() {
        Logger.d("onConnection Lost")
    }

    override fun onCurrentTime(currentTime: Long) {
        Logger.d("onCurrentTime :  $currentTime")
    }

    override fun onEndVideo(content: String) {
        Logger.d("video End, videoHash is: $content")

        eventManager.videoEndEvent()
        videoIsPlaying.postValue(false)

        // play next video
        getNextVideoData(videoModel.entityId)
    }

    override fun onError(errorMessage: String, errorCode: Number) {
        Logger.d("onError : error message is : $errorMessage")
        handleVideoError(errorCode.toInt())
        videoIsLoading.postValue(false)
    }

    private fun findVideoHashInRelatedVideos(videoHash: String): Int {
        relativeVideos.value?.forEachIndexed { index, video ->
            video.videoHash?.let {
                if (it == videoHash)
                    return index
            }
        }
        return -1
    }

    override fun onError(content: String?) {
        Logger.d("on Error : $content")
    }

    override fun onFullScreenChange(isFullScreen: Boolean) {
        Logger.d("fullscreen changed from player!")
        fullscreenStateChanged.postValue(true)
    }

    private fun handleVideoError(errorCode: Int) {
        when (errorCode) {
            HttpURLConnection.HTTP_UNAUTHORIZED -> {
//                refreshTokenAndSetMediaSource()
                refreshTokenChecking()
            }
            else -> {
                eventManager.videoErrorEvent()
                errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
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
                        podStreamer?.setToken(result.data)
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

    fun playVideo() {
        podStreamer?.play()
    }

    fun pauseVideo() {
        podStreamer?.pause()
        lastRegisterJob?.cancel()
        videoIsPlaying.postValue(false)
    }

    fun resumeVideo() {
        updateActiveSubscriptionStatus()
        val needSubscribe = needPremiumService.value?.let {
            it
        } ?: kotlin.run {
            false
        }
        lastRegisterJob?.let {
            if (::videoModel.isInitialized && (lastRegisterJob!!.isCancelled || needSubscribe)) {
                registerVideo(videoModel.entityId, resetStreamPlayer)
            }
        }
    }

    fun isVideoLoading(): Boolean = videoIsLoading.value == true

    /**
     * Relative videos
     */
    fun isRelatedVideosLoading(): Boolean = relativeVideosLoading.value == true
    fun isRelatedFirstPage(): Boolean = relativeVideosPageNumber == 1

    private fun registerAndGetRelativeVideos() {

        // Its important to run getRelativeVideos firstly and then  registerVideo
        viewModelScope.launch {
            getRelativeVideos()
            registerVideo(videoModel.entityId, resetStreamPlayer)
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

    fun registerVideo(entityId: Long, resetPlayer: Boolean) {
        lastRegisterJob = viewModelScope.launch {
            videoIsLoading.postValue(true)
            when (val result = videoRepositoryUseCase.registerVideoForStream(
                entityId,
                BuildConfig.FLAVOR, playerType.value!!
            )) {
                is Result.Success -> {
                    needPremiumService.postValue(false)
                    needRegisterAgain.value = false

                    result.data.advertisement?.let {
                        hasAdVideo = true
                        hlsStream.value = it
                        videoStream = result.data
                    } ?: kotlin.run {
                        hasAdVideo = false
                        hlsStream.value = result.data
                    }

                    if (videoModel.type == ProductType.Film)
                        startPremiumTimer()

                    if (playerType.value == StreamType.HLS)
                        startHlsWatchTimeTimer()

                    if (playerType.value == StreamType.MPEG_DASH)
                        checkStreamAndPlayVideo(result.data, resetPlayer)

                    sendPlayVideoEvent(getVideoTitle())

                }
                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }
                        Error.AccessDenied -> {
                            pauseVideo()
//                            needSubscription.postValue(true)
                            val needDialog: Boolean =
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

                            needPremiumService.value = true

                        }
                        else -> {
                            needRegisterAgain.postValue(true)
                            eventManager.videoErrorEvent()
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
                        }
                    }
                }
            }
            videoIsLoading.postValue(false)
        }
    }


    private suspend fun checkStreamAndPlayVideo(stream: Stream, resetPlayer: Boolean) {
        stream.apply {
            if (streamIsReady) {
//                startPremiumTimer()
                val request = PlayMediaRequest.Builder(userToken, videoHash, defaultQuality)
                    .manifest(manifest!!)
                    .consumeLink(consumeLink!!)
                    .produceLink(produceLink!!)
//                    .refreshLink(refreshLink)
                    .playWithConsumerLink()
                    .build()

                podStreamer?.playMedia(request)

            } else {
                Logger.e("Stream not READY! , wait for 1 second and try again!")
                delay(1000)
                checkStreamAndPlayVideo(stream, resetPlayer)
            }
        }

    }

    fun getPlayerType(videoHash: String) {
        viewModelScope.launch {
            startLoading()
            when (val result = videoRepositoryUseCase.getVideoStreamState(videoHash)) {
                is Result.Success -> {
                    playerType.postValue(result.data.streamType)
                }
                is Result.Error -> {
//                    errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_player_type_error_not_found))
                    playerType.postValue(StreamType.HLS)
                }
            }
        }
    }

    private fun startPremiumTimer() {
        timerJob?.cancel()
        timerJob = startCoroutineTimer(1000, 60000) {
            if (playerType.value == StreamType.MPEG_DASH)
                podStreamer?.getTotalWatchTime()
            else {
                Logger.d(
                    "javad",
                    "startPremiumTimer is trig , watch is : $watchTime and hlsWatchTime is :  $hlsWatchTime"
                )
                saveWatchTime(watchTime - hlsWatchTime)
                hlsWatchTime = watchTime
            }
        }
    }

    private inline fun startCoroutineTimer(
        delayMillis: Long = 0,
        repeatMillis: Long = 20000,
        crossinline action: () -> Unit
    ) = viewModelScope.launch {
        delay(delayMillis)
        if (repeatMillis > 0) {
            while (true) {
                action()
                delay(repeatMillis)
            }
        } else {
            action()
        }
    }

    private inline fun startHlsWatchTimeTimer(
        delayMillis: Long = 0,
        repeatMillis: Long = 1000
    ) = viewModelScope.launch {
        delay(delayMillis)
        if (repeatMillis > 0) {
            while (true) {
                hlsVideoPlayer?.let {
                    Logger.d("javad", "player is counting ... ")
                    if (it.isPlaying) {
                        watchTime += 1
                    }
                }

                delay(repeatMillis)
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

    private fun sendPlayVideoEvent(title: String) {
        eventManager.playVideoEvent(title)
        viewModelScope.launch {
            videoRepositoryUseCase.createPlayEvent(videoModel.entityId, videoModel.postId)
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

    fun sendClickOnVideo(title: String) {
        eventManager.clickOnVideo(title)
    }

    private fun sendIsBoughtSubscription() {
        eventManager.sendIsBoughtSubscription()
    }

    private fun sendPaymentIsNotSuccessful() {
        eventManager.paymentIsNotSuccessful()
    }


    private fun saveVideo(video: Video) {
        GlobalScope.launch(Dispatchers.IO) {
            videoRepositoryUseCase.saveVideo(video)
        }
    }

    private fun isVideoExist(entityId: Long) = runBlocking {

        async(Dispatchers.IO) {
            val result = videoRepositoryUseCase.isVideoExist(entityId)
            videoIsDownloaded.postValue(result)
            return@async result
        }
    }


    fun refreshLiveData() {
        videoIsDownloaded.value = videoIsDownloaded.value
    }

    fun releaseExo() {
        exoPlayer?.release()
    }


    fun getDownloadDetail() {
        viewModelScope.launch(Dispatchers.IO) {

            isNotCompletedVideo.postValue(videoRepositoryUseCase.isExistNotCompletedVideo())

            when (val result =
                videoRepositoryUseCase.downloadRequest(videoModel.entityId, 240)) {
                is Result.Success -> {
                    result.data.let {
                        Log.d(
                            "DownloadHelper",
                            "result is : ${it.progressiveLink} ,  ${it.size}  , ${it.videoHash}"
                        )
                        downloadVideoSize = it.size
                        videoDownloadLink.postValue(it.progressiveLink)

                    }
                }
                is Result.Error -> {
                    Log.d("DownloadHelper", "getDownloadDetail  : msg ${result.error}")
                    videoDownloadLink.postValue(null)
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }
                        Error.AccessDenied -> {
                            needPremiumService.postValue(true)
                        }
                        else -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error))
                        }
                    }

                }
            }
        }
    }

    fun saveVideoModel(videoModel: Video) {
        viewModelScope.launch(Dispatchers.IO) {
            videoRepositoryUseCase.saveVideo(videoModel)
        }
    }

    fun isVideoExistInDownloadList() {
        viewModelScope.launch(Dispatchers.IO) {
            isVideoExitInDB.postValue(videoRepositoryUseCase.isVideoExist(videoModel.entityId))
        }
    }

    fun isExistNotCompletedVideo() {
        viewModelScope.launch(Dispatchers.IO) {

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


}