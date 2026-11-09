@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.util.downloader

import android.content.Context
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.usecases.download.DownloadUseCase
import ir.kidzyland.domain.usecases.story.SendStoryDownloadedUseCase
import ir.kidzyland.story.di.ApplicationScope
import ir.kidzyland.story.notification.NotificationManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class Media3DownloadController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val downloadManager: DownloadManager,
    private val downloadUseCase: DownloadUseCase,
    private val sendStoryDownloadedUseCase: SendStoryDownloadedUseCase,
    notificationManager: NotificationManager,
    private val sendEvent: ISendEventUseCase,
    @ApplicationScope private val applicationScope: CoroutineScope,
) : DownloadController, DownloadManager.Listener {
    private val entries = MutableStateFlow<kotlin.Result<List<DownloadEntry>>?>(null)
    override val downloads = entries.asStateFlow()

    private val refreshLock = Mutex()
    private val initialized = MutableStateFlow(downloadManager.isInitialized)
    private val pendingCommands = ConcurrentHashMap.newKeySet<String>()
    private val pendingRemovals = ConcurrentHashMap.newKeySet<String>()
    private val confirmations = ConcurrentHashMap<String, (Download?) -> Unit>()
    private val automaticRetries = ConcurrentHashMap<String, Job>()
    private val retried = ConcurrentHashMap.newKeySet<String>()
    private var polling: Job? = null
    private val notifications = DownloadNotificationHelper(context, notificationManager)

    init {
        downloadManager.addListener(this)
        if (initialized.value) refreshAsync()
    }

    override fun onInitialized(downloadManager: DownloadManager) {
        initialized.value = true
        refreshAsync()
    }

    override suspend fun refreshDownloads() = withContext(Dispatchers.Main.immediate) {
        initialized.first { it }
        refreshLock.withLock {
            val result = try {
                val index = downloadManager.downloadIndex
                val stored = withContext(Dispatchers.IO) {
                    index.getDownloads().use { cursor ->
                        buildList { while (cursor.moveToNext()) add(cursor.download) }
                    }
                }
                val current = downloadManager.currentDownloads.associateBy { it.request.id }
                val items = stored.map { current[it.request.id] ?: it }
                    .filter { it.state != Download.STATE_REMOVING && it.request.id !in pendingRemovals }
                    .map { it.toDomain() }
                kotlin.Result.success(items)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                kotlin.Result.failure(error)
            }
            entries.value = result
        }
    }

    override suspend fun completedRequest(entityId: Long): DownloadRequest? {
        val id = entityId.toString()
        if (id in pendingRemovals) return null
        return try {
            readDownload(id)?.takeIf { it.state == Download.STATE_COMPLETED }?.request
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun startDownload(story: Story): Result<Unit> = command(story.entityId.toString()) { id ->
        val hash = story.audioFile?.takeIf(String::isNotBlank) ?: return@command Result.Error(Error.Unknown)
        if (readDownload(id) != null) return@command Result.Error(Error.Unknown)
        val authorization = authorize(story.entityId)
        if (authorization is Result.Error) return@command authorization

        val metadata = DownloadMetadata(
            entityId = story.entityId,
            audioHash = hash,
            title = story.title,
            thumbnail = story.imageUrl,
            submitted = story.submitted,
            rate = story.rate,
            rateCount = story.rateCount,
            categoryName = story.category,
            episode = story.episode,
        )
        val request = DownloadRequest.Builder(id, (RuntimeConfig.env.fileBaseUrl + hash).toUri())
            .setData(metadata.toByteArray())
            .build()
        awaitChange(id, runningStates, send = { enqueue(request) }).also {
            if (it is Result.Success) {
                sendEvent(AppAnalyticsEvents.DownloadStart(story.title, story.category.orEmpty()))
            }
        }
    }

    override suspend fun pauseDownload(id: String): Result<Unit> = command(id) {
        val state = readDownload(id)?.state
        if (state != Download.STATE_DOWNLOADING && state != Download.STATE_QUEUED &&
            state != Download.STATE_RESTARTING
        ) return@command Result.Error(Error.Unknown)
        awaitChange(id, setOf(Download.STATE_STOPPED)) { setStopReason(id, STOP_REASON_USER_PAUSED) }
    }

    override suspend fun resumeDownload(id: String): Result<Unit> = command(id) {
        val download = readDownload(id)?.takeIf { it.state == Download.STATE_STOPPED }
            ?: return@command Result.Error(Error.Unknown)
        val authorization = authorize(download.getEntityId())
        if (authorization is Result.Error) return@command authorization

        awaitChange(id, runningStates) { setStopReason(id, Download.STOP_REASON_NONE) }
    }

    override suspend fun retryDownload(id: String): Result<Unit> = command(id) {
        automaticRetries.remove(id)?.cancel()
        val download = readDownload(id)?.takeIf { it.state == Download.STATE_FAILED }
            ?: return@command Result.Error(Error.Unknown)
        val authorization = authorize(download.getEntityId())
        if (authorization is Result.Error) return@command authorization

        retried.remove(id)
        notifications.clearNotifiedState(id)
        awaitChange(id, runningStates) { enqueue(download.request) }
    }

    override suspend fun removeDownload(id: String): Result<Unit> = command(id) {
        automaticRetries.remove(id)?.cancel()
        val download = readDownload(id) ?: return@command Result.Error(Error.Unknown)
        if (download.state == Download.STATE_REMOVING || id in pendingRemovals) {
            return@command Result.Success(Unit)
        }
        pendingRemovals.add(id)
        retried.remove(id)
        notifications.clearNotifiedState(id)
        DownloadService.sendRemoveDownload(context, Media3DownloadService::class.java, id, false)
        val metadata = download.getMetadata()
        sendEvent(AppAnalyticsEvents.DownloadRemove(metadata?.title.orEmpty(), metadata?.categoryName.orEmpty()))
        refreshDownloads()
        Result.Success(Unit)
    }

    override fun onDownloadChanged(manager: DownloadManager, download: Download, error: Exception?) {
        val id = download.request.id
        if (id in pendingRemovals || download.state == Download.STATE_REMOVING) return
        confirmations[id]?.invoke(download)
        refreshAsync()
        when (download.state) {
            Download.STATE_COMPLETED -> {
                retried.remove(id)
                val metadata = download.getMetadata()
                sendEvent(AppAnalyticsEvents.DownloadComplete(metadata?.title.orEmpty(), metadata?.categoryName.orEmpty()))
                download.getEntityId()?.let { entityId ->
                    applicationScope.launch { runCatching { sendStoryDownloadedUseCase(entityId) } }
                }
                notifications.notifyCompletion(download)
            }
            Download.STATE_FAILED -> {
                sendEvent(AppAnalyticsEvents.DownloadError(error?.message.orEmpty()))
                handleFailure(download, error)
            }
            else -> notifications.clearNotifiedState(id)
        }
    }

    override fun onDownloadRemoved(manager: DownloadManager, download: Download) {
        val id = download.request.id
        pendingRemovals.remove(id)
        confirmations[id]?.invoke(null)
        automaticRetries.remove(id)?.cancel()
        retried.remove(id)
        notifications.clearNotifiedState(id)
        refreshAsync()
    }

    private suspend fun command(
        id: String,
        execute: suspend (String) -> Result<Unit>,
    ): Result<Unit> = applicationScope.async(Dispatchers.Main.immediate) {
        if (!pendingCommands.add(id)) return@async Result.Error(Error.Unknown)
        try {
            execute(id)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            Result.Error(Error.Unknown)
        } finally {
            pendingCommands.remove(id)
        }
    }.await()

    private suspend fun authorize(entityId: Long?): Result<Unit> {
        if (entityId == null) return Result.Error(Error.Unknown)
        return when (val result = downloadUseCase(entityId)) {
            is Result.Success -> if (result.data) Result.Success(Unit) else Result.Error(Error.AccessDenied)
            is Result.Error -> result
        }
    }

    private suspend fun awaitChange(
        id: String,
        acceptedStates: Set<Int?>,
        send: () -> Unit,
    ): Result<Unit> {
        val completion = CompletableDeferred<Boolean>()
        confirmations[id] = { download ->
            val state = download?.state
            when {
                state in acceptedStates -> completion.complete(true)
                null !in acceptedStates && state in terminalStates -> completion.complete(false)
            }
        }
        try {
            send()
            val confirmed = withTimeoutOrNull(COMMAND_TIMEOUT_MS.milliseconds) { completion.await() } == true
            refreshDownloads()
            return if (confirmed) Result.Success(Unit) else Result.Error(Error.Unknown)
        } finally {
            confirmations.remove(id)
        }
    }

    private suspend fun readDownload(id: String): Download? {
        initialized.first { it }
        val index = downloadManager.downloadIndex
        return withContext(Dispatchers.IO) { index.getDownload(id) }
    }

    private fun setStopReason(id: String, reason: Int) {
        downloadManager.setStopReason(id, reason)
    }

    private fun enqueue(request: DownloadRequest) {
        DownloadService.sendAddDownload(context, Media3DownloadService::class.java, request, false)
    }

    private fun refreshAsync() {
        applicationScope.launch(Dispatchers.Main.immediate) {
            refreshDownloads()
            if (polling?.isActive == true || !hasActiveTransfer()) return@launch
            polling = applicationScope.launch(Dispatchers.Main.immediate) {
                while (hasActiveTransfer()) {
                    delay(PROGRESS_POLL_INTERVAL_MS.milliseconds)
                    refreshDownloads()
                }
            }
        }
    }

    private fun hasActiveTransfer() =
        downloadManager.currentDownloads.any { it.state == Download.STATE_DOWNLOADING }

    private fun handleFailure(download: Download, error: Exception?) {
        val id = download.request.id
        if (id in pendingRemovals) return
        val responseCode = (error as? HttpDataSource.InvalidResponseCodeException)?.responseCode
        if (responseCode != 403 || !retried.add(id)) {
            notifications.notifyError(download, error)
            return
        }
        automaticRetries[id] = applicationScope.launch(Dispatchers.Main) {
            try {
                val authorization = authorize(download.getEntityId())
                if (readDownload(id)?.state != Download.STATE_FAILED) return@launch

                if (authorization is Result.Success) enqueue(download.request)
                else notifications.notifyError(download, error)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                notifications.notifyError(download, error)
            } finally {
                automaticRetries.remove(id)
            }
        }
    }

    private companion object {
        const val STOP_REASON_USER_PAUSED = 1
        const val COMMAND_TIMEOUT_MS = 10_000L
        const val PROGRESS_POLL_INTERVAL_MS = 1_000L
        val runningStates = setOf<Int?>(
            Download.STATE_QUEUED, Download.STATE_DOWNLOADING, Download.STATE_RESTARTING, Download.STATE_COMPLETED,
        )
        val terminalStates = setOf(null, Download.STATE_COMPLETED, Download.STATE_FAILED, Download.STATE_REMOVING)
    }
}
