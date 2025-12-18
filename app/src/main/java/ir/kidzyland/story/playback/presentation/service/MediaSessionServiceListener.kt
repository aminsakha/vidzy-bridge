package ir.kidzyland.story.playback.presentation.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSessionService
import ir.kidzyland.story.R
import java.lang.ref.WeakReference

@OptIn(UnstableApi::class) // MediaSessionService.Listener
class MediaSessionServiceListener(weakReference: WeakReference<MediaPlaybackService>) :
    MediaSessionService.Listener {

    val service = weakReference.get()

    /**
     * This method is only required to be implemented on Android 12 or above when an attempt is made
     * by a media controller to resume playback when the {@link MediaSessionService} is in the
     * background.
     */
    override fun onForegroundServiceStartNotAllowedException() {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            service?.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            // Notification permission is required but not granted
            return
        }
        service?.let {
            val notificationManagerCompat = NotificationManagerCompat.from(service)
            ensureNotificationChannel(notificationManagerCompat)
            val builder =
                NotificationCompat.Builder(service, CHANNEL_ID)

                    .setSmallIcon(R.drawable.ic_parande_home)
                    .setContentTitle("notification_content_title")
                    .setStyle(
                        NotificationCompat.BigTextStyle().bigText("notification_content_text")
                    )
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .also { builder ->
                        service.getBackStackedActivity()?.let {
                            builder.setContentIntent(
                                it
                            )
                        }
                    }
            notificationManagerCompat.notify(NOTIFICATION_ID, builder.build())
        }
    }

    private fun ensureNotificationChannel(notificationManagerCompat: NotificationManagerCompat) {

        if (
            Build.VERSION.SDK_INT < 26 ||
            notificationManagerCompat.getNotificationChannel(CHANNEL_ID) != null
        ) {
            return
        }

        val channel =
            NotificationChannel(
                CHANNEL_ID,
                service?.getString(R.string.story_notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            )
        notificationManagerCompat.createNotificationChannel(channel)
    }

    companion object {
        private const val NOTIFICATION_ID = 123
        private const val CHANNEL_ID = "story_session_notification_channel_id"
    }
}