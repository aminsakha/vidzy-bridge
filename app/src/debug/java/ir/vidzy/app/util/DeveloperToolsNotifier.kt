package ir.vidzy.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.view.activity.DeveloperSettingsActivity

object DeveloperToolsNotifier {

    private const val CHANNEL_ID = "developer_settings_channel"
    private const val NOTIFICATION_ID = 4242

    fun show(context: Context) {
        if (!BuildConfig.DEBUG) return
        android.util.Log.d(
            "DeveloperToolsNotifier",
            "DEBUG build: attempting to show developer notification",
        )

        // Android 13+ explicit POST_NOTIFICATIONS permission check
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.util.Log.d(
                "DeveloperToolsNotifier",
                "Android 13+ detected, checking POST_NOTIFICATIONS permission",
            )
            val hasPermission =
                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                android.util.Log.w(
                    "DeveloperToolsNotifier",
                    "POST_NOTIFICATIONS permission NOT granted — notification will NOT be shown",
                )
                return
            } else {
                android.util.Log.d(
                    "DeveloperToolsNotifier",
                    "POST_NOTIFICATIONS permission GRANTED",
                )
            }
        }

        val notificationManager = NotificationManagerCompat.from(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel =
                NotificationChannel(
                        CHANNEL_ID,
                        context.getString(ir.vidzy.app.R.string.dev_settings_notification_channel),
                        NotificationManager.IMPORTANCE_LOW,
                    )
                    .apply {
                        description =
                            context.getString(
                                ir.vidzy.app.R.string.dev_settings_notification_message
                            )
                        setShowBadge(false)
                    }
            notificationManager.createNotificationChannel(channel)
            android.util.Log.d("DeveloperToolsNotifier", "Notification channel created/verified")
        }

        if (!notificationManager.areNotificationsEnabled()) {
            android.util.Log.w(
                "DeveloperToolsNotifier",
                "System notifications are DISABLED for this app — cannot show developer notification",
            )
            return
        }

        val intent =
            Intent(context, DeveloperSettingsActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val pendingIntent =
            PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(ir.vidzy.app.R.drawable.bg_skipp_icon)
                .setContentTitle(
                    context.getString(ir.vidzy.app.R.string.dev_settings_notification_title)
                )
                .setContentText(
                    context.getString(ir.vidzy.app.R.string.dev_settings_notification_message)
                )
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()

        android.util.Log.d("DeveloperToolsNotifier", "Posting developer notification now")
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun cancel(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
