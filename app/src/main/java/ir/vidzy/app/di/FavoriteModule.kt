package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.datasource.local.FavoriteLocalDataSource
import ir.vidzy.data.datasource.remote.FavoriteRemoteDataSource
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.preferences.VidzyPreferences

@Module
@InstallIn(SingletonComponent::class)
class FavoriteModule {

    @Provides
    fun providesFavouriteRemoteDataSource(videoApiService: VideoApiService) =
        FavoriteRemoteDataSource(videoApiService)

    @Provides
    fun providesFavouriteLocalDataSource(favDAO: FavDAO, preferences: VidzyPreferences) =
        FavoriteLocalDataSource(favDAO, preferences)

}