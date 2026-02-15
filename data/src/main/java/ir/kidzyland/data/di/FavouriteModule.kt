package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.repositories.FavouriteRepository
import ir.kidzyland.domain.repositories.IFavouriteRepository


@Module
@InstallIn(ViewModelComponent::class)
abstract class BindingFavouriteModule {
    @Binds
    abstract fun bindFavouriteRepository(favouriteRepository: FavouriteRepository): IFavouriteRepository
}
