package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.CrashApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.repository.CrashRepository
import ir.vidzy.data.source.CrashDataSource
import ir.vidzy.domain.repository.ICrashRepository
import ir.vidzy.domain.usecase.CrashRepositoryUseCase
import javax.inject.Singleton

@Module
@InstallIn(ViewModelComponent::class)
abstract class CrashBindingModule {

    @Binds
    abstract fun bindCrashRepository(crashRepository: CrashRepository): ICrashRepository

}

@Module
@InstallIn(ActivityComponent::class)
class CrashModule {
    @Provides
    fun provideCrashUseCases(
        crashRepository: CrashRepository
    ): CrashRepositoryUseCase =
        CrashRepositoryUseCase(crashRepository)

    @Provides
    fun provideCrashDataSource(
        crashApiService: CrashApiService,
        userDAO: UserDAO
    ): CrashDataSource =
        CrashDataSource(crashApiService, userDAO)
}