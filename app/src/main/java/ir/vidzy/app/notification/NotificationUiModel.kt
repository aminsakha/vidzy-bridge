package ir.vidzy.app.notification

import android.graphics.Bitmap

class NotificationUiModel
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
