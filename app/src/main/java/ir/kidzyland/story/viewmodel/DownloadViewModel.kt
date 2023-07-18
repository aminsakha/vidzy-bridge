package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import toDomain
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()

    init {
        isMute.value = MusicManager.getInstance().isMute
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

        storyRepositoryUseCase.invoke().onEach { list ->
            stopLoading()
            if (list.isNotEmpty()) {
                downloadListEmptyStateCause.postValue(EmptyStateCause.None)
                storiesUpdated.value = list.map {
                    it.toPresentation()
                }.toMutableList()
            } else {
                downloadListEmptyStateCause.postValue(EmptyStateCause.Data)
            }
        }.launchIn(viewModelScope)
    }

    /**
     * toggle music mute-unMute
     */
    fun toggleMainIntro() {
        clickOnMuteUnMuteButtonEvent()
        if (isMute.value == false) {
            MusicManager.getInstance().muteMusic()
            isMute.value = true
        } else {
            MusicManager.getInstance().unMuteMusic()
            isMute.value = false
        }
    }

    private fun clickOnMuteUnMuteButtonEvent() {
        eventManager.clickOnMuteUnMuteButtonEvent()
    }

    private fun deleteDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.deleteDownloadedStoryEvent(entityId, title)
    }

    suspend fun deleteDownloadedStory(story: StoryModel): Boolean {
        if (storyRepositoryUseCase.deleteDownloadedStory(story.toDomain())) {
            MainViewModel.isDownloadTableChanged = true
            story.persianName?.let { deleteDownloadedStoryEvent(story.entityId, it) }
            resetData()
            return true
        }
        return false
    }
}