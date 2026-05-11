package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.NotificationNavigator
import ir.vidzy.app.util.NotificationNavigatorImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationNavigatorModule {

    @Binds abstract fun bindNavigator(impl: NotificationNavigatorImpl): NotificationNavigator
}
