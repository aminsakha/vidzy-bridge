package ir.vidzy.downloader.notification

import android.graphics.Bitmap

class DownloadNotificationUiModel(
    val notificationId: Long,
    val userId: Long? = null,
    val title: String,
    val message: String,
    val link: String?,
    val image: Bitmap?,
    val messageId: Long? = null,
)
