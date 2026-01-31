package ir.kidzyland.story.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationUiModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.view.activity.DownloadActivity
import ir.kidzyland.story.view.activity.SplashActivity
import javax.inject.Inject
import kotlin.random.Random

class NotificationManager @Inject constructor(
    private val context: Context,
    private val notificationCompatBuilder: NotificationCompat.Builder,
    private val notificationManagerCompat: NotificationManagerCompat
) {

    companion object {
        const val CHANNEL_NAME = "Parandeh Notification"
        const val CHANNEL_ID = BuildConfig.APPLICATION_ID + ".Notification"
        const val CHANNEL_DESCRIPTION = "Parandeh Notification channel"
        const val DAILY_NOTIFICATION_ID = 1
    }

    // Build a PendingIntent that can be used to launch the UI.
    //Starting from Android 12, you need to specify one of the flags FLAG_IMMUTABLE or FLAG_MUTABLE when creating a PendingIntent.
    private val pendingIntentFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        PendingIntent.FLAG_IMMUTABLE
    else
        PendingIntent.FLAG_UPDATE_CURRENT

    /**
     *  init notification manager and create channel if not exists
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManagerCompat.getNotificationChannel(CHANNEL_ID)
            // check channel already build or not
            if (channel != null)
                return

            val notificationChannel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationChannel.enableLights(true)
            notificationChannel.lightColor = Color.GREEN
            notificationChannel.enableVibration(true)
            notificationChannel.description = CHANNEL_DESCRIPTION
            notificationManagerCompat.createNotificationChannel(notificationChannel)
        }
    }

    /**
     * Build a notification with our data
     */
    fun buildNotification(
        notificationModel: NotificationUiModel,
        smallIcon: Int = R.drawable.notif_small_icon,
    ): Notification {

        createNotificationChannel()
        // create large icon for notification
        var notificationIcon = notificationModel.image
        if (notificationIcon == null) {
            notificationIcon =
                BitmapFactory.decodeResource(context.resources, R.drawable.notif_small_icon)
        }

        notificationCompatBuilder.setSmallIcon(smallIcon)
            .setColor(ContextCompat.getColor(context, R.color.button_primary_color))
            .setContentTitle(notificationModel.title)
            .setContentText(notificationModel.message)
            .priority = NotificationCompat.PRIORITY_HIGH

        return if (notificationModel.type == NotificationType.DOWNLOAD) {
            notificationCompatBuilder
                .setOnlyAlertOnce(true)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build()

        } else {
            notificationCompatBuilder
                .setLargeIcon(notificationIcon)
                .setContentIntent(createIntentFormNotificationModel(notificationModel))
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .build()
        }
    }

    /**
     * Show received notification from backend
     */
    fun showNotification(
        notificationModel: NotificationUiModel,
    ) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        notificationManagerCompat.notify(
            DAILY_NOTIFICATION_ID,
            buildNotification(notificationModel)
        )
    }

    private fun createIntentFormNotificationModel(
        notificationModel: NotificationUiModel
    ): PendingIntent {
        val intent = when (notificationModel.type) {
            NotificationType.LINK -> Intent(Intent.ACTION_VIEW, Uri.parse(notificationModel.link))
            NotificationType.DOWNLOAD -> DownloadActivity.getDownloadIntent(context)
            else -> Intent(context, SplashActivity::class.java)
        }

        return PendingIntent.getActivity(
            context,
            notificationModel.notificationId.toInt(),
            intent,
            pendingIntentFlag
        )
    }

    /**
     * notification
     */
    fun buildDownloadNotification(
        notificationModel: NotificationUiModel,
        progress: Int? = null,
        ongoing:Boolean,
    ): Notification {
        val builder = notificationCompatBuilder
            .setContentTitle(notificationModel.title)
            .setContentText(notificationModel.message)
            .setSmallIcon(R.drawable.notif_small_icon)
            .setColor(ContextCompat.getColor(context, R.color.button_primary_color))
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)
            .setOnlyAlertOnce(true)
            .setContentIntent(createIntentFormNotificationModel(notificationModel))

        progress?.let {
            builder.setProgress(100, it, false)
        }?: kotlin.run {
            builder.setProgress(0, 0, false)

        }

        return builder.build()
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

        notificationManager.notify(notificationId, notification)
    }

    fun createDownloadNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val existingChannel = notificationManagerCompat.getNotificationChannel(CHANNEL_ID)
            if (existingChannel != null) return

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Story Download",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Channel for story download notifications"
                enableLights(true)
                lightColor = Color.BLUE
                enableVibration(true)
            }

            val systemNotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            systemNotificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Build a simple loading notification for player
     */
    fun buildLoadingNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val existingChannel = notificationManagerCompat.getNotificationChannel(CHANNEL_ID)
            if (existingChannel == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    android.app.NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = CHANNEL_DESCRIPTION
                }

                val systemNotificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                systemNotificationManager.createNotificationChannel(channel)
            }
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(R.string.notification_loading_title))
            .setSmallIcon(R.drawable.notif_small_icon)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .setPriority(NotificationCompat.PRIORITY_LOW) // 👈 match channel importance
            .build()
    }

}