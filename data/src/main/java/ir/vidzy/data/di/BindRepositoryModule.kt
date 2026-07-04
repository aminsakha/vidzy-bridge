package ir.vidzy.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.repository.*
import ir.vidzy.data.util.ApiMonitorInterceptor
import ir.vidzy.data.util.TokenRefresher
import ir.vidzy.domain.repository.*
import ir.vidzy.domain.util.IApiMonitor
import ir.vidzy.domain.util.ITokenRefresher

@Module
@InstallIn(SingletonComponent::class)
abstract class BindRepositoryModule {

    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository

    @Binds
    abstract fun bindGeneralRepository(generalRepository: GeneralRepository): IGeneralRepository

    @Binds
    abstract fun bindCharacterRepository(
        serialRepository: CharacterRepository
    ): ICharacterRepository

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository): IProfileRepository

    @Binds
    abstract fun bindSerialRepository(serialRepository: SerialRepository): ISerialRepository

    @Binds
    abstract fun bindSettingRepository(settingRepository: SettingRepository): ISettingRepository

    @Binds
    abstract fun bindVideoRepository(videoRepository: VideoRepository): IVideoRepository

    @Binds
    abstract fun bindFavRepository(favoriteRepository: FavoriteRepository): IFavoriteRepository

    @Binds
    abstract fun bindSubscriptionRepository(
        subscriptionRepository: SubscriptionRepository
    ): ISubscriptionRepository

    @Binds
    abstract fun bindUSearchRepository(
        searchVideoRepository: SearchVideoRepository
    ): ISearchVideoRepository

    @Binds
    abstract fun bindApiMonitor(interceptor: ApiMonitorInterceptor): IApiMonitor

    @Binds
    abstract fun bindTokenRefresher(tokenRefresher: TokenRefresher): ITokenRefresher
}
