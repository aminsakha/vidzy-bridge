package ir.kidzyland.story.playback.ui.activity

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.Result.Success
import ir.kidzyland.domain.usecases.MediaPlayBackRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.calculateSpendTime
import ir.kidzyland.story.util.messageHandler.ErrorEvent
import ir.kidzyland.story.viewmodel.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit

@HiltViewModel
class StoryPlaybackViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val mediaPlayBackRepositoryUseCase: MediaPlayBackRepositoryUseCase,
    private var eventManager: EventManager,
) : BaseViewModel() {
    var storyEntityId = NOT_SET
        set(value) {
            field = value
            if (storyModel.value == null) {
                loadStory()
            }
        }
    private val _storyModel = MutableLiveData<StoryModel>()
    val storyModel: LiveData<StoryModel> = _storyModel

    private val _hlsLinkState = MutableStateFlow("")
    val hlsLinkState: StateFlow<String> = _hlsLinkState

    private val _audioFilePath = MutableStateFlow("")
    val audioFilePath: StateFlow<String> = _audioFilePath

    private val _storySuggestions: MutableList<StoryModel> = mutableListOf()
    val storySuggestions: List<StoryModel> = _storySuggestions

    private val _playbackState: MutableLiveData<StoryPlaybackState> =
        MutableLiveData(StoryPlaybackState.Idle)
    val playbackState: LiveData<StoryPlaybackState> = _playbackState

    private val _sliderNewPosition = MutableLiveData<Int>()
    val sliderNewPosition: LiveData<Int> = _sliderNewPosition

    private val _showRetry: MutableLiveData<Boolean> = MutableLiveData(false)
    val showRetry: LiveData<Boolean> = _showRetry

    private val userSlidingPeriod = storyRepositoryUseCase.getUserChangedSliderTimerCount() * 1_000L
    private var sliderLastPositionChangeTime = NOT_SET

    private val _showRatingDialog = MutableLiveData<Boolean>(false)
    val showRatingDialog: LiveData<Boolean> = _showRatingDialog

    private var hlsLinkLoadingStartTime: Long = 0

    fun setStoryModel(storyModel: StoryModel) {
        _storyModel.value = storyModel
        this.storyEntityId = storyModel.entityId
        loadRequiredData(storyModel)
    }

    private fun loadRequiredData(storyModel: StoryModel) =
        viewModelScope.launch {
            val file =
                storyModel.audioFile?.let { audioHash -> File(context.filesDir, audioHash) }
            if (file?.exists() == true) {
                _audioFilePath.value = file.absolutePath
                loadStorySuggestions()
            } else {
                loadHlsLink(storyEntityId)
            }

        }

    fun changePlaybackState(state: StoryPlaybackState) {
        _playbackState.value = state
    }

    fun loadStory() {
        viewModelScope.launch {
            _showRetry.value = false
            startLoading()
            when (val result = storyRepositoryUseCase.getSingleStory(storyEntityId)) {
                is Success -> {
                    stopLoading()
                    setStoryModel(result.data.toPresentation())
                }

                is Result.Error -> {
                    _showRetry.value = true
                    stopLoading()
                    handleError(result.error)
                }
            }
        }
    }

    suspend fun loadHlsLink(storyId: Long) {
        hlsLinkLoadingStartTime = System.currentTimeMillis()
        _showRetry.value = false
        startLoading()
        when (val result = mediaPlayBackRepositoryUseCase.registerStoryHLS(storyId)) {
            is Success -> {
                stopLoading()
                sendStoryRegisterDurationEvent()
                _hlsLinkState.value = result.data.m3U8Link
                loadStorySuggestions()
            }

            is Result.Error -> {
                stopLoading()
                _showRetry.value = true
                eventManager.registerStoryErrorEvent(
                    storyId, storyModel.value?.persianName ?: ""
                )

                when (result.error) {
                    Error.EmptyResult -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_unknown_error)
                        )
                    }

                    Error.NotFound -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                        )
                    }

                    Error.Internet -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_unknown_error)
                        )
                    }

                    is Error.ServerError,
                    Error.NotLoggedIn -> {
                        handleError(error = result.error)
                    }

                    else -> {
                        errorEvent.postValue(
                            ErrorEvent(textRes = R.string.story_play_unknown_error)
                        )
                    }
                }
            }
        }
    }

    suspend fun loadStorySuggestions() {
        _storySuggestions.clear()
        when (val result = storyRepositoryUseCase.getSuggestedStories(storyEntityId)) {
            is Success -> {
                if (result.data.isNotEmpty()) {
                    _storySuggestions.addAll(result.data.map { it.toPresentation() })
                }
            }

            is Result.Error -> {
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
        val storyModel = storyModel.value
        var info = ""

        info += checkAndAddInfo(
            context.getString(R.string.single_activity_author_name),
            storyModel?.author
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_editor_name),
            storyModel?.editor
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_translator_name),
            storyModel?.translator
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_illustrator),
            storyModel?.illustrator
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_soundDesigner),
            storyModel?.soundDesigner
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_narrators),
            storyModel?.narrators
        )
        info += checkAndAddInfo(
            context.getString(R.string.single_activity_about_story),
            storyModel?.aboutStory
        )

        return info
    }

    private fun checkAndAddInfo(title: String, component: String?): String {
        return if (!component.isNullOrEmpty()) {
            "$title$component\n"
        } else ""
    }

    fun checkToShowRatingDialog(
        mediaDuration: Long,
        currentPlayerPosition: Long,
    ) {
        storyModel.value?.let { story ->
            val isLoggedIn = isLoggedIn()
            val isNotDownloaded = story.isStoryDownloaded().not()
            val isNotRated = story.isRated.not()
            val isNearEnd = currentPlayerPosition > (mediaDuration - 15_000)
            val isShowing = showRatingDialog.value == false
            if (isLoggedIn && isNotDownloaded && isNotRated && isNearEnd && isShowing) {
                _showRatingDialog.value = true
            }
        }
    }

    fun rateStory(rate: Int) {
        viewModelScope.launch {
            val postId = storyModel.value!!.postId?.toInt() ?: 0
            storyRepositoryUseCase.rateStory(postId = postId, rate)
            sendRateStoryEvent()
            ratingDialogDismissed()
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
