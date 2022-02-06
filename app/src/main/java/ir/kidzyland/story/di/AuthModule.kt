package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.AuthRepository
import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.domain.repositories.IAuthRepository
import ir.kidzyland.domain.usecases.AuthRepositoryUseCase
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
abstract class AuthBindingModule {
    @Singleton
    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository
}

@Module
@InstallIn(ActivityRetainedComponent::class)
class AuthModule {

    @Provides
    fun provideAuthUseCase(authRepository: AuthRepository): AuthRepositoryUseCase =
        AuthRepositoryUseCase(authRepository)

    @Provides
    fun provideAuthDataSource(
        authApiService: AuthApiService,
        profileApiService: ProfileApiService,
        userDAO: UserDAO,
        storyPreferences: StoryPreferences,
    ) = AuthDataSource(authApiService, profileApiService, userDAO, storyPreferences)

}