package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.repositories.BaseInfoRepository
import ir.kidzyland.data.source.BaseInfoDataSource
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import ir.kidzyland.domain.usecases.BaseInfoRepositoryUseCase


@Module
@InstallIn(ActivityRetainedComponent::class)
abstract class BindingBaseModule {

    @Binds
    abstract fun bindBaseRepository(baseRepository: BaseInfoRepository): IBaseInfoRepository
}

@Module
@InstallIn(ActivityRetainedComponent::class)
class BaseModule {

    @Provides
    fun provideBaseRepositoryUseCase(baseRepository: BaseInfoRepository) =
        BaseInfoRepositoryUseCase(baseRepository)

    @Provides
    fun provideBaseDataSource(baseApiService: BaseApiService) = BaseInfoDataSource(baseApiService)
}