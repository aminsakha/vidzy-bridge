package ir.kidzyland.story.playback.ui.activity

import android.content.Context
import androidx.lifecycle.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.Result.Success
import ir.kidzyland.domain.usecases.story.GetHLSUrlUsecase
import ir.kidzyland.domain.usecases.story.GetSlidingSecondsUsecase
import ir.kidzyland.domain.usecases.story.GetStoryUsecase
import ir.kidzyland.domain.usecases.story.GetSuggestedStoriesUsecase
import ir.kidzyland.domain.usecases.story.RateStoryUsecase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.util.calculateSpendTime
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

@HiltViewModel
class StoryPlaybackViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getHLSUrlUsecase: GetHLSUrlUsecase,
    private val getStoryUsecase: GetStoryUsecase,
    private val getSuggestedStoriesUsecase: GetSuggestedStoriesUsecase,
    private val getSlidingSecondsUsecase: GetSlidingSecondsUsecase,
    private val rateStoryUsecase: RateStoryUsecase,
    private val downloadController: DownloadController,
    private var eventManager: EventManager,
) : BaseViewModel() {
    var storyEntityId = NOT_SET
        set(value) {
            field = value
            if (storyModel.value == null) {
                loadStory()
            }
        }
    private val _storyModel = MutableLiveData<StoryUiModel>()
    val storyModel: LiveData<StoryUiModel> = _storyModel

    private val _hlsLinkState = MutableStateFlow("")
    val hlsLinkState: StateFlow<String> = _hlsLinkState

    private val _audioFilePath = MutableStateFlow("")
    val audioFilePath: StateFlow<String> = _audioFilePath

    private val _storySuggestions: MutableList<StoryUiModel> = mutableListOf()
    val storySuggestions: List<StoryUiModel> = _storySuggestions

    private val _playbackState: MutableLiveData<StoryPlaybackState> =
        MutableLiveData(StoryPlaybackState.Idle)
    val playbackState: LiveData<StoryPlaybackState> = _playbackState

    private val _sliderNewPosition = MutableLiveData<Int>()
    val sliderNewPosition: LiveData<Int> = _sliderNewPosition

    private val _showRetry: MutableLiveData<Boolean> = MutableLiveData(false)
    val showRetry: LiveData<Boolean> = _showRetry

    private val userSlidingPeriod = getSlidingSecondsUsecase() * 1_000L
    private var sliderLastPositionChangeTime = NOT_SET

    private val _showRatingDialog = MutableLiveData<Boolean>(false)
    val showRatingDialog: LiveData<Boolean> = _showRatingDialog

    private var hlsLinkLoadingStartTime: Long = 0
    private var isPlaybackFromDownloadedContent: Boolean = false

    private var rateDialogHasBeenShown = false

    fun setStoryModel(storyModel: StoryUiModel) {
        _storyModel.value = storyModel
        this.storyEntityId = storyModel.entityId
        loadRequiredData(storyModel)
    }

    private fun loadRequiredData(storyModel: StoryUiModel) =
        viewModelScope.launch {
            val isDownloaded = downloadController.isDownloadCompleted(storyModel.entityId)
            if (isDownloaded) {
                isPlaybackFromDownloadedContent = true
                val audioHash = storyModel.audioFile
                if (!audioHash.isNullOrBlank()) {
                    _audioFilePath.value = RuntimeConfig.env.fileBaseUrl + audioHash
                    loadStorySuggestions()
                    return@launch
                }
            }
            isPlaybackFromDownloadedContent = false
            loadHlsLink(storyEntityId)
        }

    fun changePlaybackState(state: StoryPlaybackState) {
        _playbackState.value = state
    }

    fun loadStory() {
        viewModelScope.launch {
            getStoryUsecase(storyEntityId).loadResult(
                onSuccess = {
                    setStoryModel(it.data.toPresentation())
                },
                handleRetry = {
                    _showRetry.value = it
                }
            )
        }
    }


    suspend fun loadHlsLink(storyId: Long) {
        hlsLinkLoadingStartTime = System.currentTimeMillis()
        getHLSUrlUsecase(storyId).loadResult(
            onSuccess = {
                sendStoryRegisterDurationEvent()
                _hlsLinkState.value = it.data.m3U8Link
                loadStorySuggestions()
            },
            isErrorHandled = {
                eventManager.registerStoryErrorEvent(
                    entityId = storyId,
                    title = storyModel.value?.persianName ?: "",
                )
                when (it.error) {
                    Error.EmptyResult -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_unknown_error)
                        )
                        true
                    }

                    Error.NotFound -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                        )
                        true
                    }

                    else -> false
                }

            },
            handleRetry = {
                _showRetry.value = it
            },
        )
    }

    fun loadStorySuggestions() = viewModelScope.launch {
        _storySuggestions.clear()
        when (val result = getSuggestedStoriesUsecase(storyEntityId)) {
            is Success -> {
                if (result.data.isNotEmpty()) {
                    _storySuggestions.addAll(result.data.map { it.toPresentation() })
                }
            }

            is Result.Error -> {
                if (isPlaybackFromDownloadedContent && result.error is Error.Internet) {
                    return
                }
                handleError(result.error)
            }
        }
    }

    fun checkSliderNewPosition(
        currentSliderPosition: Int,
        mediaDuration: Long,
        currentPlayerPosition: Long,
    ) {
        val lastSliderChangePeriod = System.currentTimeMillis() - sliderLastPositionChangeTime

        val sliderSize = storyModel.value?.imagesGallery?.size ?: 1
        val mediaPartsDuration = mediaDuration / sliderSize

        val mediaSlidingPeriod = mediaPartsDuration.minus(
            5.seconds.toLong(DurationUnit.SECONDS)
        )
        val bool = lastSliderChangePeriod < userSlidingPeriod
        if (bool && lastSliderChangePeriod <= mediaSlidingPeriod) {
            return
        }

        val newSliderPosition = (currentPlayerPosition / mediaPartsDuration).toInt()
        if (currentSliderPosition != newSliderPosition && newSliderPosition <= sliderSize && newSliderPosition >= 0) {
            _sliderNewPosition.value = newSliderPosition
        }

    }

    private fun sendStoryRegisterDurationEvent() {
        if (hlsLinkLoadingStartTime != 0L) {
            val duration = calculateSpendTime(hlsLinkLoadingStartTime)
            eventManager.storyRegisterDurationEvent(duration)
        }
    }

    private fun sendStoryPreparationDurationEvent() {
        if (hlsLinkLoadingStartTime != 0L) {
            eventManager.storyPreparationDurationEvent(
                calculateSpendTime(hlsLinkLoadingStartTime)
            )
            hlsLinkLoadingStartTime = 0L
        }
    }

    fun isStoryIdNotSet(): Boolean = storyEntityId == NOT_SET

    fun hasStorySentence(): Boolean {
        return storyModel.value?.text.isNullOrEmpty().not()
    }

    fun hasStoryInfo(): Boolean {

        val infoList = storyModel.value?.let { storyModel ->
            arrayListOf(
                storyModel.author,
                storyModel.editor,
                storyModel.translator,
                storyModel.illustrator,
                storyModel.soundDesigner,
                storyModel.aboutStory
            )
        } ?: emptyList()

        for (info in infoList)
            if (!info.isNullOrEmpty())
                return true

        return false
    }

    fun sliderPageChanged() {
        sliderLastPositionChangeTime = System.currentTimeMillis()

    }

    fun showSuggestionsIfAvailable() {
        if (storySuggestions.isNotEmpty()) {
            changePlaybackState(StoryPlaybackState.Suggestions)
        }
    }

    fun getStorySentence(): String {
        return storyModel.value?.text ?: ""
    }

    fun getStoryInfo(context: Context): String {
        return storyModel.value?.getStoryInfo(context) ?: ""
    }

    fun checkToShowRatingDialog(
        mediaDuration: Long,
        currentPlayerPosition: Long,
    ) {
        storyModel.value?.let { story ->
            val isNotDownloaded = story.isStoryDownloaded().not()
            val isNotRated = story.isRated.not()
            val isNearEnd = currentPlayerPosition > (mediaDuration - 15_000)
            val isShowing = showRatingDialog.value == false
            if (rateDialogHasBeenShown.not() && isNotDownloaded && isNotRated && isNearEnd && isShowing) {
                _showRatingDialog.value = true
                rateDialogHasBeenShown = true
            }
        }
    }

    fun rateStory(rate: Int) {
        storyModel.value?.postId?.toInt()?.let { postId ->
            viewModelScope.launch {
                rateStoryUsecase(postId = postId, rate).loadResult {
                    // ignore
                }
                sendRateStoryEvent()
                ratingDialogDismissed()
            }
        }
    }

    fun sendRateStoryEvent() {
        val title = storyModel.value?.persianName ?: ""
        eventManager.rateStoryEvent(title)
    }

    fun ratingDialogDismissed() {
        _showRatingDialog.value = false
    }

    companion object {
        private const val TAG = "StoryPlaybackViewModel"
        private const val NOT_SET = -1L
    }
}
