package ir.kidzyland.story.util.downloader

import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.offline.*
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import ir.kidzyland.story.R
import ir.kidzyland.story.model.*
import ir.kidzyland.story.notification.NotificationManager
import ir.kidzyland.story.view.widget.Toaster
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.File
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

@UnstableApi
@Singleton
class Media3DownloadController @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val downloadManager: DownloadManager,
    private val downloadIndex: DefaultDownloadIndex,
    private val downloadRepositoryUseCase: DownloadRepositoryUseCase,
    private val notificationManager: NotificationManager,
    private val eventManager: EventManager,
) : DownloadController, DownloadManager.Listener {

    companion object {
        private const val STOP_REASON_USER_PAUSED = 1
        private const val FORBIDDEN_CODE = 403
        private const val MAX_ERROR_RETRY = 1
        private const val PROGRESS_POLL_INTERVAL_MS = 1000L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _downloads = MutableStateFlow<List<Download>>(emptyList())
    override val downloads: StateFlow<List<Download>> = _downloads.asStateFlow()

    private val _downloadUpdates = MutableSharedFlow<Download>(extraBufferCapacity = 64)
    override val downloadUpdates: Flow<Download> = _downloadUpdates.asSharedFlow()

    private var progressPollingJob: Job? = null

    private val errorRetryCounter = Collections.synchronizedMap(mutableMapOf<String, Int>())
    private val notifiedCompleted = Collections.synchronizedSet(mutableSetOf<String>())
    private val notifiedFailed = Collections.synchronizedSet(mutableSetOf<String>())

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

    override suspend fun startDownload(storyModel: StoryModel): Boolean {
        val audioHash = storyModel.audioFile
        if (audioHash.isNullOrBlank()) {
            showErrorNotification()
            return false
        }

        return when (downloadRepositoryUseCase.downloadRequest(storyModel.entityId)) {
            is Result.Success<*> -> {
                enqueueDownload(storyModel, audioHash)
                true
            }
            is Result.Error -> {
                showErrorNotification()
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
            true
        )
    }

    override fun resumeDownload(entityId: Long) {
        scope.launch {
            when (downloadRepositoryUseCase.downloadRequest(entityId)) {
                is Result.Success<*> -> {
                    DownloadService.sendSetStopReason(
                        context,
                        Media3DownloadService::class.java,
                        entityId.toString(),
                        Download.STOP_REASON_NONE,
                        true
                    )
                }
                is Result.Error -> {
                    showErrorNotification()
                }
            }
        }
    }

    override fun removeDownload(entityId: Long) {
        scope.launch {
            val download = getDownload(entityId)
            val audioHash = download?.getAudioHash().orEmpty()
            if (audioHash.isNotBlank()) {
                runCatching { File(context.filesDir, audioHash).delete() }
            }
        }
        DownloadService.sendRemoveDownload(
            context,
            Media3DownloadService::class.java,
            entityId.toString(),
            true
        )
        notifiedCompleted.remove(entityId.toString())
        notifiedFailed.remove(entityId.toString())
        errorRetryCounter.remove(entityId.toString())
    }

    override suspend fun getDownload(entityId: Long): Download? = withContext(Dispatchers.IO) {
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
        finalException: Exception?
    ) {
        _downloadUpdates.tryEmit(download)
        refreshDownloadsAsync()
        updateProgressPolling()

        when (download.state) {
            Download.STATE_COMPLETED -> {
                errorRetryCounter.remove(download.request.id)
                notifyCompletion(download)
            }
            Download.STATE_FAILED -> {
                handleFailure(download, finalException)
            }
            else -> {
                notifiedFailed.remove(download.request.id)
                notifiedCompleted.remove(download.request.id)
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
        val hasActiveDownloads = downloadManager.currentDownloads.any { download ->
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
        progressPollingJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val currentDownloads = downloadManager.currentDownloads.toList()
                currentDownloads.forEach { _downloadUpdates.tryEmit(it) }
                if (currentDownloads.none { download ->
                        download.state == Download.STATE_DOWNLOADING ||
                            download.state == Download.STATE_QUEUED ||
                            download.state == Download.STATE_RESTARTING
                    }) {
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

    private fun enqueueDownload(storyModel: StoryModel, audioHash: String) {
        val downloadId = storyModel.entityId.toString()
        errorRetryCounter.remove(downloadId)
        notifiedCompleted.remove(downloadId)
        notifiedFailed.remove(downloadId)

        val downloadUrl = RuntimeConfig.env.fileBaseUrl + audioHash
        val metadata = DownloadMetadata(
            entityId = storyModel.entityId,
            audioHash = audioHash,
            title = storyModel.persianName,
            thumbnail = storyModel.previewImage ?: storyModel.coverImage,
            submitted = storyModel.submitted
        )

        val request = DownloadRequest.Builder(downloadId, downloadUrl.toUri())
            .setData(metadata.toByteArray())
            .build()

        DownloadService.sendAddDownload(
            context,
            Media3DownloadService::class.java,
            request,
            true
        )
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
        notifyError(download, finalException)
    }

    private fun retryDownloadAfterGate(download: Download) {
        val entityId = download.getEntityId()
        scope.launch {
            when (downloadRepositoryUseCase.downloadRequest(entityId)) {
                is Result.Success<*> -> {
                    DownloadService.sendAddDownload(
                        context,
                        Media3DownloadService::class.java,
                        download.request,
                        true
                    )
                }
                is Result.Error -> {
                    notifyError(download, null)
                }
            }
        }
    }

    private fun notifyCompletion(download: Download) {
        if (!notifiedCompleted.add(download.request.id)) return

        notificationManager.createDownloadNotificationChannel()
        val metadata = download.getMetadata()
        val entityId = metadata?.entityId ?: download.getEntityId()
        val title = metadata?.title.orEmpty()
        if (title.isNotBlank()) {
            eventManager.downloadStoryDoneEvent(entityId, title)
        }

        val completedNotification = notificationManager.buildDownloadNotification(
            NotificationModel(
                NotificationType.DOWNLOAD,
                kotlin.random.Random.nextLong(),
                title = context.getString(R.string.download_complete),
                message = title,
                null,
                null
            ),
            ongoing = false
        )

        notificationManager.showNotificationSafely(
            context = context,
            notification = completedNotification
        )
    }

    private fun notifyError(download: Download, finalException: Exception?) {
        if (!notifiedFailed.add(download.request.id)) return

        val entityId = download.getEntityId()
        val errorMessage = finalException?.message.orEmpty()
        eventManager.downloadStoryErrorEvent(entityId, errorMessage)
        showErrorNotification()
    }

    private fun showErrorNotification() {
        Toaster.message(context, R.string.foreground_download_error)
        notificationManager.createDownloadNotificationChannel()
        val errorNotification = notificationManager.buildDownloadNotification(
            NotificationModel(
                NotificationType.DOWNLOAD,
                kotlin.random.Random.nextLong(),
                title = context.getString(R.string.foreground_download_error),
                message = "",
                null,
                null
            ),
            ongoing = false
        )
        notificationManager.showNotificationSafely(context = context, notification = errorNotification)
    }
}
