package ir.vidzy.downloader

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import ir.vidzy.downloader.notification.DownloadNotificationManager
import ir.vidzy.downloader.notification.DownloadNotificationUiModel
import ir.vidzy.downloader.notification.NotificationType
import java.util.Collections
import kotlin.random.Random

@UnstableApi
class DownloadNotificationHelper(
    private val context: Context,
    private val notificationManager: DownloadNotificationManager,
) {
    private val notifiedCompleted = Collections.synchronizedSet(mutableSetOf<String>())
    private val notifiedFailed = Collections.synchronizedSet(mutableSetOf<String>())

    fun notifyCompletion(download: Download) {
        if (!notifiedCompleted.add(download.request.id)) return

        notificationManager.createChannel()
        val metadata = download.getMetadata()
        val title = metadata?.title.orEmpty()
        val notificationId = Random.nextLong()

        val completedNotification =
            notificationManager.buildNotification(
                DownloadNotificationUiModel(
                    type = NotificationType.DOWNLOAD,
                    notificationId = notificationId,
                    title = context.getString(R.string.foreground_download_completed_notification),
                    message = title,
                    link = null,
                    image = null,
                ),
                ongoing = false,
            )

        notificationManager.showNotification(
            notification = completedNotification,
            notificationId = notificationId.toInt(),
        )
    }

    fun notifyError(download: Download) {
        if (!notifiedFailed.add(download.request.id)) return
        showErrorNotification()
    }

    fun showErrorNotification() {
        notificationManager.createChannel()
        val notificationId = Random.nextLong()
        val errorNotification =
            notificationManager.buildNotification(
                DownloadNotificationUiModel(
                    NotificationType.DOWNLOAD,
                    notificationId,
                    title = context.getString(R.string.foreground_download_error),
                    message = "",
                    link = null,
                    image = null,
                ),
                ongoing = false,
            )
        notificationManager.showNotification(
            notification = errorNotification,
            notificationId = notificationId.toInt(),
        )
    }

    fun clearNotifiedState(downloadId: String) {
        notifiedCompleted.remove(downloadId)
        notifiedFailed.remove(downloadId)
    }
}
