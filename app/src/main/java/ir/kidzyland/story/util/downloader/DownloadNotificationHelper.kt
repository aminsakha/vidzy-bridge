package ir.kidzyland.story.util.downloader

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.NotificationUiModel
import ir.kidzyland.story.notification.NotificationManager
import java.util.Collections

@UnstableApi
class DownloadNotificationHelper(
    private val context: Context,
    private val notificationManager: NotificationManager,
    private val eventManager: EventManager
) {
    private val notifiedCompleted = Collections.synchronizedSet(mutableSetOf<String>())
    private val notifiedFailed = Collections.synchronizedSet(mutableSetOf<String>())

    fun notifyCompletion(download: Download) {
        if (!notifiedCompleted.add(download.request.id)) return

        notificationManager.createDownloadNotificationChannel()
        val metadata = download.getMetadata()
        val entityId = metadata?.entityId ?: download.getEntityId()
        val title = metadata?.title.orEmpty()
        if (title.isNotBlank()) {
            eventManager.downloadStoryDoneEvent(entityId, title)
        }

        val completedNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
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

    fun notifyError(download: Download, finalException: Exception?) {
        if (!notifiedFailed.add(download.request.id)) return

        val entityId = download.getEntityId()
        val errorMessage = finalException?.message.orEmpty()
        eventManager.downloadStoryErrorEvent(entityId, errorMessage)
        showErrorNotification()
    }

    fun showErrorNotification() {
        notificationManager.createDownloadNotificationChannel()
        val errorNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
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

    fun clearNotifiedState(downloadId: String) {
        notifiedCompleted.remove(downloadId)
        notifiedFailed.remove(downloadId)
    }
}
