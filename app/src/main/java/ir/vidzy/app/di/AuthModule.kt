package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.AuthApiService
import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.db.dao.FavDAO
import ir.vidzy.data.db.dao.UserDAO
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.AuthRepository
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.source.AuthDataSource
import ir.vidzy.data.source.FavouriteDataSource
import ir.vidzy.data.source.SubscriptionDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.usecase.AuthRepositoryUseCase
import javax.inject.Singleton

@Module
@InstallIn(ViewModelComponent::class)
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
        subscriptionDataSource: SubscriptionDataSource,
        favouriteDataSource: FavouriteDataSource,
        userDAO: UserDAO,
        favDAO: FavDAO,
        vidzyPref: VidzyPreferences,
        cacher: Cacher,
        eventManager: EventManager,
        subscriptionRepository: SubscriptionRepository
    ) = AuthDataSource(
        authApiService,
        profileApiService,
        subscriptionDataSource,
        favouriteDataSource,
        userDAO,
        favDAO,
        vidzyPref,
        cacher,
        eventManager,
        subscriptionRepository
    )

}