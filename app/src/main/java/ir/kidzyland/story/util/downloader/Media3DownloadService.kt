@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.util.downloader

import android.app.Notification
import androidx.annotation.OptIn
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadService
import androidx.media3.exoplayer.scheduler.Scheduler
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.model.NotificationUiModel
import ir.kidzyland.story.notification.NotificationManager
import javax.inject.Inject

@AndroidEntryPoint
class Media3DownloadService :
    DownloadService(FOREGROUND_NOTIFICATION_ID, DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL) {

    companion object {
        private const val FOREGROUND_NOTIFICATION_ID = 1
    }

    @Inject lateinit var downloadManagerInstance: DownloadManager

    @Inject lateinit var downloadController: Lazy<DownloadController>

    @Inject lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        downloadController.get()
        notificationManager.createDownloadNotificationChannel()
    }

    override fun getDownloadManager(): DownloadManager = downloadManagerInstance

    override fun getScheduler(): Scheduler? = null

    override fun getForegroundNotification(
        downloads: List<Download>,
        notMetRequirements: Int,
    ): Notification {
        val targetDownload = downloads.firstOrNull { it.state == Download.STATE_DOWNLOADING }
            ?: downloads.firstOrNull { it.state == Download.STATE_QUEUED }
            ?: downloads.firstOrNull()

        val metadata = targetDownload?.getMetadata()
        val title = metadata?.title ?: getString(R.string.foreground_is_downloading)
        val percent = targetDownload?.getProgressPercent()
        val message =
            if (percent != null) {
                getString(R.string.foreground_download_downloaded_percent, percent)
            } else {
                getString(R.string.foreground_is_downloading)
            }

        return notificationManager.buildDownloadNotification(
            NotificationUiModel(
                type = NotificationType.DOWNLOAD,
                notificationId = FOREGROUND_NOTIFICATION_ID.toLong(),
                title = title,
                message = message,
                image = null,
                link = null,
            ),
            progress = percent,
            ongoing = true,
        )
    }
}
