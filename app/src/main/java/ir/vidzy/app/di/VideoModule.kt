package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.datasource.remote.FavoriteRemoteDataSource
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource
import ir.vidzy.data.db.dao.FavDAO

@Module
@InstallIn(ActivityComponent::class)
class VideoModule {

    @Provides
    fun providesVideoDataSource(
        videoApiService: VideoApiService
    ) = VideoRemoteDataSource(videoApiService)

    @Provides
    fun providesFavouriteDataSource(
        videoApiService: VideoApiService,
        favDAO: FavDAO
    ) = FavoriteRemoteDataSource(videoApiService, favDAO)

}