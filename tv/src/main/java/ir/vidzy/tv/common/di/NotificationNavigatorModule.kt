package ir.vidzy.tv.common.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.downloader.util.NotificationNavigator
import ir.vidzy.tv.common.util.NotificationNavigatorImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationNavigatorModule {

    @Binds
    abstract fun bindNavigator(impl: NotificationNavigatorImpl): NotificationNavigator
}
