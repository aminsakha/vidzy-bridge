package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.BaseInfoRepository
import ir.kidzyland.domain.repositories.IBaseInfoRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingBaseInfoModule {
    @Binds abstract fun bindBaseRepository(baseRepository: BaseInfoRepository): IBaseInfoRepository
}
