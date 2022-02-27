package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.PostApiService
import ir.kidzyland.data.api.StoryApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.FavouriteRepository
import ir.kidzyland.data.repositories.StoryRepository
import ir.kidzyland.data.source.FavouriteDataSource
import ir.kidzyland.domain.repositories.IFavouriteRepository
import ir.kidzyland.domain.repositories.IStoryRepository
import ir.kidzyland.domain.usecases.FavouriteRepositoryUseCases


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
    fun provideFavouriteRepositoryUseCase(favouriteRepository: FavouriteRepository) =
        FavouriteRepositoryUseCases(favouriteRepository)


    @Provides
    fun providesFavouriteDataSource(
        storyPreferences: StoryPreferences,
        postApiService: PostApiService,
        storyApiService: StoryApiService,
        favDAO: FavDAO
    ) = FavouriteDataSource(storyPreferences, postApiService, storyApiService, favDAO)

}