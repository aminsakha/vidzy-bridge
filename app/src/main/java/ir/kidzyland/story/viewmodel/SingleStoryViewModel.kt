package ir.kidzyland.story.viewmodel

import android.app.Activity
import android.media.session.PlaybackState
import android.text.TextUtils
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.fanap.android.offlinestream.data.model.ErrorOutPut
import com.fanap.android.offlinestream.data.model.FileSetup
import com.fanap.android.offlinestream.progressivedatasource.EventListenerImp
import com.fanap.android.offlinestream.progressivedatasource.ProgressiveSourceHelper
import com.fanap.android.offlinestream.util.Constants
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.upstream.HttpDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.connectivitymanager.CheckConnectivityModule
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.extension.toSeconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import toDomain
import java.net.HttpURLConnection
import javax.inject.Inject


@HiltViewModel
class SingleStoryViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel(), EventListenerImp {


    companion object {
        private const val SERVER_ADDRESS_PRODUCTION = "http://offline-stream.pod.ir:80/"
        private const val SERVER_ADDRESS_SANDBOX = "http://sandbox-offline-stream.pod.ir"
        private const val REFRESH_TOKEN_MAX_COUNTER = 3
    }

    lateinit var storyModel: StoryModel
    var downloadLinkLiveData: MutableLiveData<String> = MutableLiveData()
    var downloadSizeLiveData: MutableLiveData<Long> = MutableLiveData()
    var downloadSize: Long = 0
    val story: MutableLiveData<StoryModel> = MutableLiveData()
    val downloadStoryModel: MutableLiveData<StoryModel> = MutableLiveData()
    fun storyModelIsInitialized() = ::storyModel.isInitialized


    fun storyIsInitialized() = story.value != null

    val storyIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val registerError: MutableLiveData<Boolean> = MutableLiveData()
    val getStoryError: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadDialog: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadLimitToast: MutableLiveData<Int> = MutableLiveData()
    var resetPlayer = true
    private var refreshTokenCounter = 0

    private var startPlayingTime: Long = 0
    private var storyDurationTime: Long = 0
    val storyDuration: MutableLiveData<Long> = MutableLiveData()
    val slideIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val storyIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val needSubscription: MutableLiveData<Boolean> = MutableLiveData()
    val showSuggestedView: MutableLiveData<Boolean> = MutableLiveData()
    val showTextIcon: MutableLiveData<Boolean> = MutableLiveData()
    val showInfoIcon: MutableLiveData<Boolean> = MutableLiveData()

    var nextSlideTime: Int = 1
    var nextCalculatedPageNumber: Int = 0
    var currentCalculatedPageNumber: Int = 0
    var sliderItemsStartTimes: MutableList<Int>? = null
    var userSlideChangeTimer: Int = 0
    var isUserSlides = true
    var hasSliderMoreThanOneSlide: Boolean = false

    val suggestedStories: MutableList<StoryModel> = arrayListOf()
    var suggestedIsShow = false

    private var dataSourceManager: ProgressiveSourceHelper? = null
    private var storyPlayer: ExoPlayer? = null

    fun showSuggested() {
        showSuggestedView.value = true
    }

    private var sendPlayStoryErrorEventsOnce = true

    var timeStart = 0L
    var timeEnd = 0L
    var ssoId = "0"


    private var readyForFirstTime = true


    val favedStateSwitched: MutableLiveData<Boolean> = MutableLiveData()

    fun getStoryTitle(): String = storyModel.persianName.toString()

    fun getStoryAudioTitle(): String = storyModel.audioTitle.toString()

    fun getStoryImage(): String? = storyModel.coverImage

    fun getStorySlides(): List<String>? = storyModel.imagesGallery
    fun getStorySlidersTime(): List<String>? = storyModel.imagesGalleryTimes

    fun getStoryText(): String? = storyModel.text

    fun isStoryLocked(): Boolean = storyModel.audioFile.isNullOrBlank()

    fun isSuggestedStoriesLoaded(): Boolean = !suggestedStories.isNullOrEmpty()
    fun isDownloadReady(): Boolean = !downloadLinkLiveData.value.isNullOrEmpty()

    fun isUserLoggedIn(): Boolean = profileRepositoryUseCase.isLoggedIn()


    init {
        slideIsLoading.value = false
        getProfile()
    }


