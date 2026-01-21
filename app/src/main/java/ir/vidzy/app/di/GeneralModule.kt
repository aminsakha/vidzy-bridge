package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.GeneralDataSource


@Module
@InstallIn(ActivityComponent::class)
class GeneralModule {

    @Provides
    fun provideGeneralDataSource(
        vidzyPreferences: VidzyPreferences,
        generalApiService: GeneralApiService
    ) = GeneralDataSource(vidzyPreferences, generalApiService)
}