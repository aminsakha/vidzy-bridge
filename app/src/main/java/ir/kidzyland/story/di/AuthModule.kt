package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.firebase.EventManager
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.AuthRepository
import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.data.source.FavouriteDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.repositories.IAuthRepository
import ir.kidzyland.domain.usecases.AuthRepositoryUseCase

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindingModule {
    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository
}

@Module
@InstallIn(ActivityComponent::class)
class AuthModule {

    @Provides
    fun provideAuthUseCase(authRepository: AuthRepository): AuthRepositoryUseCase =
        AuthRepositoryUseCase(authRepository)

    @Provides
    fun provideAuthDataSource(
        authApiService: AuthApiService,
        profileApiService: ProfileApiService,
        favouriteDataSource: FavouriteDataSource,
        userDAO: UserDAO,
        storyPreferences: StoryPreferences,
        eventManager: EventManager
    ) = AuthDataSource(
        storyPreferences = storyPreferences,
        authApiService = authApiService,
        profileApiService = profileApiService,
        favouriteDataSource = favouriteDataSource,
        userDAO = userDAO,
        eventManager = eventManager
    )

}