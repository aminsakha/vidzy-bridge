package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.datasource.local.GeneralLocalDataSource
import ir.vidzy.data.datasource.remote.GeneralRemoteDataSource
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher

@Module
@InstallIn(ActivityComponent::class)
class GeneralModule {

    @Provides
    fun provideGeneralRemoteDataSource(
        generalApiService: GeneralApiService,
        updateApiService: UpdateApiService
    ) = GeneralRemoteDataSource(
        generalApiService,
        updateApiService
    )

    @Provides
    fun provideGeneralLocalDataSource(
        vidzyPreferences: VidzyPreferences,
        cacher: Cacher
    ) = GeneralLocalDataSource(
        vidzyPreferences,
        cacher
    )
}