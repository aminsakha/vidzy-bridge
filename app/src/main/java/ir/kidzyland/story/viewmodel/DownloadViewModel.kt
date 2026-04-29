@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.exoplayer.offline.Download
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.model.story.toStoryModel
import ir.kidzyland.story.util.EventManager
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.view.utils.AppLog
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel
@Inject
constructor(
    private val downloadController: DownloadController,
    private val eventManager: EventManager,
    private val sendEventUseCase: ISendEventUseCase,
) : BaseViewModel() {

    val downloadStories: MutableLiveData<MutableList<StoryUiModel>> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

    val downloadingStory: MutableLiveData<Download> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !downloadStories.value.isNullOrEmpty()

    init {
        observeDownloads()
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun getDownloadStories() {
        viewModelScope.launch { downloadController.refreshDownloads() }
    }

    fun removeDownloadStory(storyModel: StoryUiModel) {
        sendDownloadRemovedEvent(
            contentTitle = storyModel.persianName ?: storyModel.englishName ?: "",
            categoryName = storyModel.category ?: ""
        )
        downloadController.removeDownload(storyModel.entityId)
    }

    fun pauseDownload(storyModel: StoryUiModel) {
        downloadController.pauseDownload(storyModel.entityId)
    }

    fun resumeDownload(storyModel: StoryUiModel) {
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
                downloads
                    .firstOrNull { it.state == Download.STATE_DOWNLOADING }
                    ?.let { downloadingStory.value = it }
            }
        }

        viewModelScope.launch {
            downloadController.downloadUpdates.collect { download ->
                downloadingStory.value = download
            }
        }
    }

    /** event */
    private fun sendDownloadRemovedEvent(contentTitle: String, categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadRemove(
                contentTitle = contentTitle,
                categoryName = categoryName
            )
        )
    }
}
