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
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.model.NotificationUiModel
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SplashActivity
import javax.inject.Inject
import kotlin.random.Random

class NotificationManager @Inject constructor(
    private val context: Context,
    private val notificationManagerCompat: NotificationManagerCompat
) {

    companion object {
        private const val CHANNEL_NAME = "Vidzy Notification"
        private const val CHANNEL_DESCRIPTION = "Vidzy Notification channel"
        val channelId: String
            get() = BuildConfig.APPLICATION_ID + ".Notification"

        private const val DAILY_NOTIFICATION_ID = 1

        private lateinit var notificationManager: NotificationManager
        private lateinit var notification: NotificationCompat.Builder

        const val DOWNLOAD_CHANNEL_NAME = "Story Downloads"
        const val DOWNLOAD_CHANNEL_ID = BuildConfig.APPLICATION_ID + ".DownloadNotification"
    }

    /**
     *  init notification manager and create channel if not exists
     */
    private fun createNotificationChannel(context: Context) {
        notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(channelId)
            // check channel already build or not
            if (channel != null)
                return

            val notificationChannel = NotificationChannel(
                channelId,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = ContextCompat.getColor(context, R.color.color_accent)
            notificationChannel.enableVibration(true)
            notificationChannel.description = CHANNEL_DESCRIPTION
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }

    /**
     * Build a notification with our data
     */
    private fun buildNotification(
        context: Context,
        title: String,
        message: String,
        smallIcon: Int = R.mipmap.ic_notification_small,
        largeIcon: Bitmap? = null,
        pendingIntent: PendingIntent
    ): NotificationCompat.Builder {

        // create large icon for notification
        var notificationIcon = largeIcon
        if (notificationIcon == null) {
            notificationIcon = BitmapFactory.decodeResource(context.resources, R.mipmap.ic_launcher)
        }

        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(smallIcon)
            .setLargeIcon(notificationIcon)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
    }

    /**
     * Show received notification from backend
     */
    fun showNotification(
        context: Context,
        notificationUiModel: NotificationUiModel,
    ) {
        createNotificationChannel(context)

        notification = buildNotification(
            context = context,
            title = notificationUiModel.title,
            message = notificationUiModel.message,
            largeIcon = notificationUiModel.image,
            pendingIntent = createIntentFormNotification(context, notificationUiModel)
        )
        notificationManager.notify(DAILY_NOTIFICATION_ID, notification.build())
    }

    private fun createIntentFormNotification(
        context: Context,
        notificationUiModel: NotificationUiModel
    ): PendingIntent {
        val intent = when (notificationUiModel.type) {
            NotificationType.LINK -> Intent(Intent.ACTION_VIEW, Uri.parse(notificationUiModel.link))
            NotificationType.DOWNLOAD -> MainActivity.createDownloadPageIntent(context)
            else -> Intent(context, SplashActivity::class.java)
        }

        return PendingIntent.getActivity(
            context,
            notificationUiModel.notificationId.toInt(),
            intent,
            pendingIntentFlag
        )
    }

    fun buildDownloadNotification(
        notificationModel: NotificationUiModel,
        progress: Int? = null,
        ongoing:Boolean,
    ): Notification {
        val builder = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
            .setContentTitle(notificationModel.title)
            .setContentText(notificationModel.message)
            .setSmallIcon(R.mipmap.ic_notification_small)
            .setColor(ContextCompat.getColor(context, R.color.button_primary_color))
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(createIntentFormNotification(context, notificationModel))

        progress?.let {
            builder.setProgress(100, it, false)
        }?: kotlin.run {
            builder.setProgress(0, 0, false)

        }

        return builder.build()
    }

    fun createDownloadNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val existingChannel =
                notificationManagerCompat.getNotificationChannel(DOWNLOAD_CHANNEL_ID)
            if (existingChannel != null) return
            val channel = NotificationChannel(
                DOWNLOAD_CHANNEL_ID,
                DOWNLOAD_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Channel for story download notifications"
                enableLights(true)
                lightColor = Color.BLUE
                enableVibration(true)
                setShowBadge(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val systemNotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            systemNotificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotificationSafely(
        context: Context,
        notificationId: Int = Random.nextInt(),
        notification: Notification
    ) {
        val notificationManager = NotificationManagerCompat.from(context)

        if (!notificationManager.areNotificationsEnabled()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return

        Log.d("DOWNLOAD_MANAGER", "notif completin inside safely ${notificationId}")
        notificationManager.notify(notificationId, notification)
    }

    /**
     * Daily Notification create / cancel
     */
    private val pendingIntentFlag =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_IMMUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT

}
