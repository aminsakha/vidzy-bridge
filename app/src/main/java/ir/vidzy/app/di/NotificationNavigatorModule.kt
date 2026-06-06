package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.app.util.NotificationNavigatorImpl
import ir.vidzy.downloader.util.NotificationNavigator

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationNavigatorModule {

    @Binds abstract fun bindNavigator(impl: NotificationNavigatorImpl): NotificationNavigator
}
