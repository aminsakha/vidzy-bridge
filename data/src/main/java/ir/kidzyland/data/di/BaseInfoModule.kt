package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.BaseApiService
import ir.kidzyland.data.repositories.BaseInfoRepository
import ir.kidzyland.data.source.remote.BaseInfoRemoteDataSource
import ir.kidzyland.domain.repositories.IBaseInfoRepository


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingBaseInfoModule {

    @Binds
    abstract fun bindBaseRepository(baseRepository: BaseInfoRepository): IBaseInfoRepository
}
