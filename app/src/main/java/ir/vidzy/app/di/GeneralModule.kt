package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.GeneralApiService
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.GeneralDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.usecase.authentication.LogoutUseCase


@Module
@InstallIn(ActivityComponent::class)
class GeneralModule {

    @Provides
    fun provideGeneralDataSource(
        vidzyPreferences: VidzyPreferences,
        generalApiService: GeneralApiService,
        cacher: Cacher,
        updateApiService: UpdateApiService,
        logoutUseCase: LogoutUseCase
    ) = GeneralDataSource(
        vidzyPreferences,
        generalApiService,
        cacher,
        updateApiService,
        logoutUseCase
    )
}