package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.FavoriteApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.FavouriteRepository
import ir.kidzyland.data.source.local.FavouriteLocalDataSource
import ir.kidzyland.data.source.remote.FavouriteRemoteDataSource
import ir.kidzyland.domain.repositories.IFavouriteRepository


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingFavouriteModule {
    @Binds
    abstract fun bindFavouriteRepository(favouriteRepository: FavouriteRepository): IFavouriteRepository
}


@Module
@InstallIn(ActivityComponent::class)
class FavouriteModule {


    @Provides
    fun providesFavouriteRemoteDataSource(
        storyPreferences: StoryPreferences,
        favoriteApiService: FavoriteApiService,
    ) = FavouriteRemoteDataSource(storyPreferences, favoriteApiService)

    @Provides
    fun providesFavouriteLocalDataSource(
        favDAO: FavDAO,
    ) = FavouriteLocalDataSource(favDAO = favDAO)

}
