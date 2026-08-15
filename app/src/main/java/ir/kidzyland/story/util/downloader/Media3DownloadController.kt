package ir.kidzyland.story.util.downloader

import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.offline.DefaultDownloadIndex
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadCursor
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.download.DownloadUseCase
import ir.kidzyland.domain.usecases.story.SendStoryDownloadedUseCase
import ir.kidzyland.story.model.story.StoryUiModel
import ir.kidzyland.story.model.story.toStoryModel
import ir.kidzyland.story.notification.NotificationManager
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val STOP_REASON_USER_PAUSED = 1
private const val FORBIDDEN_CODE = 403
private const val MAX_ERROR_RETRY = 1
private const val PROGRESS_POLL_INTERVAL_MS = 1000L

@UnstableApi
@Singleton
class Media3DownloadController
@Inject
constructor(
    @param:ApplicationContext private val context: Context,
    private val downloadManager: DownloadManager,
    private val downloadIndex: DefaultDownloadIndex,
    private val downloadUseCase: DownloadUseCase,
    private val sendStoryDownloadedUseCase: SendStoryDownloadedUseCase,
    private val notificationManager: NotificationManager,
    private val sendEventUseCase: ISendEventUseCase,
) : DownloadController, DownloadManager.Listener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _downloads = MutableStateFlow<List<Download>>(emptyList())
    override val downloads: StateFlow<List<Download>> = _downloads.asStateFlow()

    private val _downloadUpdates = MutableSharedFlow<Download>(extraBufferCapacity = 64)
    override val downloadUpdates: Flow<Download> = _downloadUpdates.asSharedFlow()

    private var progressPollingJob: Job? = null
    private val notificationHelper =
        DownloadNotificationHelper(context = context, notificationManager = notificationManager)

    private val errorRetryCounter = Collections.synchronizedMap(mutableMapOf<String, Int>())

    init {
        downloadManager.addListener(this)
        scope.launch { refreshDownloads() }
        updateProgressPolling()
    }

    override suspend fun refreshDownloads() {
        _downloads.value = withContext(Dispatchers.IO) { readAllDownloads() }
    }

    override suspend fun loadDownloads(): List<Download> {
        return withContext(Dispatchers.IO) { readAllDownloads() }
    }

    override suspend fun startDownload(storyModel: StoryUiModel): Boolean {
        val audioHash = storyModel.audioFile
        if (audioHash.isNullOrBlank()) {
            notificationHelper.showErrorNotification()
            return false
        }

        return when (downloadUseCase(storyModel.entityId)) {
            is Result.Success<*> -> {
                enqueueDownload(storyModel, audioHash)
                true
            }

            is Result.Error -> {
                notificationHelper.showErrorNotification()
                false
            }

            else -> false
        }
    }

    override fun pauseDownload(entityId: Long) {
        DownloadService.sendSetStopReason(
            context,
            Media3DownloadService::class.java,
            entityId.toString(),
            STOP_REASON_USER_PAUSED,
            true,
        )
    }

    override fun resumeDownload(entityId: Long) {
        scope.launch {
            when (downloadUseCase(entityId)) {
                is Result.Success<*> -> {
                    DownloadService.sendSetStopReason(
                        context,
                        Media3DownloadService::class.java,
                        entityId.toString(),
                        Download.STOP_REASON_NONE,
                        true,
                    )
                }

                is Result.Error -> {
                    notificationHelper.showErrorNotification()
                }
            }
        }
    }

    override fun removeDownload(entityId: Long) {
        DownloadService.sendRemoveDownload(
            context,
            Media3DownloadService::class.java,
            entityId.toString(),
            true,
        )
        notificationHelper.clearNotifiedState(entityId.toString())
        errorRetryCounter.remove(entityId.toString())
    }

    override suspend fun getDownload(entityId: Long): Download? =
        withContext(Dispatchers.IO) {
            try {
                downloadIndex.getDownload(entityId.toString())
            } catch (_: Exception) {
                null
            }
        }

    override suspend fun isDownloadCompleted(entityId: Long): Boolean {
        return getDownload(entityId)?.state == Download.STATE_COMPLETED
    }

    override fun onDownloadChanged(
        downloadManager: DownloadManager,
        download: Download,
        finalException: Exception?,
    ) {
        _downloadUpdates.tryEmit(download)
        refreshDownloadsAsync()
        updateProgressPolling()

        when (download.state) {
            Download.STATE_COMPLETED -> {
                errorRetryCounter.remove(download.request.id)
                val story = download.toStoryModel()
                sendDownloadCompletedEvent(
                    contentTitle = story.persianName ?: story.englishName ?: "",
                    categoryName = story.category ?: "",
                )
                sendDownloaded(story.entityId)
                notificationHelper.notifyCompletion(download)
            }

            Download.STATE_FAILED -> {
                sendDownloadErrorEvent(finalException?.message ?: "")
                handleFailure(download, finalException)
            }

            else -> {
                notificationHelper.clearNotifiedState(download.request.id)
            }
        }
    }

    override fun onDownloadRemoved(downloadManager: DownloadManager, download: Download) {
        refreshDownloadsAsync()
        updateProgressPolling()
    }

    override fun onIdle(downloadManager: DownloadManager) {
        updateProgressPolling()
    }

    private fun refreshDownloadsAsync() {
        scope.launch { refreshDownloads() }
    }

    private fun updateProgressPolling() {
        val hasActiveDownloads =
            downloadManager.currentDownloads.any { download ->
                download.state == Download.STATE_DOWNLOADING ||
                    download.state == Download.STATE_QUEUED ||
                    download.state == Download.STATE_RESTARTING
            }

        if (hasActiveDownloads) {
            startProgressPolling()
        } else {
            stopProgressPolling()
        }
    }

    private fun startProgressPolling() {
        if (progressPollingJob?.isActive == true) return
        progressPollingJob =
            scope.launch(Dispatchers.Main) {
                while (isActive) {
                    val currentDownloads = downloadManager.currentDownloads.toList()
                    currentDownloads.forEach { _downloadUpdates.tryEmit(it) }
                    if (
                        currentDownloads.none { download ->
                            download.state == Download.STATE_DOWNLOADING ||
                                download.state == Download.STATE_QUEUED ||
                                download.state == Download.STATE_RESTARTING
                        }
                    ) {
                        break
                    }
                    delay(PROGRESS_POLL_INTERVAL_MS)
                }
            }
    }

    private fun stopProgressPolling() {
        progressPollingJob?.cancel()
        progressPollingJob = null
    }

    private fun enqueueDownload(storyModel: StoryUiModel, audioHash: String) {
        val downloadId = storyModel.entityId.toString()
        errorRetryCounter.remove(downloadId)
        notificationHelper.clearNotifiedState(downloadId)

        val downloadUrl = RuntimeConfig.env.fileBaseUrl + audioHash
        val metadata =
            DownloadMetadata(
                entityId = storyModel.entityId,
                audioHash = audioHash,
                title = storyModel.persianName,
                thumbnail = storyModel.previewImage ?: storyModel.coverImage,
                submitted = storyModel.submitted,
                rate = storyModel.rate,
                rateCount = storyModel.rateCount,
            )

        val request =
            DownloadRequest.Builder(downloadId, downloadUrl.toUri())
                .setData(metadata.toByteArray())
                .build()

        sendDownloadStartedEvent(
            contentTitle = storyModel.persianName ?: storyModel.englishName ?: "",
            categoryName = storyModel.category ?: "",
        )

        DownloadService.sendAddDownload(context, Media3DownloadService::class.java, request, true)
    }

    private fun readAllDownloads(): List<Download> {
        return try {
            val results = mutableListOf<Download>()
            var cursor: DownloadCursor? = null
            try {
                cursor = downloadIndex.getDownloads()
                while (cursor.moveToNext()) {
                    results.add(cursor.download)
                }
            } finally {
                cursor?.close()
            }
            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun handleFailure(download: Download, finalException: Exception?) {
        val responseCode =
            (finalException as? HttpDataSource.InvalidResponseCodeException)?.responseCode

        if (responseCode == FORBIDDEN_CODE) {
            val retryCount = errorRetryCounter[download.request.id] ?: 0
            if (retryCount < MAX_ERROR_RETRY) {
                errorRetryCounter[download.request.id] = retryCount + 1
                retryDownloadAfterGate(download)
                return
            }
        }

        errorRetryCounter.remove(download.request.id)
        notificationHelper.notifyError(download, finalException)
    }

    private fun retryDownloadAfterGate(download: Download) {
        val entityId = download.getEntityId()
        scope.launch {
            when (downloadUseCase(entityId)) {
                is Result.Success<*> -> {
                    DownloadService.sendAddDownload(
                        context,
                        Media3DownloadService::class.java,
                        download.request,
                        true,
                    )
                }

                is Result.Error -> {
                    notificationHelper.notifyError(download, null)
                }
            }
        }
    }

    /** event */
    private fun sendDownloadStartedEvent(contentTitle: String, categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadStart(
                contentTitle = contentTitle,
                categoryName = categoryName,
            )
        )
    }

    private fun sendDownloadCompletedEvent(contentTitle: String, categoryName: String) {
        sendEventUseCase(
            AppAnalyticsEvents.DownloadComplete(
                contentTitle = contentTitle,
                categoryName = categoryName,
            )
        )
    }

    private fun sendDownloaded(entityId: Long) {
        if (entityId <= 0L) return

        scope.launch { runCatching { sendStoryDownloadedUseCase(entityId) } }
    }

    private fun sendDownloadErrorEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.DownloadError(errorMessage))
    }
}
