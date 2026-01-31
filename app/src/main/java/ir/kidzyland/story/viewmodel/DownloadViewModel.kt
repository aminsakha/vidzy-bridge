package ir.kidzyland.story.viewmodel

import androidx.lifecycle.MutableLiveData
import com.tonyodev.fetch2.Download
import com.tonyodev.fetch2.Error
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchListener
import com.tonyodev.fetch2core.DownloadBlock
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.kidzyland.data.firebase.EventManager

import ir.kidzyland.story.model.EmptyStateCauseUiModel
import ir.kidzyland.story.model.StoryUiModel
import ir.kidzyland.story.model.toPresentation
import ir.kidzyland.story.view.utils.AppLog
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val fetch: Fetch,
    private val eventManager: EventManager
) : BaseViewModel(), FetchListener {

    private val TAG = "DownloadViewModel"

    val downloadStories: MutableLiveData<MutableList<StoryUiModel>> = MutableLiveData()
    val downloadListEmptyStateCause: MutableLiveData<EmptyStateCauseUiModel> = MutableLiveData()

    val downloadingStory: MutableLiveData<Download> = MutableLiveData()

    fun isDownloadStoriesLoaded() = !downloadStories.value.isNullOrEmpty()

    init {
        getDownloadStories()
        fetch.addListener(this)
    }

    fun getDownloadStories() {
        fetch.getDownloads { downloads ->
            AppLog.d("newD =>> download list is updated ")
            downloadStories.value = downloads.map { item -> item.toPresentation() }.toMutableList()
        }
    }

    fun removeDownloadStory(storyModel: StoryUiModel) {
        val downloadId = storyModel.downloadId ?: return
        eventManager.deleteDownloadedStoryEvent(storyModel.entityId, storyModel.persianName ?: "")
        fetch.remove(downloadId)
        fetch.delete(downloadId)
        getDownloadStories()
    }

    fun sendScreenViewEvent(activityName: String) {
        eventManager.sendScreenViewEvent(activityName)
    }

    override fun onCleared() {
        fetch.removeListener(this)
        super.onCleared()
    }

    /**
     * fetch callbacks
     */
    override fun onAdded(download: Download) {
        AppLog.d("${TAG} =>> onAdded")
    }

    override fun onQueued(download: Download, waitingOnNetwork: Boolean) {
        AppLog.d("${TAG} =>> onQueued")
    }

    override fun onWaitingNetwork(download: Download) {
        AppLog.d("${TAG} =>> onWaitingNetwork")
    }

    override fun onCompleted(download: Download) {
        AppLog.d("${TAG} =>> onCompleted")
        getDownloadStories()
    }

    override fun onError(download: Download, error: Error, throwable: Throwable?) {
        AppLog.d("${TAG} =>> onError")
    }

    override fun onDownloadBlockUpdated(
        download: Download,
        downloadBlock: DownloadBlock,
        totalBlocks: Int
    ) {
        AppLog.d("${TAG} =>> onDownloadBlockUpdated")
    }

    override fun onStarted(
        download: Download,
        downloadBlocks: List<DownloadBlock>,
        totalBlocks: Int
    ) {
        AppLog.d("${TAG} =>> onStarted")
        getDownloadStories()
    }

    override fun onProgress(
        download: Download,
        etaInMilliSeconds: Long,
        downloadedBytesPerSecond: Long
    ) {
        AppLog.d("${TAG} =>> onProgress")
        downloadingStory.value = download
    }

    override fun onPaused(download: Download) {
        AppLog.d("${TAG} =>> onPaused")
        getDownloadStories()
    }

    override fun onResumed(download: Download) {
        AppLog.d("${TAG} =>> onResumed")
    }

    override fun onCancelled(download: Download) {
        AppLog.d("${TAG} =>> onCancelled")
    }

    override fun onRemoved(download: Download) {
        AppLog.d("${TAG} =>> onRemoved")
    }

    override fun onDeleted(download: Download) {
        AppLog.d("${TAG} =>> onDeleted")
    }


}
