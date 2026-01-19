package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.DownloadApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.DownloadRepository
import ir.kidzyland.data.source.DownloadDataSource
import ir.kidzyland.domain.repositories.IDownloadRepository
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase


@Module
@InstallIn(SingletonComponent::class)
abstract class BindingDownloadModule {

    @Binds
    abstract fun bindDownloadRepository(downloadRepository: DownloadRepository): IDownloadRepository
}

@Module
@InstallIn(SingletonComponent::class)
class DownloadModule {

    @Provides
    fun provideDownloadRepositoryUseCase(
        downloadRepository: DownloadRepository
    ): DownloadRepositoryUseCase =
        DownloadRepositoryUseCase(downloadRepository)

    @Provides
    fun provideDownloadDataSource(
        storyPreferences: StoryPreferences,
        downloadApiService: DownloadApiService,
        refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
    ): DownloadDataSource =
        DownloadDataSource(
            storyPreferences = storyPreferences,
            downloadApiService = downloadApiService,
            refreshUserTokenRepositoryUseCase = refreshUserTokenRepositoryUseCase,
        )
}