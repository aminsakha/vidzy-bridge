package ir.vidzy.tv.coreUi.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.datasource.remote.FavoriteRemoteDataSource
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.VideoDataSource

@Module
@InstallIn(ActivityComponent::class)
class VideoModule {

    @Provides
    fun providesVideoDataSource(
        videoApiService: VideoApiService,
        vidzyPreferences: VidzyPreferences,
    ) = VideoDataSource(videoApiService, vidzyPreferences)

    @Provides
    fun providesFavouriteDataSource(
        videoApiService: VideoApiService,
        favDAO: FavDAO,
        vidzyPreferences: VidzyPreferences
    ) = FavoriteRemoteDataSource(videoApiService, favDAO, vidzyPreferences)

}

