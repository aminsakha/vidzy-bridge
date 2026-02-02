package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.story.view.utils.AppLog
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase
import ir.kidzyland.story.mappers.toPresentation
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.downloader.DownloadController
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val profileRepositoryUseCase: ProfileRepositoryUseCase,
    private val downloadController: DownloadController,
    private val eventManager: EventManager
) : BaseViewModel() {

    private val TAG = "DownloadViewModel"

    val downloadStories: MutableLiveData<MutableList<StoryModel>> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCause> = MutableLiveData()

    val downloadingStory: MutableLiveData<androidx.media3.exoplayer.offline.Download> =
        MutableLiveData()

    fun isDownloadStoriesLoaded() = !downloadStories.value.isNullOrEmpty()

    init {
        observeDownloads()
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun getDownloadStories() {
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun removeDownloadStory(storyModel: StoryModel) {
        eventManager.deleteDownloadedStoryEvent(storyModel.entityId, storyModel.persianName ?: "")
        downloadController.removeDownload(storyModel.entityId)
    }

    fun pauseDownload(storyModel: StoryModel) {
        downloadController.pauseDownload(storyModel.entityId)
    }

    fun resumeDownload(storyModel: StoryModel) {
        downloadController.resumeDownload(storyModel.entityId)
    }


    private fun isMusicMute(): Boolean =
        profileRepositoryUseCase.isMusicMute()

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    override fun onCleared() {
        super.onCleared()
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                AppLog.d("newD =>> download list is updated ")
                downloadStories.value =
                    downloads.map { item -> item.toPresentation() }.toMutableList()
                downloads.firstOrNull { it.state == androidx.media3.exoplayer.offline.Download.STATE_DOWNLOADING }
                    ?.let { downloadingStory.value = it }
            }
        }

        viewModelScope.launch {
            downloadController.downloadUpdates.collect { download ->
                downloadingStory.value = download
            }
        }
    }

}
