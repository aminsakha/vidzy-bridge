package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.FavouriteRepository
import ir.vidzy.data.repository.VideoRepository
import ir.vidzy.data.source.FavouriteDataSource
import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.domain.repository.IFavouriteRepository
import ir.vidzy.domain.repository.IVideoRepository
import ir.vidzy.domain.usecase.DownloadVideoRepositoryUseCase
import ir.vidzy.domain.usecase.FavouriteRepositoryUseCase
import ir.vidzy.domain.usecase.VideoRepositoryUseCase


@Module
@InstallIn(SingletonComponent::class)
abstract class SingleBindingVideoModule {

    @Binds
    abstract fun bindVideoRepository(videoRepository: VideoRepository): IVideoRepository
    @Binds
    abstract fun bindFavRepository(favouriteRepository: FavouriteRepository): IFavouriteRepository

}

@Module
@InstallIn(SingletonComponent::class)
class SingleVideoModule {

    @Provides
    fun provideVideoRepositoryUseCase(videoRepository: VideoRepository) =
        VideoRepositoryUseCase(videoRepository)

    @Provides
    fun providesVideoDataSource(
        videoApiService: VideoApiService,
        authApiService: AuthApiService,
        vidzyPreferences: VidzyPreferences,
    ) = VideoDataSource(videoApiService, authApiService, vidzyPreferences)



    @Provides
    fun provideFavouriteRepositoryUseCase(favouriteRepository: FavouriteRepository) =
        FavouriteRepositoryUseCase(favouriteRepository)

    @Provides
    fun provideDownloadVideoRepositoryUseCase(videoRepository: VideoRepository) =
        DownloadVideoRepositoryUseCase(videoRepository)


    @Provides
    fun providesFavouriteDataSource(
        videoApiService: VideoApiService,
        favDAO: FavDAO,
        vidzyPreferences: VidzyPreferences
    ) = FavouriteDataSource(videoApiService, favDAO, vidzyPreferences)

}