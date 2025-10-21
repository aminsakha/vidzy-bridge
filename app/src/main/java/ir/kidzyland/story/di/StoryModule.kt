package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.StoryRepository
import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.usecases.DownloadRepositoryUseCase
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase


@Module
@InstallIn(SingletonComponent::class)
abstract class BindingStoryModule {

    @Binds
    abstract fun bindStoryRepository(storyRepository: StoryRepository): IStoryRepository
}

@Module
@InstallIn(SingletonComponent::class)
class StoryModule {

    @Provides
    fun provideStoryRepositoryUseCase(
        storyRepository: StoryRepository
    ): StoryRepositoryUseCase =
        StoryRepositoryUseCase(storyRepository)

    @Provides
    fun provideStoryDataSource(
        storyPreferences: StoryPreferences,
        remoteStoryDataSource: RemoteStoryDataSource
    ): StoryDataSource =
        StoryDataSource(storyPreferences, remoteStoryDataSource)

    @Provides
    fun provideRemoteStoryDataSource(
        storyApiService: StoryApiService,
        tagTreeApiService: TagTreeApiService,
        bannerApiService: BannerApiService,
        downloadRepositoryUseCase: DownloadRepositoryUseCase

    ): RemoteStoryDataSource =
        RemoteStoryDataSource(
            storyApiService,
            tagTreeApiService,
            bannerApiService,
            downloadRepositoryUseCase
        )
}