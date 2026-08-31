package ir.kidzyland.story.model

import android.graphics.Bitmap

class NotificationUiModel(
    val type: NotificationType,
    val notificationId: Long,
    val title: String,
    val message: String,
    val link: String?,
    val image: Bitmap?,
)

enum class NotificationType {
    ALERT,
    LINK,
    DOWNLOAD,
}
