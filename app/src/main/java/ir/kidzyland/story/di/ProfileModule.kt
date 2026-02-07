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
import ir.kidzyland.data.source.local.ProfileLocalDataSource
import ir.kidzyland.data.source.remote.ProfileRemoteDataSource
import ir.kidzyland.domain.repositories.IProfileRepository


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
    fun provideRemoteProfileDataSource(
        profileApiService: ProfileApiService,
    ): ProfileRemoteDataSource =
        ProfileRemoteDataSource(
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
