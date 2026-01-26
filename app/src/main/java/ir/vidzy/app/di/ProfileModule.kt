package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.data.source.remote.RemoteProfileDataSource

@Module
@InstallIn(ActivityComponent::class)
class ProfileModule {

    @Provides
    fun provideRemoteProfileDataSource(
        vidzyPreferences: VidzyPreferences,
        cachedProfileDataSource: CachedProfileDataSource,
        profileApiService: ProfileApiService
    ): RemoteProfileDataSource =
        RemoteProfileDataSource(
            vidzyPreferences,
            cachedProfileDataSource,
            profileApiService
        )

    @Provides
    fun provideCachedProfileDataSource(
        vidzyPreferences: VidzyPreferences,
        userDAO: UserDAO
    ): CachedProfileDataSource =
        CachedProfileDataSource(userDAO, vidzyPreferences)
}