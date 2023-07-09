package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.db.dao.DownloadStoryDAO
import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.StoryRepository
import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.data.util.FileUtil
import ir.kidzyland.domain.repositories.IStoryRepository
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
        remoteStoryDataSource: RemoteStoryDataSource,
        cachedStoryDataSource: CachedStoryDataSource
    ): StoryDataSource =
        StoryDataSource(storyPreferences, remoteStoryDataSource, cachedStoryDataSource)

    @Provides
    fun provideRemoteStoryDataSource(
        storyApiService: StoryApiService,
        tagTreeApiService: TagTreeApiService,
        bannerApiService: BannerApiService,
        authApiService: AuthApiService,
        storyPreferences: StoryPreferences,
        cacher: Cacher,
        cachedStoryDataSource: CachedStoryDataSource

    ): RemoteStoryDataSource =
        RemoteStoryDataSource(
            storyApiService,
            tagTreeApiService,
            bannerApiService,
            authApiService,
            storyPreferences,
            cacher,
            cachedStoryDataSource
        )

    @Provides
    fun provideCachedStoryDataSource(
        cacher: Cacher,
        storyDAO: StoryDAO,
        downloadedStoryDao: DownloadStoryDAO,
        fileUtil: FileUtil
    ): CachedStoryDataSource =
        CachedStoryDataSource(cacher, storyDAO, downloadedStoryDao, fileUtil)
}