package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.ProfileRepository
import ir.vidzy.data.source.ProfileDataSource
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.repository.IProfileRepository
import ir.vidzy.domain.usecase.ProfileRepositoryUseCase


@Module
@InstallIn(ActivityComponent::class)
abstract class ProfileBindingModule {

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository) : IProfileRepository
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
        remoteProfileDataSource: RemoteProfileDataSource,
        cachedProfileDataSource: CachedProfileDataSource
    ): ProfileDataSource = ProfileDataSource(remoteProfileDataSource, cachedProfileDataSource)

    @Provides
    fun provideRemoteProfileDataSource(
        vidzyPreferences: VidzyPreferences,
        userDAO: UserDAO,
        cachedProfileDataSource: CachedProfileDataSource,
        profileApiService: ProfileApiService,
        authApiService: AuthApiService
    ): RemoteProfileDataSource =
        RemoteProfileDataSource(
            vidzyPreferences,
            userDAO,
            cachedProfileDataSource,
            profileApiService,
            authApiService
        )

    @Provides
    fun provideCachedProfileDataSource(cacher: Cacher): CachedProfileDataSource =
        CachedProfileDataSource(cacher)
}