    fun getProfile() {
        profileRepositoryUseCase.getProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    ssoId = result.data.ssoId
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn) notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
    }


    /**
     * Story player
     */
    fun isStoryReady(): Boolean = !storyModel.audioFile.isNullOrBlank()

    fun getPlayer(): ExoPlayer? = storyPlayer

    fun stopPlayer() {
        getPlayer()?.apply {
            playWhenReady = false
            stop()
            seekTo(0)
        }
    }

    override fun onMediaSourcePrepared(mediaSource: MediaSource?) {
        super.onMediaSourcePrepared(mediaSource)
        if (startPlayingTime == 0L) startPlaying()
        storyPlayer?.let {
            mediaSource?.let { it1 ->
                it.addMediaSource(it1)
            }
            it.playWhenReady = true
            it.prepare()
        }
    }

    override fun onError(error: ErrorOutPut?) {
        super.onError(error)
        when (error?.errorCode?.toInt()) {
            Constants.ERROR_CODE_UNAUTHORIZED -> {
                Logger.d("Mehdi", "onError SDK : refreshTokenAndSetMediaSource()")
                refreshTokenAndSetMediaSource()
            }

            Constants.ERROR_CODE_NOT_FOUND -> {
                Logger.d("Mehdi", "onError SDK : updateProgressiveLinkAndResume()")
                resetPlayer = false
                registerStory(storyModel.entityId, resetPlayer)
            }

            Constants.ERROR_CODE_TIMEOUT -> {
                dataSourceManager?.cancelTimeOutAndContinue()
                Logger.d("SingleStoryViewModel", "get timeout")
                if (CheckConnectivityModule.checkHasConnectionAndInternet() != CheckConnectivityModule.ConnectivityState.HASINTERNET) {
                    Logger.d("SingleStoryViewModel", "no internet")
                    errorEvent.postValue(ErrorEvent(textRes = R.string.error_no_network_try_again))
                }
            }

            else -> {
                sendPlayStoryErrorEvent()
                errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
            }
        }
    }

    override fun onLog(logMessage: String?) {
        super.onLog(logMessage)
        Logger.d("onLog Offline SDK : ", "$logMessage")
    }

    fun setStory(storyModel: StoryModel) {
        downloadLinkLiveData.value = null
        getPlayer()?.apply {
            clearMediaItems()
            stop()
            stopLoading()
        }

        this.storyModel = storyModel

        storyIsLoading.value = true
        readyForFirstTime = true

    }

    fun getOneStory(entityId: Long) {
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSingleStory(entityId)) {
                is Result.Success -> {
                    needSubscription.value = result.data.audioFile.isNullOrEmpty()
                    story.value = result.data.toPresentation()
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun updateStory(storyModel: StoryModel) {
        this.storyModel = storyModel
        resetPlayer = true
        showSuggestedView.value = false
        suggestedIsShow = false
        getPlayer()?.clearMediaItems()
        if (storyModel.isStoryDownloaded()) {
            downloadStoryModel.value = storyModel
            playDownloadStoryEvent()
        } else registerStory(storyModel.entityId, resetPlayer)
    }

    private fun getSuggestedStories() {
        suggestedStories.clear()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories()) {
                is Result.Success -> {
                    if (!result.data.isNullOrEmpty()) {
                        suggestedStories.addAll(result.data.map { it.toPresentation() })
                    }
                }

                is Result.Error -> {
                    handleError(result.error)
                }
            }
        }
    }

    fun initialPlayer(activity: Activity) {
        if (dataSourceManager == null) {
            dataSourceManager = ProgressiveSourceHelper.Factory(
                if (BuildConfig.DEBUG) SERVER_ADDRESS_SANDBOX
                else SERVER_ADDRESS_PRODUCTION
            ).setListener(this@SingleStoryViewModel).setActivity(activity)
                .setToken(storyRepositoryUseCase.getToken()).createProgressiveDataSource()
        }
        dataSourceManager?.let {
            if (BuildConfig.DEBUG) it.activeLog()
        }

        if (storyPlayer == null) {
            val builder = DefaultLoadControl.Builder()
            builder.setBackBuffer(1000, true)
            storyPlayer = ExoPlayer.Builder(activity).setLoadControl(builder.build()).build()
            storyPlayer?.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    super.onPlaybackStateChanged(state)
                    Logger.d("BEE", "player state changed to : $state")
                    when (state) {
                        Player.STATE_READY -> {
                            if (readyForFirstTime) {
                                readyForFirstTime = false
                                sendPlayStoryEvent()
                                sendPlayStoryPerSSOIDEvent()
                            }
                            storyIsLoading.value = false
                        }

                        Player.STATE_BUFFERING -> storyIsLoading.value = true
                        Player.STATE_ENDED -> {
                            sendStoryEndedEvent(
                                storyModel.entityId, storyModel.persianName.toString()
                            )
                            storyIsPlaying.value = false
                            showSuggested()
                        }
                    }
                }


                override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
                    super.onPlayerStateChanged(playWhenReady, playbackState)

                    if (playWhenReady) {
                        storyDuration.value = storyPlayer!!.duration
                    }
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    super.onIsPlayingChanged(isPlaying)
                    storyIsPlaying.value = isPlaying
                }

                override fun onPlayerError(error: PlaybackException) {
                    super.onPlayerError(error)
                    storyIsLoading.value = false
                    error.cause?.let { it ->
                        if (it is HttpDataSource.InvalidResponseCodeException) {
                            when (it.responseCode) {
                                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                                    Logger.d(
                                        "Mehdi", "onPlayerError : refreshTokenAndSetMediaSource()"
                                    )
                                }

                                HttpURLConnection.HTTP_NOT_FOUND -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                                }

                                HttpURLConnection.HTTP_FORBIDDEN -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error_forbidden)
                                }

                                else -> {
                                    errorEvent.value =
                                        ErrorEvent(textRes = R.string.story_play_source_error)
                                    storyPlayer?.retry()
                                }
                            }
                        } else {
                            Logger.d("Mehdi", "onPlayerError : source Error")
                            storyPlayer?.retry()
                        }
                    } ?: kotlin.run {
                        sendPlayStoryErrorEvent()
                        errorEvent.value = ErrorEvent(textRes = R.string.story_play_unknown_error)
                    }
                }
            })
        }
    }

    private fun refreshTokenAndSetMediaSource() {
        viewModelScope.launch {
            storyIsLoading.value = true
            slideIsLoading.value = true
            when (val result = storyRepositoryUseCase.refreshToken().also {
                slideIsLoading.value = false
            }) {
                is Result.Success -> {
                    refreshTokenCounter = 0
                    storyRepositoryUseCase.getToken()?.let {
                        Logger.d("Mehdi", "refreshToken() NewToken = $it")
                        updateTokenAndResume(it)
                    }
                }

                is Result.Error -> {
                    Logger.d("Mehdi", "refreshToken() Error = ${result.error}")
                    refreshTokenCounter++
                    if (refreshTokenCounter <= REFRESH_TOKEN_MAX_COUNTER) {
                        refreshTokenAndSetMediaSource()
                    } else handleError(result.error)
                }
            }
        }
    }

    private fun createStoryUrlFromHash(storyHash: String): String =
        BuildConfig.STORY_BASE_URL + storyHash

    private fun addStoryToPlayer(userToken: String, link: String?, size: Long) {
        storyPlayer?.apply {
            stopPlayer()
            storyIsLoading.value = true
            dataSourceManager?.let {
                it.prepareStreaming(
                    FileSetup.Builder().setProgressiveLink(link).setSize(size).build()
                )
            }
        }
    }

    private fun updateTokenAndResume(userToken: String) {
        storyIsLoading.value = true
        dataSourceManager?.let {
            Logger.d("Mehdi", "updateTokenAndResume() New Token = $userToken")
            it.updateTokenAndContinue(userToken)
        }
    }

    private fun updateProgressiveLinkAndResume(link: String) {
        storyIsLoading.value = true
        dataSourceManager?.let {
            it.updateProgressiveLinkAndContinue(link)
        }
    }

    fun playStory() {
        getPlayer()?.apply {
            storyIsPlaying.value = true
            when (playbackState) {
                PlaybackState.STATE_STOPPED -> {
                    playWhenReady = true
                    prepare()
                }

                PlaybackState.STATE_FAST_FORWARDING -> {
                    seekTo(0)
                    playWhenReady = true
                    prepare()
                }

                else -> play()
            }
        }
    }

    fun getStoryDuration(): String = getPlayer()?.duration.toString()


    fun pausePlayer() {
        getPlayer()?.apply {
            storyIsPlaying.value = false
            pause()
        }
    }

    fun releasePlayer(duration: String) {
        sendUserStoryInfo(duration)
        dataSourceManager?.release()
        storyPlayer?.release()
    }

    /**
     * Save plying time
     */

    private fun startPlaying() {
        timeStart = System.currentTimeMillis()
        startPlayingTime = System.currentTimeMillis() / 1000
    }

    private fun createUserStoryInfo() {
        val endPlayingTime = System.currentTimeMillis() / 1000
        CoroutineScope(Dispatchers.IO).launch {
            storyRepositoryUseCase.createUserStoryInfo(
                storyModel.entityId,
                storyModel.persianName.toString(),
                startPlayingTime,
                endPlayingTime,
                storyDurationTime
            )
            startPlayingTime = 0
        }
    }

    fun sendUserStoryInfo(durationText: String) {
        var duration = 0L
        storyDurationTime = try {
            duration = durationText.toSeconds()
            storyModel.durationTime?.toLong() ?: duration

        } catch (e: java.lang.Exception) {
            duration
        }

        if (startPlayingTime > 0) {
            createUserStoryInfo()
        }
        if (timeStart > 0) {
            sendScreenTimeEvent()
            timeStart = 0
        }
    }

    private fun sendScreenTimeEvent() {
        timeEnd = System.currentTimeMillis()
        sendPlayStoryScreenTimeEvent(
            storyModel.entityId, storyModel.persianName.toString(), timeEnd - timeStart
        )
    }

    fun isStoryLoading(): Boolean = storyIsLoading.value == true

    private fun storyHasInfo(): Boolean {

        var infoList = arrayListOf(
            storyModel.author,
            storyModel.editor,
            storyModel.translator,
            storyModel.illustrator,
            storyModel.soundDesigner,
            storyModel.aboutStory
        )

        for (info in infoList)
            if (!TextUtils.isEmpty(info))
                return true

        return false
    }

    fun getStoryInfo(): String {
        var info = ""

        info += checkAndAddInfo("نویسنده: ", storyModel.author)
        info += checkAndAddInfo("ویراستار: ", storyModel.editor)
        info += checkAndAddInfo("مترجم: ", storyModel.translator)
        info += checkAndAddInfo("تصویرگر: ", storyModel.illustrator)
        info += checkAndAddInfo("طراح صدا و تدوین\u200Cگر: ", storyModel.soundDesigner)
        info += checkAndAddInfo("گویندگان: ", storyModel.narrators)
        info += checkAndAddInfo("\nدرباره قصه:\n", storyModel.aboutStory)

        return info
    }

    private fun checkAndAddInfo(title: String, component: String?): String {
        return if (!TextUtils.isEmpty(component)) {
            "$title$component\n"
        } else ""
    }


    fun getStory() {
        slideIsLoading.value = true
        getStoryError.value = false

        if (storyModel.isStoryDownloaded()) {
            viewModelScope.launch(Dispatchers.IO) {
                if (storyModel.text.isNullOrEmpty()) {
                    storyModel = storyRepositoryUseCase.getDownloadedStory(storyModel.entityId)
                        .toPresentation()
                }
            }.also {
                story.value = storyModel
                showTextIcon.value = (!TextUtils.isEmpty(storyModel.text))
                showInfoIcon.value = (storyHasInfo())
            }

            slideIsLoading.value = false
            storyIsLoading.value = false

        } else {
            viewModelScope.launch {
                storyIsLoading.value = true
                Logger.d("SingleStoryViewModel", "entityId = ${storyModel.entityId}")
                when (val result =
                    storyRepositoryUseCase.getSingleStory(storyModel.entityId).also {
                        slideIsLoading.value = false
                    }) {
                    is Result.Success -> {
                        getStoryError.value = false
                        needSubscription.value = result.data.audioFile.isNullOrEmpty()

                        story.value = result.data.toPresentation()
                        showTextIcon.postValue(!TextUtils.isEmpty(result.data.text))
                        showInfoIcon.postValue(storyHasInfo())
                    }

                    is Result.Error -> {
                        getStoryError.value = true
                        storyIsLoading.value = false
                        handleError(result.error)
                    }
                }
            }
        }
    }

    /**
     * Register story and get progressiveLink and size
     */

    fun registerStory(entityId: Long, resetPlayer: Boolean) {
        sendPlayStoryErrorEventsOnce = true
        viewModelScope.launch {
            storyIsLoading.value = true
            registerError.value = false
            delay(2000)
            Logger.d("SingleStoryViewModel", "entityId = ${storyModel.entityId}")
            when (val result = storyRepositoryUseCase.registerStory(entityId)) {
                is Result.Success -> {
                    getSuggestedStories()
                    result.data.let { streamItem ->
                        if (TextUtils.isEmpty(streamItem.link)) {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                            return@launch
                        }
                        downloadLinkLiveData.value = streamItem.link
                        downloadSizeLiveData.value = streamItem.size
                        downloadSize = streamItem.size
                        if (resetPlayer) {
                            addStoryToPlayer(
                                streamItem.userToken, streamItem.link, streamItem.size
                            )
                        } else {
                            streamItem.link?.let { updateProgressiveLinkAndResume(link = it) }
                        }

                        addOneToGuestPlayedStory()
                    }
                }

                is Result.Error -> {
                    storyIsLoading.value = false
                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                            pausePlayer()
                        }

                        Error.Internet -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
                            registerError.value = true
                        }

                        else -> {
                            registerStoryErrorEvent()
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                            registerError.value = true
                        }
                    }
                }
            }
        }
    }


    /**
     * handle payment
     */
    /*    fun extractionDataFromPaymentUri(paymentUri: Uri?) {
            val secondsLeft = paymentUri?.getQueryParameter("timeLeft")
            val paid = paymentUri?.getQueryParameter("paid")
            if (!paid.isNullOrEmpty() && paid == "True") {
                secondsLeft?.let {
                    subscriptionRepositoryUseCase.saveSubscriptionTimeEnds(it.toInt() * 1000L)
                }
                setVideo(videoModel)
                getVideo()
                messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_activated)
            } else
                messageEvent.value = MessageEvent(textRes = R.string.subscription_plan_canceled)

        }*/

    /**
     * Send Events
     */
    private fun sendPlayStoryEvent() {
        story.value?.entityId?.let {
            eventManager.playStoryEvent(
                it, story.value?.persianName.toString()
            )
        }
    }

    private fun sendPlayStoryErrorEvent() {
        story.value?.entityId?.let {
            if (sendPlayStoryErrorEventsOnce) {
                sendPlayStoryErrorEventsOnce = false
                eventManager.playStoryErrorEvent(
                    it, story.value?.persianName.toString()
                )
            }
        }
    }

    private fun registerStoryErrorEvent() {
        story.value?.entityId?.let {
            eventManager.registerStoryErrorEvent(
                it, story.value?.persianName.toString()
            )
        }
    }

    fun clickOnSuggestedStoryEvent(entityId: Long, title: String) {
        eventManager.clickOnSuggestedStoryInPlayer(entityId, title)
    }

    fun startDownloadEvent() {
        storyModel.persianName?.let {
            eventManager.startDownloadStoryEvent(
                storyModel.entityId, it
            )
        }
    }

    private fun playDownloadStoryEvent() {
        storyModel.persianName?.let {
            eventManager.playDownloadStoryEvent(
                storyModel.entityId, it
            )
        }
    }

    private fun sendFreeDownloadLimitReachedEvent(freeDownloadLimitCount: Int) {
        storyModel.persianName?.let {
            eventManager.freeDownloadLimitReachedEvent(
                storyModel.entityId, it, freeDownloadLimitCount
            )
        }
    }


    private fun sendPlayStoryScreenTimeEvent(entityId: Long, title: String, screenTime: Long) {
        eventManager.playStoryScreenTimeEvent(entityId, title, screenTime)
    }

    private fun sendPlayStoryPerSSOIDEvent() {
        if (isLoggedIn()) story.value?.entityId?.let {
            eventManager.playStoryPerSSOIDEvent(
                ssoId, story.value?.persianName.toString()
            )
        }
    }

    fun sendUserChangedStorySliderEvent() {
        story.value?.entityId?.let {
            eventManager.userChangedStorySliderEvent(
                ssoId, story.value?.persianName.toString()
            )
        }
    }

    private fun sendStoryEndedEvent(entityId: Long, title: String) {
        eventManager.storyEndedEvent(entityId, title)
    }

    fun canPlayStory(): Boolean {
        return profileRepositoryUseCase.isLoggedIn() || isGuestAllowedToPlayStory()
    }

    fun downloadStory(isServiceRunning: Boolean) {
        loading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            if (storyRepositoryUseCase.isStoryExist(storyModel.entityId) && isServiceRunning) {
                messageEvent.postValue(MessageEvent(textRes = R.string.THIS_STORY_IS_DOWNLOADING))
                loading.postValue(false)

            } else if (storyRepositoryUseCase.isStoryExist(storyModel.entityId)) {
                messageEvent.postValue(MessageEvent(textRes = R.string.THIS_STORY_IS_DOWNLOADED_BEFORE))
                loading.postValue(false)
                viewModelScope.launch {
                    storyRepositoryUseCase.cleanDownloadData()
                }

            } else if (isServiceRunning) {
                messageEvent.postValue(MessageEvent(textRes = R.string.OTHER_STORY_IS_DOWNLOADING))
                loading.postValue(false)

            } else {
                checkLicenseAndShowDialog()
            }
        }
    }

    private suspend fun checkLicenseAndShowDialog() {
        val job = viewModelScope.async { storyRepositoryUseCase.checkStoryAllowedToDownload() }
        val downloadLicense = job.await()
        loading.postValue(false)

        if (downloadLicense.isAllowed) {
            showDownloadDialog.postValue(true)

        } else {
            showDownloadLimitToast.postValue(storyRepositoryUseCase.getFreeDownloadLimitCount())
            sendFreeDownloadLimitReachedEvent(downloadLicense.allowedCount)
        }
    }

    fun saveStoryModel() {
        Logger.d("DOWNLOAD", "saving...............................................")
        viewModelScope.launch {
            storyModel.downloadState = DownloadState.IS_DOWNLOADING
            storyRepositoryUseCase.saveDownloadingStory(storyModel.toDomain())
        }
    }

    private fun getGuestPlayRemainCount(): Int {
        return profileRepositoryUseCase.getGuestPlayRemainCount()
    }

    private fun isGuestAllowedToPlayStory(): Boolean {
        return getGuestPlayRemainCount() > 0
    }

    private fun addOneToGuestPlayedStory() {
        Logger.d("GustStory", "gust PlayRemainCount is : " + getGuestPlayRemainCount())
        Logger.d("GustStory", "gust Played one time : " + getGuestPlayRemainCount())
        profileRepositoryUseCase.addOneToGuestPlayedStory()
        Logger.d("GustStory", "now gust PlayRemainCount is : " + getGuestPlayRemainCount())
        Logger.d(
            "GustStory",
            "------------------------------------------------------------------------------------ "
        )
    }

    fun calculateNextSlideTime() {
        Log.d("BeeB", "--------------------calculate slide time--------------------")

        sliderItemsStartTimes?.let {
            if (sliderItemsStartTimes!!.size > 1) {
                sliderItemsStartTimes!!.asReversed().forEachIndexed { index, time ->
                    if (getPlayerCurrentPosition() >= time) {

                        //last page
                        if (index == 0) {
                            nextSlideTime = Int.MAX_VALUE
                            nextCalculatedPageNumber = 0
                            currentCalculatedPageNumber = sliderItemsStartTimes!!.size - 1

                            Log.d(
                                "BeeB", "current Calculated Page: $currentCalculatedPageNumber"
                            )
                            Log.d("BeeB", "next Calculated Page: $nextCalculatedPageNumber")
                            Log.d("BeeB", "next Slide Time: $nextSlideTime")
                            return

                        } else {
                            nextSlideTime =
                                sliderItemsStartTimes!![sliderItemsStartTimes!!.size - index]
                            nextCalculatedPageNumber = sliderItemsStartTimes!!.size - index
                            currentCalculatedPageNumber = nextCalculatedPageNumber - 1

                            Log.d(
                                "BeeB", "current Calculated Page: $currentCalculatedPageNumber"
                            )
                            Log.d("BeeB", "next Calculated Page: $nextCalculatedPageNumber")
                            Log.d("BeeB", "next Slide Time: $nextSlideTime")
                            return
                        }
                    }
                }
            }
        }
    }

    fun getPlayerCurrentPosition(): Int {
        return getPlayer()?.contentPosition?.toInt()?.div(1000) ?: 0
    }

    fun updateUserSliderTimerWaitingCount() {
        userSlideChangeTimer = storyRepositoryUseCase.getUserChangedSliderTimerCount()
    }
}