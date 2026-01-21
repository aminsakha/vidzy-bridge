package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.UpdateRepository
import ir.vidzy.data.source.UpdateDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases
import ir.vidzy.domain.usecase.authentication.LogoutUseCase

@Module
@InstallIn(ActivityComponent::class)
class UpdateModule {

    @Provides
    fun provideUpdateRepositoryUseCase(updateRepository: UpdateRepository) =
        UpdateRepositoryUseCases(updateRepository)

    @Provides
    fun provideUpdateDataSource(
        vidzyPreferences: VidzyPreferences,
        cacher: Cacher,
        updateApiService: UpdateApiService,
        logoutUseCase: LogoutUseCase
    ) = UpdateDataSource(vidzyPreferences, cacher, updateApiService, logoutUseCase)

}