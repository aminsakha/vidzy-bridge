package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.UpdateApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.UpdateRepository
import ir.vidzy.data.source.UpdateDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.repository.IUpdateRepository
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import ir.vidzy.domain.usecase.UpdateRepositoryUseCases


@Module
@InstallIn(ViewModelComponent::class)
abstract class UpdateBindingModule {

    @Binds
    abstract fun bindUpdateRepository(updateRepository: UpdateRepository): IUpdateRepository

}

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
        authRepositoryUseCase: AuthRepositoryUseCase
    ) = UpdateDataSource(vidzyPreferences, cacher, updateApiService, authRepositoryUseCase)

}