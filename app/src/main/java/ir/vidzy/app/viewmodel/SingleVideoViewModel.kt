package ir.vidzy.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.WebView
import androidx.core.net.toUri
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.downloader.Progress
import com.fanap.podstream.listeners.EventListener
import com.fanap.podstream.streamer.PodStreamer
import com.fanap.podstream.util.ServerType
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.offline.DownloadRequest
import com.google.android.exoplayer2.offline.DownloadService
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.ui.PlayerControlView
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.cache.CacheDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.exoDownloader.DownloadUtil
import ir.vidzy.app.exoDownloader.ExoplayerDownloadService
import ir.vidzy.app.helper.DownloadHelper
import ir.vidzy.app.helper.IDownloadHelper
import ir.vidzy.app.mappers.toPresentation
import ir.vidzy.app.model.*
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.model.EmptyStateCause
import ir.vidzy.app.model.VideoModel
import ir.vidzy.app.util.messageHandler.ErrorEvent
import ir.vidzy.app.util.messageHandler.MessageEvent
import ir.vidzy.app.view.activity.SingleVideoActivity
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase
import ir.vidzy.domain.usecase.SubscriptionRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase
import kotlinx.android.synthetic.main.activity_video_play.*
import kotlinx.coroutines.*
import java.io.IOException
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleVideoViewModel @Inject constructor(
    private val videoRepositoryUseCase: VideoRepositoryUseCase,
    private val favouriteRepositoryUseCase: FavouriteRepositoryUseCase,
    private val subscriptionRepositoryUseCase: SubscriptionRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
    private val vidzyPreferences: VidzyPreferences
) : BaseViewModel(), EventListener, IDownloadHelper {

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
    val needSubscription: MutableLiveData<Boolean> = MutableLiveData()
    val needSubscriptionForDownload: MutableLiveData<Boolean> = MutableLiveData()
    val needInformationDialog: MutableLiveData<Boolean> = MutableLiveData()

    val relativeVideos: MutableLiveData<MutableList<VideoModel>> = MutableLiveData()
    val relativeVideosLoading: MutableLiveData<Boolean> = MutableLiveData()
    val relativeEmptyState: MutableLiveData<EmptyStateCause> = MutableLiveData()
    private var relativeVideosPageNumber = 1
    private var hasMoreRelatedVideo = true

    private var resetStreamPlayer = false

    private var isAllowedRefreshToken = true


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()
    val fullscreenStateChanged: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloading: MutableLiveData<Boolean> = MutableLiveData()
    val videoIsDownloaded: MutableLiveData<Boolean> = MutableLiveData()


    val isVideoExitInDB: MutableLiveData<Boolean> = MutableLiveData()
    val isNotCompletedVideo: MutableLiveData<Boolean> = MutableLiveData()

    var downloadId: Int? = null
    var downloadedByte: Long? = null
    var allFileBytes: Long? = null
    var videoDownloadLink: MutableLiveData<String?> = MutableLiveData()
    var downloadVideoSize: Int = 0

    private enum class SingleActivityType { ONLINE, OFFLINE }

    private var activityType: SingleActivityType = SingleActivityType.ONLINE
    private var exoPlayer: SimpleExoPlayer? = null


    init {
        videoIsDownloading.value = false
//        videoIsDownloaded.value = false
        DownloadHelper.invoke(videoRepositoryUseCase, this)
        needRegisterAgain.value = false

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

    fun getRootPath() = videoRepositoryUseCase.getRootDirPath()


    fun getVideoTitle(): String = videoModel.title

    fun getVideoImage(): String? = videoModel.image

    fun isVideoLocked(): Boolean = videoModel.videoHash.isNullOrBlank()

    fun isVideoFaved(): Boolean = videoModel.isFaved


    fun checkLoggedInStatus() = profileRepositoryUseCase.isLoggedIn()

    /**
     * Video player
     */
    fun setVideo(
        context: Context?,
        videoModel: VideoModel,
        videoWebView: WebView?,
        exoController: PlayerControlView?,
        offlineVideoView: PlayerView?
    ) {
        if (activityType == SingleActivityType.ONLINE) {
            lastRegisterJob?.cancel()
            stopLoading()
            podStreamer?.pause()

            runBlocking {
                if (isVideoExist(videoModel.entityId).await()) {

                } else {
                    initialPlayer(videoWebView!!)
                }
            }

        this.videoModel = videoModel
        videoTitleChanged.value = videoModel.title
        getFavFromDb()

        // reload related videos
        relativeVideosPageNumber = 1
        hasMoreRelatedVideo = true
        relativeVideos.value?.clear()

        videoIsLoading.value = true

        registerAndGetRelativeVideos()


        } else {

            this.videoModel = videoModel
            context?.let {


                // Create a read-only cache data source factory using the download cache.

                val cacheDataSourceFactory: DataSource.Factory = CacheDataSource.Factory()
                    .setCache(DownloadUtil.getDownloadCache(it)!!)
//            .setUpstreamDataSourceFactory(httpDataSourceFactory)
                    .setCacheWriteDataSinkFactory(null) // Disable writing.



                val player = ExoPlayer.Builder(it)
                    .setMediaSourceFactory(
                        DefaultMediaSourceFactory(it)
//                    .setDataSourceFactory(cacheDataSourceFactory)
                    )
                    .build()

                val url =
                    videoModel.offlineUrl

                val mediaSource = ProgressiveMediaSource.Factory(cacheDataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(url!!.toUri()))
                player.setMediaSource(mediaSource)
                player.prepare()

                offlineVideoView!!.clipToOutline = true
                offlineVideoView.controllerAutoShow = true
                offlineVideoView.useController = true

                player!!.playWhenReady = true
                offlineVideoView.player = player

            }
        }
    }

    fun getVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getVideo(videoId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()
                    favedStateSwitched.value = result.data.isFaved
                    video.value = result.data.toPresentation()
                }
                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    private fun getNextVideoData(videoId: Long) {
        viewModelScope.launch {
            when (val result = videoRepositoryUseCase.getNextVideo(videoId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.videoHash.isNullOrEmpty()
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
    }

    private fun playNextVideo(videoModel: VideoModel) {
        Logger.d("update video model, title is: ${videoModel.title}")
        this.videoModel = videoModel
        videoTitleChanged.postValue(videoModel.title)
        getFavFromDb()
        registerVideo(videoModel.entityId, resetStreamPlayer)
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

    override fun onEndVideo(content: String) {
        Logger.d("video End, videoHash is: $content")
        eventManager.videoEndEvent()
        videoIsPlaying.postValue(false)
        // play next video
        getNextVideoData(videoModel.entityId)
    }

    override fun onError(errorMessage: String, errorCode: Number) {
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
        val needSubscribe = needSubscription.value?.let {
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

    suspend fun getRelativeVideos() {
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
                    handleNoRelatedVideo()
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
            when (val result = videoRepositoryUseCase.registerVideoForStream(entityId)) {
                is Result.Success -> {
                    needSubscription.postValue(false)
                    needRegisterAgain.value = false
                    checkStreamAndPlayVideo(result.data, resetPlayer)
                }
                is Result.Error -> {
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }
                        Error.AccessDenied -> {
                            pauseVideo()
                            needSubscription.postValue(true)
                            val needDialog: Boolean =
                                subscriptionRepositoryUseCase.getSubscriptionTimeEnds() - System.currentTimeMillis() > 0
                            if (needDialog)
                                needInformationDialog.value = true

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
                sendPlayVideoEvent(getVideoTitle())
                if (resetPlayer) {
                    podStreamer?.resetAndNextMedia(
                        userToken,
                        videoHash,
                        defaultQuality,
                        consumeLink,
                        produceLink,
                        manifest
                    )
                } else {
                    resetStreamPlayer = true
                    podStreamer?.playMedia(
                        userToken,
                        videoHash,
                        defaultQuality,
                        consumeLink,
                        produceLink,
                        manifest
                    )
                }
            } else {
                Logger.e("Stream not READY! , wait for 1 second and try again!")
                delay(1000)
                checkStreamAndPlayVideo(stream, resetPlayer)
            }
        }

    }


    /**
     * handle payment
     */
    fun extractionDataFromPaymentUri(paymentUri: Uri?, videoWebView: WebView) {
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
                setVideo(null, videoModel, videoWebView, null, null)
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
                favouriteRepositoryUseCase.addToFavourites(videoModel.entityId, videoModel.postId)
                    .also { stopLoading() }) {
                is Result.Success -> {
                    favouriteRepositoryUseCase.insertFav(videoModel.postId)
                    sendClickOnFave(title = getVideoTitle())
                    messageEvent.value = MessageEvent(textRes = R.string.video_added_to_favourite)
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


    fun downloadVideo(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
//            downloadVideoFile(context)
            DownloadHelper.downloadResumeVideoFile(
                context,
                Video(
                    videoModel.postId,
                    videoModel.entityId,
                    videoModel.type,
                    videoModel.title,
                    "",
                    videoModel.price,
                    videoModel.hasSubscription,
                    videoModel.image,
                    videoModel.isFaved,
                    videoModel.videoHash,
                    null,
                    false,
                    0, 0, null
                ), null
            )
        }
    }


    fun onBackHandle() {
        DownloadHelper.pauseDownload()
        DownloadHelper.saveDownloadingVideo()
        DownloadHelper.clearDownloadState()
    }

    override fun onCleared() {
        DownloadHelper.pauseDownload()
        super.onCleared()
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

    fun initializeExoPlayer(
        context: Context,
        video: VideoModel?,
        exoController: PlayerControlView,
        offlineVideoView: PlayerView
    ) {
        video?.let {
            exoPlayer = SimpleExoPlayer.Builder(context).build()
            offlineVideoView.clipToOutline = true
            offlineVideoView.player = exoPlayer
            exoController.player = exoPlayer

            val path =
                "${getRootPath()}/${it.title}.mp4"

            val mediaItem: MediaItem =
                MediaItem.fromUri(path)

            exoPlayer!!.setMediaItem(mediaItem)
            exoPlayer!!.prepare()
            exoPlayer!!.playWhenReady = true
            offlineVideoView.controllerAutoShow = true
            offlineVideoView.useController = true
        }
    }

    fun releaseExo() {
        exoPlayer?.release()
    }

    override fun onStartOrResumeListener() {
        Log.d("DownloadHelper", "onStartOrResumeListener 0: ")
        videoIsDownloading.value = true

    }

    override fun onPauseListener() {
        Log.d("DownloadHelper", "onPauseListener  0: ")
        videoIsDownloading.value = false

    }

    override fun onCancelListener() {
        Log.d("DownloadHelper", "onCancelListener 0: ")
        videoIsDownloading.value = false
    }

    override fun onProgressListener(progress: Progress) {
        Log.d("DownloadHelper", "onProgressListener 0: ")
        downloadedByte = progress.currentBytes
        allFileBytes = progress.totalBytes
        val progressPercent: Long = progress.currentBytes * 100 / progress.totalBytes
        NotificationManager.updateNotificationProgressBar(
            progressPercent.toInt(),
            allFileBytes!!,
            downloadedByte!!
        )
    }

    override fun onDownloadComplete(context: Context) {
        Log.d("DownloadHelper", "onDownloadComplete 0: ")
        videoIsDownloading.value = false
        videoIsDownloaded.value = true

        NotificationManager.cancelNotification()
        NotificationManager.showNotification(
            context,
            NotificationModel(
                NotificationType.ALERT,
                12,
                1,
                "",
                context.getString(R.string.single_video_is_downloaded),
                null,
                null,
                123
            )
        )

        saveVideo(
            Video(
                videoModel.postId,
                videoModel.entityId,
                videoModel.type,
                videoModel.title,
                null,
                0,
                false,
                videoModel.image,
                false,
                videoModel.videoHash,
                downloadId = downloadId.toString(),
                isDownloaded = true,
                downloadedBytes = downloadedByte,
                allBytes = allFileBytes, videoDownloadLink.value
            )
        )

    }

    override fun onError() {
        Log.d("DownloadHelper", "onError 0: ")
    }

    fun getDownloadDetail(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            when (val result = videoRepositoryUseCase.downloadRequest(videoModel.entityId, 240)) {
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

                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.video_play_source_error_not_found))
                        }
                        Error.AccessDenied -> {
                            needSubscriptionForDownload.postValue(true)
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

    fun isVideoExistInDownloadList(entityId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            isVideoExitInDB.postValue(videoRepositoryUseCase.isVideoExist(entityId))
        }
    }

    fun isExistNotCompletedVideo() {
        viewModelScope.launch(Dispatchers.IO) {
            isNotCompletedVideo.postValue(videoRepositoryUseCase.isExistNotCompletedVideo())
        }
    }

    fun handleIsDownloadingVideo(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val key = DownloadUtil.getDownloadCache(context).keys.find { item ->
                item == videoRepositoryUseCase.getDownloadingVideoLink(videoModel.entityId)
            }
            DownloadUtil.getDownloadCache(context).release()

            val download =
                DownloadUtil.getDownloadManagerInstance()?.currentDownloads?.find { item -> item.request.uri == key?.toUri() }

            val fileSize = videoRepositoryUseCase.getDownloadingVideoSize(videoModel.entityId)

            key?.let {
                downloadVideoSize = fileSize?.toInt()!!
                videoDownloadLink.postValue(key!!)
                startDownloadUsingExo(context, key!!)
            }

            getDownloadDetail(context)

/*            key?.let {
                DownloadService.sendPauseDownloads(
                    context,
                    ExoplayerDownloadService::class.java,
                    false
                )

            } ?: kotlin.run {
                DownloadService.sendResumeDownloads(
                    context,
                    ExoplayerDownloadService::class.java,  *//* foreground= *//*
                    false
                )
            }*/
        }
    }


    fun startDownloadUsingExo(context: Context, url: String) {
        com.google.android.exoplayer2.offline.DownloadHelper.forProgressive(context, url.toUri())
            .prepare(object : com.google.android.exoplayer2.offline.DownloadHelper.Callback {
                override fun onPrepared(helper: com.google.android.exoplayer2.offline.DownloadHelper) {
                    val downloadRequest =
                        DownloadRequest.Builder(
                            "${ExoplayerDownloadService.videoEntity!!.entityId} *_* ${ExoplayerDownloadService.videoEntity!!.title} *_* ${ExoplayerDownloadService.videoEntity!!.image} *_* ${ExoplayerDownloadService.fileSize} *_* $url",
                            url.toUri()
                        )
                            .build()
                    DownloadService.sendAddDownload(
                        context,
                        ExoplayerDownloadService::class.java,
                        downloadRequest,
                        false
                    )
                }

                override fun onPrepareError(
                    helper: com.google.android.exoplayer2.offline.DownloadHelper,
                    e: IOException
                ) {

                }

            })
    }


}