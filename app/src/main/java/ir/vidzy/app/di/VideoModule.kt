package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.FavouriteRepository
import ir.vidzy.data.repository.VideoRepository
import ir.vidzy.data.source.FavouriteDataSource
import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.data.source.cache.CachedVideoDataSource
import ir.vidzy.data.source.remote.RemoteVideoDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.repository.IVideoRepository
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase


@Module
@InstallIn(ActivityComponent::class)
abstract class BindingVideoModule {

    @Binds
    abstract fun bindVideoRepository(videoRepository: VideoRepository): IVideoRepository

}

@Module
@InstallIn(ActivityComponent::class)
class VideoModule {

    @Provides
    fun provideVideoRepositoryUseCase(videoRepository: VideoRepository) =
        VideoRepositoryUseCase(videoRepository)

    @Provides
    fun providesCacheVideoDataSource(cacher: Cacher) = CachedVideoDataSource(cacher)

    @Provides
    fun providesRemoteVideoDataSource(
        videoApiService: VideoApiService,
        authApiService: AuthApiService,
        cachedVideoDataSource: CachedVideoDataSource
    ) = RemoteVideoDataSource(videoApiService, authApiService, cachedVideoDataSource)

    @Provides
    fun providesVideoDataSource(
        remoteVideoDataSource: RemoteVideoDataSource,
        cachedVideoDataSource: CachedVideoDataSource,
        vidzyPreferences: VidzyPreferences
    ) = VideoDataSource(remoteVideoDataSource, cachedVideoDataSource, vidzyPreferences)



    @Provides
    fun provideFavouriteRepositoryUseCase(favouriteRepository: FavouriteRepository) =
        FavouriteRepositoryUseCase(favouriteRepository)


    @Provides
    fun providesFavouriteDataSource(
        videoApiService: VideoApiService,
        favDAO: FavDAO,
        vidzyPreferences: VidzyPreferences
    ) = FavouriteDataSource(videoApiService, favDAO, vidzyPreferences)

}