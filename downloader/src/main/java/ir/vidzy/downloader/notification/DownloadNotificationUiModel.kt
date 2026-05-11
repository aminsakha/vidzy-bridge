package ir.vidzy.downloader.notification

import android.graphics.Bitmap

class DownloadNotificationUiModel
constructor(
    val type: NotificationType,
    val notificationId: Long,
    val userId: Long? = null,
    val title: String,
    val message: String,
    val link: String?,
    val image: Bitmap?,
    val messageId: Long? = null,
)

enum class NotificationType {
    ALERT,
    LINK,
    DOWNLOAD,
}
