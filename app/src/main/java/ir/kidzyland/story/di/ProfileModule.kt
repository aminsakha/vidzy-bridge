package ir.kidzyland.story.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.kidzyland.data.api.ProfileApiService
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.repositories.ProfileRepository
import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.data.source.ProfileDataSource
import ir.kidzyland.data.source.cache.CachedProfileDataSource
import ir.kidzyland.data.source.remote.RemoteProfileDataSource
import ir.kidzyland.data.util.Cacher
import ir.kidzyland.domain.repositories.IProfileRepository
import ir.kidzyland.domain.usecases.ProfileRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class ProfileBindingModule {

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository): IProfileRepository
}

@Module
@InstallIn(ActivityComponent::class)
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
        cachedProfileDataSource: CachedProfileDataSource,
        authDataSource: AuthDataSource
    ): ProfileDataSource =
        ProfileDataSource(
            storyPreferences,
            userDAO,
            remoteProfileDataSource,
            cachedProfileDataSource,
            authDataSource
        )

    @Provides
    fun provideRemoteProfileDataSource(
        cachedProfileDataSource: CachedProfileDataSource,
        profileApiService: ProfileApiService
    ): RemoteProfileDataSource =
        RemoteProfileDataSource(
            cachedProfileDataSource,
            profileApiService
        )

    @Provides
    fun provideCachedProfileDataSource(cacher: Cacher, storyPreferences: StoryPreferences, userDAO: UserDAO): CachedProfileDataSource =
        CachedProfileDataSource(cacher, storyPreferences, userDAO)
}