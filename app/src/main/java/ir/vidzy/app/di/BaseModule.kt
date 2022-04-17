package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.BaseApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.BaseRepository
import ir.vidzy.data.source.BaseDataSource
import ir.vidzy.domain.repository.IBaseRepository
import ir.vidzy.domain.usecase.BaseRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingBaseModule{

    @Binds
    abstract fun bindBaseRepository(baseRepository: BaseRepository) : IBaseRepository
}

@Module
@InstallIn(ActivityComponent::class)
class BaseModule {

    @Provides
    fun provideBaseRepositoryUseCase(baseRepository: BaseRepository) = BaseRepositoryUseCase(baseRepository)

    @Provides
    fun provideBaseDataSource(vidzyPreferences: VidzyPreferences, baseApiService: BaseApiService) = BaseDataSource(vidzyPreferences, baseApiService)
}