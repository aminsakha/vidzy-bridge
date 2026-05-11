package ir.vidzy.app.di

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.NotificationNavigator
import ir.vidzy.app.notification.NotificationManager
import ir.vidzy.app.notification.NotificationManager.Companion
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule {

    @Singleton
    @Provides
    fun provideNotificationBuilder(
        @ApplicationContext context: Context
    ): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, Companion.channelId(context))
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
    fun provideDownloadNotificationManager(navigator: NotificationNavigator): NotificationManager {
        return NotificationManager(navigator)
    }
}
