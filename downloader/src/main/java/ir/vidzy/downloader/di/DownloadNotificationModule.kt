package ir.vidzy.downloader.di

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.NotificationNavigator
import ir.vidzy.downloader.notification.DownloadNotificationManager
import ir.vidzy.downloader.notification.DownloadNotificationManager.Companion.downloadChannelId
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DownloadNotificationModule {

    @Singleton
    @Provides
    fun provideDownloadNotificationBuilder(
        @ApplicationContext context: Context
    ): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, downloadChannelId(context))
    }

    @Singleton
    @Provides
    fun provideDownloadNotificationManager(
        @ApplicationContext context: Context,
        notificationManager: NotificationManagerCompat,
        navigator: NotificationNavigator,
    ): DownloadNotificationManager {
        return DownloadNotificationManager(context, notificationManager, navigator)
    }
}
