package ir.vidzy.app.util.downloader

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.model.NotificationUiModel
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.data.firebase.EventManager
import java.util.Collections
import kotlin.random.Random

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
        val title = metadata?.title.orEmpty()
        if (title.isNotBlank()) { eventManager.sendDownloadCompleted(title) }

        val completedNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
                type = NotificationType.DOWNLOAD,
                notificationId = Random.nextLong(),
                title = context.getString(R.string.foreground_download_completed_notification),
                message = title,
                link = null,
                image = null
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

        val errorMessage = finalException?.message.orEmpty()
        eventManager.sendDownloadError(errorMessage)
        showErrorNotification()
    }

    fun showErrorNotification() {
        notificationManager.createDownloadNotificationChannel()
        val errorNotification = notificationManager.buildDownloadNotification(
            NotificationUiModel(
                NotificationType.DOWNLOAD,
                Random.nextLong(),
                title = context.getString(R.string.foreground_download_error),
                message = "",
                link = null,
                image = null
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
