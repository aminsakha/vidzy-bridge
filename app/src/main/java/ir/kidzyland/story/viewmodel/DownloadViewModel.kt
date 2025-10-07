package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.view.utils.extension.toEvent
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import toDomain
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val downloadRepositoryUseCase: DownloadRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()

    init {
        resetData()
    }

    fun resetData() {
        storiesUpdated.value = arrayListOf()
        getDownloadedStories()
    }

    private fun getDownloadedStories() {
        if (isLoading())
            return

        startLoading()

        downloadRepositoryUseCase.getAllDownloadStories().onEach { result ->
            stopLoading()

            when (result) {
                is Result.Success -> {
                    downloadListEmptyStateCause.postValue(EmptyStateCause.None)
                    storiesUpdated.value = result.data.map {
                        it.toPresentation()
                    }.toMutableList()
                }

                is Result.Error -> {
                    if (result.error is Error.EmptyResult)
                        downloadListEmptyStateCause.postValue(EmptyStateCause.Data)
                    else
                        errorEvent.value = result.error.toEvent()
                }
            }

        }.launchIn(viewModelScope)
    }

    private fun deleteDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.deleteDownloadedStoryEvent(entityId, title)
    }

    fun deleteDownloadedStory(story: StoryModel) {
        viewModelScope.launch {
            if (downloadRepositoryUseCase.deleteDownloadedStory(story.toDomain())) {
                story.persianName?.let { deleteDownloadedStoryEvent(story.entityId, it) }
                resetData()
            }
        }
    }

    private fun isMusicMute(): Boolean =
        profileRepositoryUseCase.isMusicMute()

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

}