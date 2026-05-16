package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.app.util.AppVersionProviderImpl
import ir.vidzy.downloader.util.AppVersionProvider

@Module
@InstallIn(SingletonComponent::class)
abstract class AppVersionModule {
    @Binds abstract fun bindAppVersionProvider(impl: AppVersionProviderImpl): AppVersionProvider
}
