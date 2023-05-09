package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.MusicManager
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val storyRepositoryUseCase: StoryRepositoryUseCase,
    private val eventManager: EventManager
) : BaseViewModel() {

    private val stories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val storiesUpdated: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    private var storiesPageNum = 1
    val isMute: MutableLiveData<Boolean> = MutableLiveData()

     val downloadListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !storiesUpdated.value.isNullOrEmpty()


    init {
        isMute.value = MusicManager.getInstance().isMute
        resetData()
    }

    fun resetData() {
        stories.value = arrayListOf()
        storiesUpdated.value = arrayListOf()
        storiesPageNum = 1

        getDownloadList()
    }

    private fun getDownloadList() {
        if (isLoading())
            return

        downloadListEmptyStateCause.postValue(EmptyStateCause.None)
        startLoading()
        viewModelScope.launch {
            when (val response = storyRepositoryUseCase.getAllDownloadedStories()
                .also { stopLoading() }) {
                is Result.Success -> {
                    if (response.data.isNullOrEmpty()) {
                        downloadListEmptyStateCause.postValue(EmptyStateCause.Data)
                    } else {
                        val result = response.data.map { it.toPresentation() }
                        stories.value?.addAll(result)
                        storiesUpdated.value = result.toMutableList()
                    }
                }
                is Result.Error -> {
                    when (response.error) {
                        is Error.Internet -> downloadListEmptyStateCause.postValue(EmptyStateCause.Internet)
                        is Error.Unknown -> downloadListEmptyStateCause.postValue(EmptyStateCause.Server)
                        is Error.NotFound -> downloadListEmptyStateCause.postValue(EmptyStateCause.Data)
                        else -> handleError(response.error)
                    }
                }
            }
        }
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

    suspend fun deleteDownloadedStory(story: StoryModel): Boolean {
        if (storyRepositoryUseCase.deleteDownloadedStory(story.toDomain())) {
            resetData()
            return true
        }
        return false
    }
}