package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.ProfileRepository
import ir.kidzyland.data.source.ProfileDataSource
import ir.kidzyland.data.source.cache.ProfileLocalDataSource
import ir.kidzyland.data.source.remote.RemoteProfileDataSource
import ir.kidzyland.domain.repositories.IProfileRepository
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase


@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileBindingModule {

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository): IProfileRepository
}

@Module
@InstallIn(SingletonComponent::class)
class ProfileModule {
    @Provides
    fun provideProfileUseCases(
        profileRepository: ProfileRepository
    ): ProfileRepositoryUseCase =
        ProfileRepositoryUseCase(profileRepository)

    @Provides
    fun provideProfileDataSource(
        storyPreferences: StoryPreferences,
        userDAO: UserDAO,
        remoteProfileDataSource: RemoteProfileDataSource,
        profileLocalDataSource: ProfileLocalDataSource,
    ): ProfileDataSource =
        ProfileDataSource(
            storyPreferences,
            userDAO,
            remoteProfileDataSource,
            profileLocalDataSource,
        )

    @Provides
    fun provideRemoteProfileDataSource(
        storyPreferences: StoryPreferences,
        profileLocalDataSource: ProfileLocalDataSource,
        profileApiService: ProfileApiService,
    ): RemoteProfileDataSource =
        RemoteProfileDataSource(
            storyPreferences = storyPreferences,
            profileLocalDataSource = profileLocalDataSource,
            profileApiService = profileApiService,
        )

    @Provides
    fun provideCachedProfileDataSource(
        storyPreferences: StoryPreferences,
        userDAO: UserDAO,
        favDAO: FavDAO
    ): ProfileLocalDataSource =
        ProfileLocalDataSource(storyPreferences, userDAO, favDAO)
}
