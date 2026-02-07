package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.datasource.local.AuthLocalDataSource
import ir.vidzy.data.datasource.remote.AuthRemoteDataSource
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.util.Cacher

@Module
@InstallIn(ActivityComponent::class)
class AuthModule {

    @Provides
    fun provideAuthRemoteDataSource(
        profileApiService: ProfileApiService,
        eventManager: EventManager
    ) = AuthRemoteDataSource(
        profileApiService,
        eventManager,
    )

    @Provides
    fun provideAuthLocalDataSource(
        userDAO: UserDAO,
        favDAO: FavDAO,
        vidzyPref: VidzyPreferences,
        cacher: Cacher,
    ) = AuthLocalDataSource(
        userDAO,
        favDAO,
        vidzyPref,
        cacher
    )

}