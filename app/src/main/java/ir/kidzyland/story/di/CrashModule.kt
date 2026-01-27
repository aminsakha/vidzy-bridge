package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.CrashApiService
import ir.kidzyland.data.repositories.CrashRepository
import ir.kidzyland.data.source.remote.CrashRemoteDataSource
import ir.kidzyland.domain.repositories.ICrashRepository
import ir.kidzyland.domain.usecases.crash.ReportCrashUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CrashBindingModule {

    @Singleton
    @Binds
    abstract fun bindCrashRepository(crashRepository: CrashRepository): ICrashRepository

}

@Module
@InstallIn(ActivityComponent::class)
class CrashModule {
    @Provides
    fun provideCrashUseCases(
        crashRepository: CrashRepository
    ): ReportCrashUseCase =
        ReportCrashUseCase(crashRepository)

    @Provides
    fun provideCrashRemoteDataSource(
        crashApiService: CrashApiService
    ): CrashRemoteDataSource =
        CrashRemoteDataSource(crashApiService = crashApiService)
}
