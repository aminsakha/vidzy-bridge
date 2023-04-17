package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.BannerApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.api.TagTreeApiService
import ir.kidzyland.data.db.dao.StoryDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.StoryRepository
import ir.kidzyland.data.source.StoryDataSource
import ir.kidzyland.data.source.cache.CachedStoryDataSource
import ir.kidzyland.data.source.remote.RemoteStoryDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.usecases.StoryRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingStoryModule {

    @Binds
    abstract fun bindVideoRepository(storyRepository: StoryRepository): IStoryRepository
}


@Module
@InstallIn(ActivityComponent::class)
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
        storyDAO: StoryDAO
    ): CachedStoryDataSource =
        CachedStoryDataSource(cacher, storyDAO)
}