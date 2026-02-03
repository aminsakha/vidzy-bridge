package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.datasource.local.ProfileLocalDataSource
import ir.vidzy.data.datasource.remote.ProfileRemoteDataSource
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.preferences.VidzyPreferences

@Module
@InstallIn(ActivityComponent::class)
class ProfileModule {

    @Provides
    fun provideRemoteProfileDataSource(profileApiService: ProfileApiService): ProfileRemoteDataSource =
        ProfileRemoteDataSource(profileApiService)

    @Provides
    fun provideProfileLocalDataSource(
        vidzyPreferences: VidzyPreferences,
        userDAO: UserDAO
    ): ProfileLocalDataSource = ProfileLocalDataSource(userDAO, vidzyPreferences)
}