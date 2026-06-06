package ir.vidzy.tv.coreUi.notification

import android.graphics.Bitmap

class NotificationModel(
    val type: NotificationType,
    val notificationId: Long,
    val userId: Long,
    val title: String,
    val message: String,
    val link: String?,
    val image: Bitmap?,
    val messageId: Long,
) {}

enum class NotificationType {
    ALERT,
    LINK,
}
