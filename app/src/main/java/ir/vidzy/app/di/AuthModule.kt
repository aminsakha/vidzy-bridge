package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.source.AuthDataSource
import ir.vidzy.data.source.FavouriteDataSource
import ir.vidzy.data.util.Cacher

@Module
@InstallIn(ActivityComponent::class)
class AuthModule {

    @Provides
    fun provideAuthDataSource(
        profileApiService: ProfileApiService,
        favouriteDataSource: FavouriteDataSource,
        userDAO: UserDAO,
        favDAO: FavDAO,
        vidzyPref: VidzyPreferences,
        cacher: Cacher,
        eventManager: EventManager,
        subscriptionRepository: SubscriptionRepository
    ) = AuthDataSource(
        profileApiService,
        favouriteDataSource,
        userDAO,
        favDAO,
        vidzyPref,
        cacher,
        eventManager,
        subscriptionRepository
    )

}