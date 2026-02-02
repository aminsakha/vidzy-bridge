package ir.kidzyland.story.util.downloader

import android.app.Notification
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.*
import androidx.media3.exoplayer.scheduler.Scheduler
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.notification.NotificationManager
import javax.inject.Inject

@UnstableApi
@AndroidEntryPoint
class Media3DownloadService : DownloadService(
    FOREGROUND_NOTIFICATION_ID,
    DEFAULT_FOREGROUND_NOTIFICATION_UPDATE_INTERVAL
) {

    companion object {
        private const val FOREGROUND_NOTIFICATION_ID = 1
    }

    @Inject
    lateinit var downloadManagerInstance: DownloadManager

    @Inject
    lateinit var notificationManager: NotificationManager

    private val speedSamples = mutableMapOf<String, SpeedSample>()

    override fun onCreate() {
        super.onCreate()
        notificationManager.createDownloadNotificationChannel()
    }

    override fun getDownloadManager(): DownloadManager = downloadManagerInstance

    override fun getScheduler(): Scheduler? = null

    override fun getForegroundNotification(
        downloads: List<Download>,
        notMetRequirements: Int
    ): Notification {
        val targetDownload = downloads.firstOrNull { download ->
            download.state == Download.STATE_DOWNLOADING ||
                download.state == Download.STATE_QUEUED ||
                download.state == Download.STATE_STOPPED
        } ?: downloads.firstOrNull()

        val metadata = targetDownload?.getMetadata()
        val title = metadata?.title ?: getString(R.string.foreground_is_downloading)
        val percent = targetDownload?.percentDownloaded
            ?.takeIf { it != C.PERCENTAGE_UNSET.toFloat() }
            ?.toInt()
        val message = if (percent != null && targetDownload != null) {
            getString(R.string.foreground_download_downloaded_percent, percent)
        } else {
            getString(R.string.foreground_is_downloading)
        }

        return notificationManager.buildDownloadNotification(
            NotificationModel(
                type = NotificationType.DOWNLOAD,
                notificationId = FOREGROUND_NOTIFICATION_ID.toLong(),
                title = title,
                message = message,
                image = null,
                link = null
            ),
            progress = percent,
            ongoing = true
        )
    }

    private data class SpeedSample(
        val bytesDownloaded: Long,
        val timeMs: Long
    )
}
