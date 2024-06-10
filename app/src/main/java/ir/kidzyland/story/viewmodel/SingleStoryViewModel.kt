package ir.kidzyland.story.viewmodel

import android.text.TextUtils
import android.util.Log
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
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.calculateTimeDifference
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.util.messageHandler.MessageEvent
import ir.kidzyland.story.view.utils.extension.toEvent
import ir.kidzyland.story.viewmodel.MainViewModel.Companion.appStartTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import toDomain
import javax.inject.Inject


@HiltViewModel
class SingleStoryViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    lateinit var storyModel: StoryModel
    var downloadLinkLiveData: MutableLiveData<String?> = MutableLiveData()
    var downloadSizeLiveData: MutableLiveData<Long> = MutableLiveData()
    val story: MutableLiveData<StoryModel> = MutableLiveData()
    val downloadStoryModel: MutableLiveData<StoryModel> = MutableLiveData()

    var hlsLinkLiveData: MutableLiveData<String?> = MutableLiveData()

    companion object {
        var downloadStartTime: Long = 0
        var storyRegisterStartTime: Long = 0
    }

    fun storyModelIsInitialized() = ::storyModel.isInitialized


    fun storyIsInitialized() = story.value != null

    val storyIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val registerError: MutableLiveData<Boolean> = MutableLiveData()
    val getStoryError: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadDialog: MutableLiveData<Boolean> = MutableLiveData()
    val showDownloadLimitToast: MutableLiveData<Int> = MutableLiveData()
    val storyDuration: MutableLiveData<Long> = MutableLiveData()
    val slideIsLoading: MutableLiveData<Boolean> = MutableLiveData()
    val storyIsPlaying: MutableLiveData<Boolean> = MutableLiveData()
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

    fun showSuggested() {
        showSuggestedView.value = true
    }

    var ssoId = "0"

    fun getStoryTitle(): String = storyModel.persianName.toString()

    fun getStoryAudioTitle(): String = storyModel.audioTitle.toString()

    fun getStoryImage(): String? = storyModel.coverImage

    fun getStorySlides(): List<String>? = storyModel.imagesGallery
    fun getStorySlidersTime(): List<String>? = storyModel.imagesGalleryTimes

    fun getStoryText(): String? = storyModel.text

    fun isSuggestedStoriesLoaded(): Boolean = suggestedStories.isNotEmpty()
    fun isDownloadReady(): Boolean = !downloadLinkLiveData.value.isNullOrEmpty()

    init {
        slideIsLoading.value = false
        getProfile()
    }

    private fun getProfile() {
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

    fun setStory(storyModel: StoryModel) {
        downloadLinkLiveData.value = null

        this.storyModel = storyModel
        storyIsLoading.value = true
    }

    fun getOneStory(entityId: Long, tryOneTimeMore: Boolean = true) {
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSingleStory(entityId)) {
                is Result.Success -> {

                    if (result.data.audioFile.isNullOrEmpty())
                        if (tryOneTimeMore)
                            getOneStory(entityId, false)
                        else
                            errorEvent.value = Error.NotFound.toEvent()
                    else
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
        showSuggestedView.value = false
        suggestedIsShow = false
        if (storyModel.isStoryDownloaded()) {
            downloadStoryModel.value = storyModel
        } else registerStory(storyModel.entityId)
    }

    private fun getSuggestedStories(storyId: Int) {
        suggestedStories.clear()
        viewModelScope.launch {
            when (val result = storyRepositoryUseCase.getSuggestedStories(
                storyId,
                profileRepositoryUseCase.isLoggedIn()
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
        Logger.d("LOADING", "Story is Loading true get story")

        getStoryError.value = false

        if (storyModel.isStoryDownloaded()) {
            viewModelScope.launch(Dispatchers.IO) {
                if (storyModel.text.isNullOrEmpty()) {
                    storyModel = storyRepositoryUseCase.getDownloadedStory(storyModel.entityId)
                        .toPresentation()
                }
                withContext(Dispatchers.Main) {
                    story.value = storyModel
                    showTextIcon.value = (!TextUtils.isEmpty(storyModel.text))
                    showInfoIcon.value = (storyHasInfo())
                }
            }

            slideIsLoading.value = false
            storyIsLoading.value = false

        } else {
            viewModelScope.launch {
                storyIsLoading.value = true
                Logger.d("LOADING", "Story is Loading true get story else")

                when (val result =
                    storyRepositoryUseCase.getSingleStory(storyModel.entityId).also {
                        slideIsLoading.value = false
                    }) {
                    is Result.Success -> {
                        getStoryError.value = false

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

    fun registerStory(entityId: Long) {
        viewModelScope.launch {
            storyIsLoading.value = true
            Logger.d("LOADING", "Story is Loading true registerStory")
            registerError.value = false

            storyRegisterStartTime = System.currentTimeMillis()

            when (val result = storyRepositoryUseCase.registerStoryHLS(entityId)) {
                is Result.Success -> {
//                    getSuggestedStories(storyModel.entityId.toInt())
//                    sendStoryRegisterDurationEvent()
//                    storyIsLoading.value = false
                    Log.d("HLS", result.data.toString())


                    result.data.let {  hlsItem->
                        if (TextUtils.isEmpty(hlsItem.m3U8Link)) {
//                            erroÆrEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
                            return@launch
                        }
                        hlsLinkLiveData.value = hlsItem.m3U8Link
                    }
                }

                is Result.Error -> {
//                    storyIsLoading.value = false
//                    registerStoryErrorEvent()

                    Log.d("HLS", result.error.toString())

//                    when (result.error) {
//                        Error.NotFound -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
//                        }
//
//                        Error.AccessDenied -> {
//                        }
//
//                        Error.Internet -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
//                            registerError.value = true
//                        }
//
//                        else -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
//                            registerError.value = true
//                        }
//                    }
                }
            }

//            when (val result = storyRepositoryUseCase.registerStory(entityId)) {
//                is Result.Success -> {
//                    getSuggestedStories(storyModel.entityId.toInt())
//                    sendStoryRegisterDurationEvent()
//                    storyIsLoading.value = false
//
//                    result.data.let { streamItem ->
//                        if (TextUtils.isEmpty(streamItem.link)) {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
//                            return@launch
//                        }
//                        downloadLinkLiveData.value = streamItem.link
//                        downloadSizeLiveData.value = streamItem.size
//                    }
//                }
//
//                is Result.Error -> {
//                    storyIsLoading.value = false
//                    registerStoryErrorEvent()
//
//                    when (result.error) {
//                        Error.NotFound -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error_not_found))
//                        }
//
//                        Error.AccessDenied -> {
//                        }
//
//                        Error.Internet -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_source_error))
//                            registerError.value = true
//                        }
//
//                        else -> {
//                            errorEvent.postValue(ErrorEvent(textRes = R.string.story_play_unknown_error))
//                            registerError.value = true
//                        }
//                    }
//                }
//            }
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

    fun calculateNextSlideTime(playerCurrentTime: Int) {

        sliderItemsStartTimes?.let {
            if (sliderItemsStartTimes!!.size > 1) {
                sliderItemsStartTimes!!.asReversed().forEachIndexed { index, time ->
                    if (playerCurrentTime >= time) {

                        //last page
                        if (index == 0) {
                            nextSlideTime = Int.MAX_VALUE
                            nextCalculatedPageNumber = 0
                            currentCalculatedPageNumber = sliderItemsStartTimes!!.size - 1

                            Log.d(
                                "SLIDERR",
                                "current: $currentCalculatedPageNumber  next: $nextCalculatedPageNumber  current : $playerCurrentTime next : $nextSlideTime"
                            )
                            return

                        } else {
                            nextSlideTime =
                                sliderItemsStartTimes!![sliderItemsStartTimes!!.size - index]
                            nextCalculatedPageNumber = sliderItemsStartTimes!!.size - index
                            currentCalculatedPageNumber = nextCalculatedPageNumber - 1
                            Log.d(
                                "SLIDERR",
                                "current: $currentCalculatedPageNumber  next: $nextCalculatedPageNumber  next Time: $nextSlideTime"
                            )
                            return
                        }
                    }
                }
            }
        }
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

    fun sendShowStoryInfoEvent() {
        eventManager.showStoryInfo()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}