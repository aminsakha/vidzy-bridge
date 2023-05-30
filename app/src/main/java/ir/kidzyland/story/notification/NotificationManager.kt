package ir.kidzyland.story.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.R
import ir.kidzyland.story.model.NotificationModel
import ir.kidzyland.story.model.NotificationType
import ir.kidzyland.story.view.activity.SplashActivity

object NotificationManager {

    private const val CHANNEL_NAME = "Parandeh Notification"
    private const val CHANNEL_ID = BuildConfig.APPLICATION_ID + ".Notification"
    private const val CHANNEL_DESCRIPTION = "Parandeh Notification channel"

    private const val DAILY_NOTIFICATION_ID = 1

    private val pendingIntentFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        PendingIntent.FLAG_IMMUTABLE
    else
        PendingIntent.FLAG_UPDATE_CURRENT

    private lateinit var notificationManager: NotificationManager

    private lateinit var downloadNotification: NotificationCompat.Builder

    /**
     *  init notification manager and create channel if not exists
     */
    private fun createNotificationChannel(context: Context) {
        notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = notificationManager.getNotificationChannel(CHANNEL_ID)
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
            notificationIcon = BitmapFactory.decodeResource(context.resources, R.drawable.ic_parande_square)
        }

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(smallIcon)
            .setLargeIcon(notificationIcon)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
    }

    /**
     * Show received notification from backend
     */
    fun showNotification(
        context: Context,
        notificationModel: NotificationModel,
    ) {
        createNotificationChannel(context)

        val notification = buildNotification(
            context = context,
            title = notificationModel.title,
            message = notificationModel.message,
            largeIcon = notificationModel.image,
            pendingIntent = createIntentFormNotification(context, notificationModel)
        ).build()
        notificationManager.notify(DAILY_NOTIFICATION_ID, notification)
    }

    private fun createIntentFormNotification(
        context: Context,
        notificationModel: NotificationModel
    ): PendingIntent {
        val intent = when (notificationModel.type) {
            NotificationType.LINK -> Intent(Intent.ACTION_VIEW, Uri.parse(notificationModel.link))
            NotificationType.DOWNLOAD  -> Intent()
            else -> Intent(context, SplashActivity::class.java)
        }

        return PendingIntent.getActivity(
            context,
            notificationModel.notificationId.toInt(),
            intent,
            pendingIntentFlag
        )
    }

    fun updateDownloadNotificationProgressBar(updatedValue: Int, all: Long, downloaded: Long,newTitle:String) {
        if (::notificationManager.isInitialized && ::downloadNotification.isInitialized) {
            downloadNotification.setProgress(100, updatedValue, false)
                .setOnlyAlertOnce(true)
            notificationManager.notify(DAILY_NOTIFICATION_ID, downloadNotification.build());

            val show = "${downloaded / (1024 * 1024)} / ${all / (1024 * 1024)} MB"
            downloadNotification.setContentTitle(" $show    $newTitle")
        }
    }

    fun getDownloadNotification(
        context: Context,
        notificationModel: NotificationModel
    ): NotificationCompat.Builder {
        return if (::downloadNotification.isInitialized) {
            downloadNotification
        } else {
            createNotificationChannel(context)

            downloadNotification = buildNotification(
                context = context,
                title = notificationModel.title,
                message = notificationModel.message,
                largeIcon = notificationModel.image,
                pendingIntent = createIntentFormNotification(context, notificationModel)
            )

            downloadNotification
        }
    }


    /**
     * Daily Notification create / cancel
     */
/*    fun showDailyNotification(context: Context) {
        createNotificationChannel(context)

        // create intent
        val intent = Intent(context, SplashActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            DAILY_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = buildNotification(
            context = context,
            title = context.getString(R.string.daily_notification_title),
            message = context.getString(R.string.daily_notification_message),
            pendingIntent = pendingIntent
        )
        notificationManager.notify(DAILY_NOTIFICATION_ID, builder.build())
    }

    fun cancelDailyNotification(context: Context) {
        createNotificationChannel(context)
        notificationManager.cancel(DAILY_NOTIFICATION_ID)
    }*/

}