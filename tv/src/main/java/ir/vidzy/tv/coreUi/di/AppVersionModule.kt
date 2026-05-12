package ir.vidzy.tv.coreUi.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.AppVersionProvider
import ir.vidzy.tv.coreUi.util.TvAppVersionImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class AppVersionModule {
    @Binds abstract fun bindTvVersionProvider(impl: TvAppVersionImpl): AppVersionProvider
}
