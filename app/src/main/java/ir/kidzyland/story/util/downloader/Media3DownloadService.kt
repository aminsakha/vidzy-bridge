package ir.kidzyland.story.util.downloader

import android.app.Notification
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadService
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
        val percent = targetDownload?.getPercentDownloaded()
            ?.takeIf { it != C.PERCENTAGE_UNSET.toFloat() }
            ?.toInt()
        val message = if (percent != null && targetDownload != null) {
            val speedKbps = calculateSpeedKbps(targetDownload)
            val speedText =
                getString(R.string.foreground_download_ltr_embed) + speedKbps + getString(
                    R.string.foreground_download_kb_s
                )
            getString(R.string.foreground_download_downloaded_percent, percent, speedText)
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

    private fun calculateSpeedKbps(download: Download): Long {
        val id = download.request.id
        val now = download.updateTimeMs
        val bytesDownloaded = download.getBytesDownloaded()
        val previous = speedSamples[id]
        speedSamples[id] = SpeedSample(bytesDownloaded, now)
        if (previous == null) return 0

        val deltaTime = now - previous.timeMs
        if (deltaTime <= 0) return 0
        val deltaBytes = bytesDownloaded - previous.bytesDownloaded
        if (deltaBytes <= 0) return 0

        val bytesPerSecond = (deltaBytes * 1000) / deltaTime
        return bytesPerSecond / 1024
    }

    private data class SpeedSample(
        val bytesDownloaded: Long,
        val timeMs: Long
    )
}
