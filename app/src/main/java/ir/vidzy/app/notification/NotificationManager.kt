package ir.vidzy.app.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.LightVidzyColors
import ir.kidzyland.core.ui.util.NotificationNavigator
import javax.inject.Inject
import kotlin.random.Random

class NotificationManager @Inject constructor(private val navigator: NotificationNavigator) {
    companion object {
        private const val CHANNEL_NAME = "Vidzy Notification"
        private const val CHANNEL_DESCRIPTION = "Vidzy Notification channel"

        fun channelId(context: Context): String {
            return context.packageName + ".Notification"
        }

        private const val DAILY_NOTIFICATION_ID = 1

        private lateinit var notificationManager: NotificationManager
        private lateinit var notification: NotificationCompat.Builder
    }

    /** init notification manager and create channel if not exists */
    private fun createNotificationChannel(context: Context) {
        notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(channelId(context))
            // check channel already build or not
            if (channel != null) return

            val notificationChannel =
                NotificationChannel(
                    channelId(context),
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH,
                )
            notificationChannel.enableLights(true)
            notificationChannel.lightColor =
                ContextCompat.getColor(context, LightVidzyColors.brandSecondary.toArgb())
            notificationChannel.enableVibration(true)
            notificationChannel.description = CHANNEL_DESCRIPTION
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }

    /** Build a notification with our data */
    private fun buildNotification(
        context: Context,
        title: String,
        message: String,
        smallIcon: Int = R.drawable.notif_small_icon,
        largeIcon: Bitmap? = null,
        pendingIntent: PendingIntent,
    ): NotificationCompat.Builder {

        // create large icon for notification
        var notificationIcon = largeIcon
        if (notificationIcon == null) {
            notificationIcon =
                BitmapFactory.decodeResource(context.resources, ir.vidzy.app.R.mipmap.ic_launcher)
        }

        return NotificationCompat.Builder(context, channelId(context))
            .setSmallIcon(smallIcon)
            .setColor(ContextCompat.getColor(context, LightVidzyColors.brandPrimary.toArgb()))
            .setLargeIcon(notificationIcon)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
    }

    /** Show received notification from backend */
    fun showNotification(context: Context, notificationUiModel: NotificationUiModel) {
        createNotificationChannel(context)

        notification =
            buildNotification(
                context = context,
                title = notificationUiModel.title,
                message = notificationUiModel.message,
                largeIcon = notificationUiModel.image,
                pendingIntent = createIntentFormNotification(context, notificationUiModel),
            )
        notificationManager.notify(DAILY_NOTIFICATION_ID, notification.build())
    }

    private fun createIntentFormNotification(
        context: Context,
        notificationUiModel: NotificationUiModel,
    ): PendingIntent {
        val intent =
            when (notificationUiModel.type) {
                NotificationType.LINK ->
                    Intent(Intent.ACTION_VIEW, Uri.parse(notificationUiModel.link))
                NotificationType.DOWNLOAD ->
                    navigator.openDownloadPage(
                        context
                    ) // MainActivity.createDownloadPageIntent(context)
                else ->
                    navigator.openSplashPage(context) // Intent(context, SplashActivity::class.java)
            }

        return PendingIntent.getActivity(
            context,
            notificationUiModel.notificationId.toInt(),
            intent,
            pendingIntentFlag,
        )
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showNotificationSafely(
        context: Context,
        notificationId: Int = Random.nextInt(),
        notification: Notification,
    ) {
        val notificationManager = NotificationManagerCompat.from(context)

        if (!notificationManager.areNotificationsEnabled()) return

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
        )
            return

        Log.d("DOWNLOAD_MANAGER", "notif completin inside safely ${notificationId}")
        notificationManager.notify(notificationId, notification)
    }

    /** Daily Notification create / cancel */
    private val pendingIntentFlag =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
}
