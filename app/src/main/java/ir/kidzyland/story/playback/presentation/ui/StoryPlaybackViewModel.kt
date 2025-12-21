package ir.kidzyland.story.playback.presentation.ui

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
import javax.inject.Inject

@HiltViewModel
class StoryPlaybackViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val mediaPlayBackRepositoryUseCase: MediaPlayBackRepositoryUseCase,
    private var eventManager: EventManager,
) : BaseViewModel() {
    var storyId = IS_NOT_SET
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

    private var hlsLinkLoadingStartTime: Long = 0
    var hlsPlaybackStartTime: Long = 0


    fun setStoryModel(storyModel: StoryModel) {
        this.storyId = storyModel.entityId
        _storyModel.value = storyModel
        loadHlsLink(storyId)
    }

    fun loadStory() {
        viewModelScope.launch {
            startLoading()
            when (val result = storyRepositoryUseCase.getSingleStory(storyId)) {
                is Success -> {
                    stopLoading()
                    setStoryModel(result.data.toPresentation())
                }

                is Result.Error -> {
                    stopLoading()
                    handleError(result.error)
                }
            }
        }
    }


    fun loadHlsLink(storyId: Long) {
        hlsLinkLoadingStartTime = System.currentTimeMillis()
        viewModelScope.launch {
            startLoading()
            when (val result = mediaPlayBackRepositoryUseCase.registerStoryHLS(storyId)) {
                is Success -> {
                    stopLoading()
                    sendStoryRegisterDurationEvent()
                    Log.d(TAG, "m3U8Link = ${result.data}")
                    _hlsLinkState.value = result.data.m3U8Link
                }

                is Result.Error -> {
                    stopLoading()
                    eventManager.registerStoryErrorEvent(
                        storyId, storyModel.value?.persianName ?: ""
                    )
                    Log.d("HLS", result.error.toString())

                    when (result.error) {
                        Error.EmptyResult -> {
                            Log.d(
                                "NEW_TEST", "onMetadataChanged -> Metadata(REGISTER_NO_LINK_TRUE)"
                            )
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.story_play_unknown_error)
                            )
                            // TODO: Should I retry loading hlsLink?
//                        emptyHLSLinkError.value = true
                            stopLoading()
                        }

                        Error.NotFound -> {
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.story_play_source_error_not_found)
                            )
                            stopLoading()
                        }

                        Error.Internet -> {
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.story_play_unknown_error)
                            )
                            stopLoading()
                        }

                        else -> {
                            errorEvent.postValue(
                                ErrorEvent(textRes = R.string.story_play_unknown_error)
                            )
                            stopLoading()
                        }
                    }
                }
            }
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

    fun sendPlayStoryScreenTimeEvent() {
        val duration = calculateSpendTime(hlsPlaybackStartTime)
        eventManager.playStoryScreenTimeEvent(
            storyModel.value?.entityId ?: 0, storyModel.value?.persianName ?: "", duration.toLong()
        )
        resetHlsPlaybackStartTime()
    }

    fun resetHlsPlaybackStartTime() {
        hlsPlaybackStartTime = System.currentTimeMillis()
    }

    fun storyIdNotSet(): Boolean = storyId == IS_NOT_SET


    companion object {
        private const val TAG = "StoryPlaybackViewModel"
        private const val IS_NOT_SET = -1L
    }
}
