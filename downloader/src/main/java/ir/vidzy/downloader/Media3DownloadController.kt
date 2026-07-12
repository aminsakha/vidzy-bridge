package ir.vidzy.downloader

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
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductType
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.usecase.download.DownloadRequestUseCase
import ir.vidzy.domain.usecase.profile.GetUserProfileUseCase
import ir.vidzy.downloader.notification.DownloadNotificationManager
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
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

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
    private val downloadUseCase: DownloadRequestUseCase,
    private val notificationManager: DownloadNotificationManager,
    private val getUserProfileUseCase: GetUserProfileUseCase,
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
    private var flavor: String = ""

    private val errorRetryCounter = Collections.synchronizedMap(mutableMapOf<String, Int>())

    private var ssoId: Long = 0L

    init {
        downloadManager.addListener(this)
        getChildProfile()
        scope.launch { refreshDownloads() }
    }

    private fun getChildProfile() {
        getUserProfileUseCase()
            .onEach { result ->
                result?.let {
                    ssoId = it.ssoId
                }
                refreshDownloadsAsync()
            }.launchIn(scope)
    }

    override suspend fun refreshDownloads() {
        _downloads.value = withContext(Dispatchers.IO) { readAllDownloads() }
    }

    override suspend fun loadDownloads(): List<Download> {
        return withContext(Dispatchers.IO) { readAllDownloads() }
    }

    override suspend fun startDownload(
        videoModel: Video,
        downloadUrl: String,
        flavor: String,
    ): Boolean {
        this.flavor = flavor
        val videoHash = videoModel.videoHash
        if (videoHash.isNullOrBlank()) {
            notificationHelper.showErrorNotification()
            return false
        }

        return when (downloadUseCase(videoModel.entityId, flavor)) {
            is Result.Success<*> -> {
                enqueueDownload(
                    videoModel = videoModel,
                    videoHash = videoHash,
                    downloadUrl = downloadUrl,
                )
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
            buildDownloadId(entityId, ssoId),
            STOP_REASON_USER_PAUSED,
            true,
        )
    }

    override fun resumeDownload(entityId: Long, flavor: String) {
        this.flavor = flavor
        scope.launch {
            when (downloadUseCase(entityId, flavor)) {
                is Result.Success<*> -> {
                    DownloadService.sendSetStopReason(
                        context,
                        Media3DownloadService::class.java,
                        buildDownloadId(entityId, ssoId),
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
        val downloadId = buildDownloadId(entityId, ssoId)

        DownloadService.sendRemoveDownload(
            context,
            Media3DownloadService::class.java,
            downloadId,
            true,
        )

        notificationHelper.clearNotifiedState(downloadId)
        errorRetryCounter.remove(downloadId)
    }

    override suspend fun getDownload(entityId: Long): Download? =
        withContext(Dispatchers.IO) {
            try {
                downloadIndex.getDownload(buildDownloadId(entityId, ssoId))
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
                sendDownloadCompletedEvent(
                    DownloadMetadata.fromRequestData(download.request.data)?.title ?: "",
                    ProductType.Film.name.lowercase(),
                )
                notificationHelper.notifyCompletion(download)
            }

            Download.STATE_FAILED -> {
                sendDownloadErrorEvent(finalException?.message ?: "")
                handleFailure(download, finalException, flavor)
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

    private fun enqueueDownload(videoModel: Video, videoHash: String, downloadUrl: String) {
        val downloadId = buildDownloadId(videoModel.entityId, ssoId)
        errorRetryCounter.remove(downloadId)
        notificationHelper.clearNotifiedState(downloadId)

        val metadata =
            DownloadMetadata(
                entityId = videoModel.entityId,
                videoHash = videoHash,
                title = videoModel.name,
                thumbnail = videoModel.thumbnail,
                ssoId = ssoId,
            )

        val request =
            DownloadRequest.Builder(downloadId, downloadUrl.toUri())
                .setData(metadata.toByteArray())
                .build()

        sendDownloadStartedEvent(videoModel.name, videoModel.type.name.lowercase())

        DownloadService.sendAddDownload(context, Media3DownloadService::class.java, request, true)
    }

    private fun readAllDownloads(): List<Download> {
        return try {
            val results = mutableListOf<Download>()
            var cursor: DownloadCursor? = null

            try {
                cursor = downloadIndex.getDownloads()

                while (cursor.moveToNext()) {
                    val download = cursor.download
                    val metadata = DownloadMetadata.fromRequestData(download.request.data)

                    if (metadata == null ||
                        metadata.ssoId == 0L ||
                        metadata.ssoId == ssoId
                    ) {
                        results.add(download)
                    }
                }
            } finally {
                cursor?.close()
            }

            results
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun handleFailure(download: Download, finalException: Exception?, flavor: String) {
        val responseCode =
            (finalException as? HttpDataSource.InvalidResponseCodeException)?.responseCode

        if (responseCode == FORBIDDEN_CODE) {
            val retryCount = errorRetryCounter[download.request.id] ?: 0
            if (retryCount < MAX_ERROR_RETRY) {
                errorRetryCounter[download.request.id] = retryCount + 1
                retryDownloadAfterGate(download, flavor)
                return
            }
        }

        errorRetryCounter.remove(download.request.id)
        notificationHelper.notifyError(download)
    }

    private fun retryDownloadAfterGate(download: Download, flavor: String) {
        val entityId = download.getEntityId()
        scope.launch {
            when (downloadUseCase(entityId, flavor)) {
                is Result.Success<*> -> {
                    DownloadService.sendAddDownload(
                        context,
                        Media3DownloadService::class.java,
                        download.request,
                        true,
                    )
                }

                is Result.Error -> {
                    notificationHelper.notifyError(download)
                }
            }
        }
    }

    /** event */
    private fun sendDownloadStartedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(AppAnalyticsEvents.DownloadStart(contentTitle, contentType))
    }

    private fun sendDownloadCompletedEvent(contentTitle: String, contentType: String) {
        sendEventUseCase(AppAnalyticsEvents.DownloadComplete(contentTitle, contentType))
    }

    private fun sendDownloadErrorEvent(errorMessage: String) {
        sendEventUseCase(AppAnalyticsEvents.DownloadError(errorMessage))
    }

    private fun buildDownloadId(
        entityId: Long,
        ssoId: Long,
    ): String = "${entityId}_$ssoId"
}
