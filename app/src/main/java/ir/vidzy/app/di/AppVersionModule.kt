package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.AppVersionProvider
import ir.vidzy.app.util.AppVersionProviderImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class AppVersionModule {
    @Binds abstract fun bindAppVersionProvider(impl: AppVersionProviderImpl): AppVersionProvider
}
