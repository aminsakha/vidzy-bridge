package ir.kidzyland.story.debug.developertools.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsActivity

object DeveloperToolsNotifier {
    private const val CHANNEL_ID = "developer_settings_channel"
    private const val NOTIFICATION_ID = 4242

    fun show(context: Context) {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, context.getString(R.string.dev_notification_channel),
                    NotificationManager.IMPORTANCE_LOW).apply {
                    description = context.getString(R.string.dev_notification_message)
                    setShowBadge(false)
                },
            )
        }
        val intent = Intent(context, DeveloperToolsActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_handyman)
            .setContentTitle(context.getString(R.string.dev_tools_title))
            .setContentText(context.getString(R.string.dev_notification_message))
            .setColor(ContextCompat.getColor(context, R.color.notification_accent))
            .setContentIntent(PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}
