package ir.vidzy.downloader.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.util.NotificationNavigator
import javax.inject.Inject

class DownloadNotificationManager
@Inject
constructor(
    private val context: Context,
    private val notificationManagerCompat: NotificationManagerCompat,
    private val navigator: NotificationNavigator,
) {

    companion object {
        const val DOWNLOAD_CHANNEL_NAME = "Story Downloads"

        fun downloadChannelId(context: Context): String {
            return context.packageName + ".DownloadNotification"
        }
    }

    fun createChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val existingChannel =
                notificationManagerCompat.getNotificationChannel(downloadChannelId(context))

            if (existingChannel != null) return

            val channel =
                NotificationChannel(
                        downloadChannelId(context),
                        DOWNLOAD_CHANNEL_NAME,
                        android.app.NotificationManager.IMPORTANCE_HIGH,
                    )
                    .apply {
                        description = "Channel for story download notifications"
                        enableLights(true)
                        enableVibration(true)
                        setShowBadge(true)
                        lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    }

            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as android.app.NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun buildNotification(
        notificationModel: DownloadNotificationUiModel,
        progress: Int? = null,
        ongoing: Boolean,
    ): Notification {

        val builder =
            NotificationCompat.Builder(context, downloadChannelId(context))
                .setContentTitle(notificationModel.title)
                .setContentText(notificationModel.message)
                .setSmallIcon(R.drawable.notif_small_icon)
                .setOngoing(ongoing)
                .setAutoCancel(!ongoing)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(createIntent(notificationModel))

        progress?.let { builder.setProgress(100, it, false) } ?: builder.setProgress(0, 0, false)

        return builder.build()
    }

    fun showNotification(notificationId: Int, notification: Notification) {
        if (!notificationManagerCompat.areNotificationsEnabled()) return
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
        )
            return
        notificationManagerCompat.notify(notificationId, notification)
    }

    private fun createIntent(notificationUiModel: DownloadNotificationUiModel): PendingIntent {
        val intent = navigator.openDownloadPage(context)
        return PendingIntent.getActivity(
            context,
            notificationUiModel.notificationId.toInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
