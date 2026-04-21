package ir.vidzy.app.di

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.notification.NotificationManager.Companion.channelId
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule {

    @Singleton
    @Provides
    fun provideNotificationBuilder(
        @ApplicationContext context: Context

    ): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, channelId)
    }

    @Singleton
    @Provides
    fun provideNotificationManager(
        @ApplicationContext context: Context

    ): NotificationManagerCompat {
        return NotificationManagerCompat.from(context)
    }

    @Singleton
    @Provides
    fun provideDownloadNotificationManager(
        @ApplicationContext context: Context,
        notificationManager: NotificationManagerCompat
    ): NotificationManager {
        return NotificationManager(context, notificationManager)
    }
}