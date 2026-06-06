package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.BaseInfoRepository
import ir.kidzyland.domain.repositories.IBaseInfoRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingBaseInfoModule {
    @Binds
    @Singleton
    abstract fun bindBaseRepository(baseRepository: BaseInfoRepository): IBaseInfoRepository
}
