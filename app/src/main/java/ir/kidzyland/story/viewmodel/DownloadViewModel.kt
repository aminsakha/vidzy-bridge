package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.models.SingleStory
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import toDomain
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val isMute: MutableLiveData<Boolean> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()

    init {
        isMute.value = isMusicMute()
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
            setMusicMute(true)
        } else {
            MusicManager.getInstance().unMuteMusic()
            setMusicMute(false)
        }
    }

    fun updateAsIsDownloadingStory(singleStory: SingleStory) {
        CoroutineScope(Dispatchers.IO).launch {
            storyRepositoryUseCase.updateAsIsDownloadingStory(singleStory)
        }
    }

    private fun clickOnMuteUnMuteButtonEvent() {
        eventManager.clickOnMuteUnMuteButtonEvent()
    }

    private fun deleteDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.deleteDownloadedStoryEvent(entityId, title)
    }
    fun pauseDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.pauseDownloadedStoryEvent(entityId, title)
    }

    fun resumeDownloadedStoryEvent(entityId: Long, title: String) {
        eventManager.resumeDownloadedStoryEvent(entityId, title)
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

    private fun setMusicMute(mute: Boolean) {
        isMute.value = mute
        profileRepositoryUseCase.setMusicMute(mute)
    }

    private fun isMusicMute(): Boolean =
        profileRepositoryUseCase.isMusicMute()

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }
}