package ir.vidzy.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.model.NotificationModel
import ir.vidzy.app.model.NotificationType
import ir.vidzy.app.view.activity.DownloadVideoFragment
import ir.vidzy.app.view.activity.MainActivity
import ir.vidzy.app.view.activity.SplashActivity
import ir.vidzy.app.viewmodel.MainViewModel

object NotificationManager {

    private const val CHANNEL_NAME = "Vidzy Notification"
    private const val CHANNEL_DESCRIPTION = "Vidzy Notification channel"
    private val channelId: String
        get() = BuildConfig.APPLICATION_ID + ".Notification"

    private const val DAILY_NOTIFICATION_ID = 1
    private const val DOWNLOAD_STATUS_NOTIFICATION_ID = 20

    private lateinit var notificationManager: NotificationManager
    private lateinit var notification: NotificationCompat.Builder

    private lateinit var downloadNotification: NotificationCompat.Builder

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
        notificationModel: NotificationModel,
    ) {
        createNotificationChannel(context)

        notification = buildNotification(
            context = context,
            title = notificationModel.title,
            message = notificationModel.message,
            largeIcon = notificationModel.image,
            pendingIntent = createIntentFormNotification(context, notificationModel)
        )



        notificationManager.notify(DAILY_NOTIFICATION_ID, notification.build())
    }

    fun showDownloadStatusNotification(
        context: Context,
        notificationModel: NotificationModel,
    ) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java)
        intent.putExtra(MainActivity.PAGE_STATE_KEY, MainViewModel.MainPageState.DOWNLOAD)
        val pendingIntentFlag =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_IMMUTABLE
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        val pendingIntent =
            PendingIntent.getActivity(context, 0, intent, pendingIntentFlag)

        notification = buildNotification(
            context = context,
            title = notificationModel.title,
            message = notificationModel.message,
            largeIcon = notificationModel.image,
            pendingIntent = pendingIntent
        )



        notificationManager.notify(DOWNLOAD_STATUS_NOTIFICATION_ID, notification.build())
    }

    fun cancelNotification() {
        notificationManager.cancel(DAILY_NOTIFICATION_ID)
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

    fun updateDownloadNotificationProgressBar(
        updatedValue: Int,
        all: Long,
        downloaded: Long,
        newTitle: String,
        speed: String
    ) {
        if (::notificationManager.isInitialized && ::downloadNotification.isInitialized) {
            downloadNotification.setProgress(100, updatedValue, false)
                .setOnlyAlertOnce(true)
            notificationManager.notify(DAILY_NOTIFICATION_ID, downloadNotification.build());

            val show = "${downloaded / (1024 * 1024)} / ${all / (1024 * 1024)} MB  (${speed} KB/S)"
            downloadNotification.setContentTitle(" $show    $newTitle")
        }
    }

    private fun createIntentFormNotification(
        context: Context,
        notificationModel: NotificationModel
    ): PendingIntent {
        val intent = when (notificationModel.type) {
            NotificationType.LINK -> Intent(Intent.ACTION_VIEW, Uri.parse(notificationModel.link))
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
     * Daily Notification create / cancel
     */
    fun showDailyNotification(context: Context) {
        createNotificationChannel(context)

        // create intent
        val intent = Intent(context, SplashActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            DAILY_NOTIFICATION_ID,
            intent,
            pendingIntentFlag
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
    }

    private val pendingIntentFlag =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_IMMUTABLE
        else
            PendingIntent.FLAG_UPDATE_CURRENT

}
