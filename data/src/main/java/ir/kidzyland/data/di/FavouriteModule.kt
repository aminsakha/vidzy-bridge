package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.FavouriteRepository
import ir.kidzyland.domain.repositories.IFavouriteRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingFavouriteModule {
    @Binds
    @Singleton
    abstract fun bindFavouriteRepository(
        favouriteRepository: FavouriteRepository
    ): IFavouriteRepository
}
