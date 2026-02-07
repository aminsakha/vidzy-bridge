@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.mappers.toStoryModel
import ir.kidzyland.story.model.EmptyStateCause
import ir.kidzyland.story.model.StoryModel
import ir.kidzyland.story.util.downloader.DownloadController
import kotlinx.coroutines.launch

import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.view.utils.AppLog
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val downloadController: DownloadController,
    private val eventManager: EventManager
) : BaseViewModel() {

    val downloadStories: MutableLiveData<MutableList<StoryUiModel>> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

    val downloadingStory: MutableLiveData<Download> =
        MutableLiveData()

    fun isDownloadStoriesLoaded() = !downloadStories.value.isNullOrEmpty()

    init {
        observeDownloads()
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun getDownloadStories() {
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun removeDownloadStory(storyModel: StoryUiModel) {
        eventManager.deleteDownloadedStoryEvent(storyModel.entityId, storyModel.persianName ?: "")
        downloadController.removeDownload(storyModel.entityId)
    }

    fun pauseDownload(storyModel: StoryModel) {
        downloadController.pauseDownload(storyModel.entityId)
    }

    fun resumeDownload(storyModel: StoryModel) {
        downloadController.resumeDownload(storyModel.entityId)
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    private fun observeDownloads() {
        viewModelScope.launch {
            downloadController.downloads.collect { downloads ->
                AppLog.d("newD =>> download list is updated ")
                downloadStories.value =
                    downloads.map { item -> item.toStoryModel() }.toMutableList()
                downloads.firstOrNull { it.state == Download.STATE_DOWNLOADING }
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
