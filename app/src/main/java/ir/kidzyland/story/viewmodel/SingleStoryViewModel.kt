package ir.kidzyland.story.viewmodel

import android.os.Bundle
import android.support.v4.media.session.PlaybackStateCompat
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzy.logger.Logger
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DownloadState
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.NightMode
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.util.services.MediaPlaybackConstants.CUSTOM_EVENT_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.META_DATA_KEY
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_NOT_FOUND
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_ERROR_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_FALSE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.REGISTER_NO_LINK_TRUE
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_ENDED
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_INTERNET_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_SOURCE_ERROR
import ir.kidzyland.story.util.services.MediaPlaybackConstants.STORY_PLAY_UNKNOWN_ERROR
import ir.kidzyland.story.viewmodel.HomeViewModel.Companion.appStartTime
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import toDomain
import javax.inject.Inject


@HiltViewModel
class SingleStoryViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager,
) : BaseViewModel() {

    lateinit var storyModel: StoryModel
    var downloadLinkLiveData: String? = null
    var downloadSizeLiveData: Long? = null
    val story: MutableLiveData<StoryModel> = MutableLiveData()
    val showDownloadIcon: MutableLiveData<Boolean> = MutableLiveData()

    val downloadStoryModel: MutableLiveData<StoryModel> = MutableLiveData()
    val onlineStoryModel: MutableLiveData<StoryModel> = MutableLiveData()

    private val _playMode = MutableLiveData<PlayMode<StoryModel>>()
    val playMode: LiveData<PlayMode<StoryModel>> = _playMode


    sealed class PlayMode<T>(open val data: T) {
        data class PlayOffline<T>(override val data: T) : PlayMode<T>(data)
        data class PlayOnline<T>(override val data: T) : PlayMode<T>(data)
    }


    companion object {
        var downloadStartTime: Long = 0
        var storyRegisterStartTime: Long = 0
    }

    fun storyModelIsInitialized() = ::storyModel.isInitialized


    fun storyIsInitialized() = story.value != null

    val registerError: MutableLiveData<Boolean> = MutableLiveData()
    val emptyHLSLinkError: MutableLiveData<Boolean> = MutableLiveData()
    val getStoryError: MutableLiveData<Boolean> = MutableLiveData()
    val isDownloading: MutableLiveData<Boolean> = MutableLiveData()
    val isPausedDownload: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadDialog: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadLimitToast: MutableLiveData<Int> = MutableLiveData()
    val storyDuration: MutableLiveData<Long> = MutableLiveData()
    val storyIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
    val showSuggestedView: MutableLiveData<Boolean> = MutableLiveData()
    val showTextIcon: MutableLiveData<Boolean> = MutableLiveData()
    val showInfoIcon: MutableLiveData<Boolean> = MutableLiveData()

    val storyEnded: MutableLiveData<Boolean> = MutableLiveData()

    var nextSlideTime: Int = 1
    var nextCalculatedPageNumber: Int = 0
    var currentCalculatedPageNumber: Int = 0
    var sliderItemsStartTimes: MutableList<Int>? = null
    var userSlideChangeTimer: Int = 0
    var isUserSlides = true
    var hasSliderMoreThanOneSlide: Boolean = false

    val suggestedStories: MutableList<StoryModel> = arrayListOf()
    var suggestedIsShow = false
    var dialogRatingShowed = false
    private var submitted = false

    fun showSuggested() {
        showSuggestedView.value = true
    }

    var ssoId = "0"

    fun fetchStoryModel(): StoryModel = storyModel

    fun getStoryTitle(): String = storyModel.persianName.toString()

    fun getStoryAudioTitle(): String = storyModel.audioTitle.toString()

    fun getStoryImage(): String? = storyModel.coverImage

    fun getStorySlides(): List<String>? = storyModel.imagesGallery

    fun getStorySlidersTime(): List<String>? = storyModel.imagesGalleryTimes

    fun getStoryText(): String? = storyModel.text

    fun isSuggestedStoriesLoaded(): Boolean = suggestedStories.isNotEmpty()

    fun isDownloadReady(): Boolean = showDownloadIcon.value == true

    private fun isStoryDownloaded() {
        viewModelScope.launch {
            if (profileRepositoryUseCase.isLoggedIn()) {
                showDownloadIcon.postValue(!storyRepositoryUseCase.isDownloadedStory(storyModel.entityId))
            }
        }
    }

    init {
        startLoading()
        getProfile()
    }

    private fun getProfile() {
        profileRepositoryUseCase.getUserProfile(false).onEach { result ->
            when (result) {
                is Result.Success -> {
                    notLoggedIn.value = false
                    ssoId = result.data.ssoId.toString()
                }

                is Result.Error -> {
                    if (result.error is Error.NotLoggedIn) notLoggedIn.value = true
                }
            }
        }.launchIn(viewModelScope)
    }

    fun setStory(story: StoryModel) {
        downloadLinkLiveData = null
        this.storyModel = story
        submitted = story.isSubmitted()

        isStoryDownloaded()
        startLoading()
        getSuggestedStories()
    }


    fun getOneStory(entityId: Long) {
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSingleStory(entityId)) {
                is Result.Success -> {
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
        isStoryDownloaded()
        initSliderParameters()
        showSuggestedView.value = false
        suggestedIsShow = false
        if (storyModel.isStoryDownloaded()) {
            downloadStoryModel.value = storyModel
            _playMode.value = PlayMode.PlayOffline(storyModel)
        } else {
            onlineStoryModel.value = storyModel
            _playMode.value = PlayMode.PlayOnline(storyModel)
        }
    }

    private fun getSuggestedStories() {
        suggestedStories.clear()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories(
                storyModel.entityId
            )) {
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


    private fun storyHasInfo(): Boolean {

        val infoList = arrayListOf(
            storyModel.author,
            storyModel.editor,
            storyModel.translator,
            storyModel.illustrator,
            storyModel.soundDesigner,
            storyModel.aboutStory
        )

        for (info in infoList)
            if (!info.isNullOrEmpty())
                return true

        return false
    }

    fun handleOnResumeStory() {
        if (storyModelIsInitialized() && !storyIsInitialized()) {
            getStory()
        }
    }

    fun getStory() {
        getStoryError.value = false

        if (storyModel.isStoryDownloaded()) {
            loadDownloadedStory()
        } else {
            loadOnlineStory()
        }
    }

    private fun loadDownloadedStory() {
        viewModelScope.launch {
            if (storyModel.text.isNullOrEmpty()) {
                storyRepositoryUseCase
                    .getDownloadedStory(storyModel.entityId)
                    ?.let { storyModel = it.toPresentation() }
            }

            story.value = storyModel
            showTextIcon.value = !storyModel.text.isNullOrEmpty()
            showInfoIcon.value = storyHasInfo()
            stopLoading()
        }
    }

    private fun loadOnlineStory() {
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSingleStory(storyModel.entityId)) {
                is Result.Success -> {
                    getStoryError.value = false
                    story.value = result.data.toPresentation()
                    showTextIcon.value = !result.data.text.isNullOrEmpty()
                    showInfoIcon.value = storyHasInfo()
                }

                is Result.Error -> {
                    getStoryError.value = true
                    stopLoading()
                    handleError(result.error)
                }
            }
        }
    }

    fun resetStoryDuration() {
        storyDuration.value = 0
    }


    /**
     * Register story and get progressiveLink and size
     */

    private fun getDownloadDetail(entityId: Long, isNewDownload: Boolean) {
        viewModelScope.launch {
            registerError.value = false

            storyRegisterStartTime = System.currentTimeMillis()

            when (val result = storyRepositoryUseCase.getDownloadLink(entityId)) {
                is Result.Success -> {
                    getSuggestedStories()
                    sendStoryRegisterDurationEvent()

                    val downloadModel = result.data

                    downloadLinkLiveData = downloadModel.link
                    downloadSizeLiveData = downloadModel.size

                    storyModel.downloadLink = downloadModel.link
                    storyModel.size = downloadModel.size
                    storyModel.downloadedBytes = 0

                    showDownloadDialog.value = isNewDownload
                    isPausedDownload.value = !isNewDownload
                }

                is Result.Error -> {
                    registerStoryErrorEvent()

                    when (result.error) {
                        Error.NotFound -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
                        }

                        Error.AccessDenied -> {
                        }

                        Error.Internet -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
                            registerError.value = true
                        }

                        else -> {
                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_download_unknown_error))
                            registerError.value = true
                        }
                    }
                }
            }
        }
    }

    /**
     * Send Events
     */
    fun sendPlayStoryEvent() {
        story.value?.entityId?.let {
            eventManager.playStoryEvent(
                it, story.value?.persianName.toString()
            )
        }
    }

    fun sendFromEnterToFirstPlayDurationEvent() {
        eventManager.fromEnterToFirstPlayDurationEvent(
            calculateTimeDifference(appStartTime, System.currentTimeMillis())
        )
    }

    private fun registerStoryErrorEvent() {
        storyRegisterStartTime = 0
        story.value?.entityId?.let {
            eventManager.registerStoryErrorEvent(
                it, story.value?.persianName.toString()
            )
        }
    }

    fun sendPlayStoryByStationEvent(title: String, stationType: EventManager.StoryStationType) {
        eventManager.playStoryByStationEvent(title, stationType)
    }

    fun startDownloadEvent() {
        storyModel.persianName?.let {
            eventManager.startDownloadStoryEvent(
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

    fun sendUserChangedStorySliderEvent() {
        story.value?.entityId?.let {
            eventManager.userChangedStorySliderEvent(
                ssoId, story.value?.persianName.toString()
            )
        }
    }

    fun downloadStory(isServiceRunning: Boolean) {
        startLoading()

        viewModelScope.launch {
            if (isServiceRunning) {
                messageEvent.postValue(MessageEvent(textRes = R.string.OTHER_STORY_IS_DOWNLOADING))
                stopLoading()
            } else {
                checkLicenseAndShowDialog()
            }
        }
    }

    private suspend fun checkLicenseAndShowDialog() {
        val downloadLicense = viewModelScope.async {
            storyRepositoryUseCase.checkStoryAllowedToDownload()
        }.await()

        stopLoading()

        // License not allowed → show toast and event, then return
        if (!downloadLicense.isAllowed) {
            showDownloadLimitToast.postValue(storyRepositoryUseCase.getFreeDownloadLimitCount())
            sendFreeDownloadLimitReachedEvent(downloadLicense.allowedCount)
            return
        }

        // License allowed → check current download state
        when (val result = storyRepositoryUseCase.getStoryDownloadState(storyModel.entityId)) {
            is Result.Success -> handleDownloadState(result.data)
            is Result.Error -> {
                // Story not in database → register it
                if (result.error is Error.EmptyResult) {
                    getDownloadDetail(storyModel.entityId, isNewDownload = true)
                }
            }
        }
    }

    private fun handleDownloadState(state: DownloadState) {
        when (state) {
            DownloadState.IS_DOWNLOADING -> isDownloading.value = true
            DownloadState.DOWNLOAD_COMPLETED -> {
                errorEvent.value = ErrorEvent(
                    textRes = R.string.activity_single_already_downloaded
                )
            }

            DownloadState.IS_PAUSED,
            DownloadState.HAS_ERROR -> getDownloadDetail(storyModel.entityId, isNewDownload = false)
        }
    }

    fun saveStoryModel() {
        Logger.d("DOWNLOAD", "saving...............................................")
        viewModelScope.launch {
            storyModel.downloadState = DownloadState.IS_DOWNLOADING
            storyModel.submitted = submitted
            storyRepositoryUseCase.saveDownloadingStory(storyModel.toDomain())
        }
    }

    fun calculateNextSlideTime(playerCurrentTime: Int) {
        val times = sliderItemsStartTimes ?: return
        if (times.size <= 1) return

        times.asReversed().forEachIndexed { index, time ->
            if (playerCurrentTime >= time) {
                if (index == 0) {
                    // Last page
                    nextSlideTime = Int.MAX_VALUE
                    nextCalculatedPageNumber = 0
                    currentCalculatedPageNumber = times.size - 1

                    Log.d(
                        "SLIDERR",
                        "current: $currentCalculatedPageNumber  next: $nextCalculatedPageNumber  " +
                                "currentTime: $playerCurrentTime  nextTime: $nextSlideTime"
                    )
                } else {
                    nextCalculatedPageNumber = times.size - index
                    currentCalculatedPageNumber = nextCalculatedPageNumber - 1
                    nextSlideTime = times[nextCalculatedPageNumber]

                    Log.d(
                        "SLIDERR",
                        "current: $currentCalculatedPageNumber  next: $nextCalculatedPageNumber  " +
                                "nextTime: $nextSlideTime"
                    )
                }
                return
            }
        }
    }

    fun rateStory(postId: Int, rate: Int) {
        viewModelScope.launch {
            storyRepositoryUseCase.rateStory(postId = postId, rate)
        }
    }

    fun isNightMode(): Boolean {
        return profileRepositoryUseCase.getNightMode() == NightMode.NIGHT.name
    }

    private fun sendStoryRegisterDurationEvent() {
        if (storyRegisterStartTime != 0L) {
            eventManager.storyRegisterDurationEvent(
                calculateTimeDifference(storyRegisterStartTime, System.currentTimeMillis())
            )
        }
    }

    fun updateUserSliderTimerWaitingCount() {
        userSlideChangeTimer = storyRepositoryUseCase.getUserChangedSliderTimerCount()
    }

    fun sendShowStoryTextEvent() {
        eventManager.showStoryText()
    }

    fun sendRateStoryEvent(title: String) {
        eventManager.rateStoryEvent(title)
    }

    fun sendShowStoryInfoEvent() {
        eventManager.showStoryInfo()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    fun sendPlayerWentBackgroundEvent() {
        eventManager.sendPlayerWentBackgroundEvent(getStoryTitle())
    }

    /**
     * session event
     */
    fun handleOnSessionEvent(event: String?, extras: Bundle?) {
        val value = extras?.getInt(META_DATA_KEY, 0) ?: 0
        Log.d("PLAY_BACK", "onSessionEvent called, value: $value")

        if (event != CUSTOM_EVENT_KEY || extras == null) return


        // we use META_DATA_KEY for mediaSource error
        when (value) {

            STORY_ENDED -> {
                showSuggested()
                storyEnded.value = true
            }

            REGISTER_ERROR_TRUE -> {
                registerError.value = true
            }

            REGISTER_ERROR_FALSE -> {
                registerError.value = false
            }

            REGISTER_ERROR_NOT_FOUND -> {
                errorEvent.postValue(
                    ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                )
                stopLoading()
            }

            REGISTER_NO_LINK_TRUE -> {
                Log.d(
                    "NEW_TEST",
                    "onMetadataChanged -> Metadata(REGISTER_NO_LINK_TRUE)"
                )
                errorEvent.postValue(
                    ErrorEvent(textRes = R.string.story_play_unknown_error)
                )
                emptyHLSLinkError.value = true
                stopLoading()
            }

            REGISTER_NO_LINK_FALSE -> {
                Log.d(
                    "NEW_TEST",
                    "onMetadataChanged -> Metadata(REGISTER_NO_LINK_FALSE)"
                )
                emptyHLSLinkError.value = false
            }

            STORY_PLAY_INTERNET_ERROR -> {
                Log.e(
                    "PLAY_BACK",
                    "Activity - onMetadataChanged : STORY_PLAY_INTERNET_ERROR"
                )
                errorEvent.postValue(
                    ErrorEvent(textRes = R.string.story_play_source_error)
                )
            }

            STORY_PLAY_UNKNOWN_ERROR -> {
                errorEvent.postValue(
                    ErrorEvent(textRes = R.string.story_play_unknown_error)
                )
                stopLoading()
            }

            STORY_PLAY_SOURCE_ERROR -> {
                errorEvent.postValue(
                    ErrorEvent(textRes = R.string.story_play_unknown_error)
                )
                stopLoading()
            }

            else -> {
                // nothing to do
            }
        }
    }

    /**
     * slider
     */
    fun handleSliderPageChanged(currentPlayerPosition: Int) {
        if (isUserSlides) {
            updateUserSliderTimerWaitingCount()
        } else {
            isUserSlides = true
        }

        calculateNextSlideTime(currentPlayerPosition)
    }

    fun handleSliderItemsStartTimes(duration: Long, slideCount: Int) {
        if (duration > 0 && slideCount > 1 && sliderItemsStartTimes == null) {
            sliderItemsStartTimes =
                evaluateSlidesStartTimes(
                    (duration / 1000).toInt(),
                    slideCount
                )
            calculateNextSlideTime(0)
        }
    }

    private fun evaluateSlidesStartTimes(duration: Int, slideCount: Int): ArrayList<Int> {
        val list = arrayListOf<Int>()
        val chunk = duration / slideCount
        for (c in 0 until slideCount) {
            list.add(c * chunk)
        }
        return list
    }

    fun initSliderParameters() {
        initSlidersCountFlag()
        setupSliderStartTimes()
    }

    fun initSlidersCountFlag() {

        if (storyModel.imagesGallery.isNullOrEmpty())
            hasSliderMoreThanOneSlide = false

        storyModel.imagesGallery?.let {
            hasSliderMoreThanOneSlide = it.size > 1
        }
    }

    fun setupSliderStartTimes() {
        val galleryTimes = storyModel.imagesGalleryTimes

        if (galleryTimes.isNullOrEmpty() || galleryTimes[0].isEmpty()) return

        val times = getStorySlidersTime() ?: return

        // Convert times to Int safely, sort them, and make a mutable list
        val startTimes = times.map { it.toIntOrNull() ?: 0 }
            .sorted()
            .toMutableList()

        // Ensure the first time is always 0
        if (startTimes.isNotEmpty()) {
            startTimes[0] = 0
        }

        sliderItemsStartTimes = startTimes
    }

    fun handlePlaybackStateCompat(state: PlaybackStateCompat?) {

        val playerState = state?.state ?: return

        val isPlaying = playerState == PlaybackStateCompat.STATE_PLAYING
        val isPaused = playerState == PlaybackStateCompat.STATE_PAUSED
        val isError = playerState == PlaybackStateCompat.STATE_ERROR

        if (isPaused || isPlaying || isError) {
            stopLoading()
        }

    }

    fun handleStorySlideTimer(currentPlayerPosition: Int) {
        if (userSlideChangeTimer == 1) {
            sendUserChangedStorySliderEvent()
            calculateNextSlideTime(currentPlayerPosition)
        }
        userSlideChangeTimer--
    }


}