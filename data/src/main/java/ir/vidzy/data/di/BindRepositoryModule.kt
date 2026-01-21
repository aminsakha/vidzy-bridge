package ir.vidzy.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.repository.AuthRepository
import ir.vidzy.data.repository.CharacterRepository
import ir.vidzy.data.repository.CrashRepository
import ir.vidzy.data.repository.FavouriteRepository
import ir.vidzy.data.repository.GeneralRepository
import ir.vidzy.data.repository.IpAddressRepository
import ir.vidzy.data.repository.ProfileRepository
import ir.vidzy.data.repository.RateRepository
import ir.vidzy.data.repository.SerialRepository
import ir.vidzy.data.repository.SettingRepository
import ir.vidzy.data.repository.SubscriptionRepository
import ir.vidzy.data.repository.UpdateRepository
import ir.vidzy.data.repository.VideoRepository
import ir.vidzy.domain.repository.IAuthRepository
import ir.vidzy.domain.repository.ICharacterRepository
import ir.vidzy.domain.repository.ICrashRepository
import ir.vidzy.domain.repository.IFavouriteRepository
import ir.vidzy.domain.repository.IGeneralRepository
import ir.vidzy.domain.repository.IIpAddressRepository
import ir.vidzy.domain.repository.IProfileRepository
import ir.vidzy.domain.repository.IRateRepository
import ir.vidzy.domain.repository.ISerialRepository
import ir.vidzy.domain.repository.ISettingRepository
import ir.vidzy.domain.repository.ISubscriptionRepository
import ir.vidzy.domain.repository.IUpdateRepository
import ir.vidzy.domain.repository.IVideoRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class BindRepositoryModule {

    @Binds
    abstract fun bindAuthRepository(authRepository: AuthRepository): IAuthRepository

    @Binds
    abstract fun bindGeneralRepository(generalRepository: GeneralRepository): IGeneralRepository

    @Binds
    abstract fun bindCharacterRepository(serialRepository: CharacterRepository): ICharacterRepository

    @Binds
    abstract fun bindCrashRepository(crashRepository: CrashRepository): ICrashRepository

    @Binds
    abstract fun bindIpAddressRepository(ipAddressRepository: IpAddressRepository): IIpAddressRepository

    @Binds
    abstract fun bindProfileRepository(profileRepository: ProfileRepository) : IProfileRepository

    @Binds
    abstract fun bindRateRepository(rateRepository: RateRepository): IRateRepository

    @Binds
    abstract fun bindSerialRepository(serialRepository: SerialRepository): ISerialRepository

    @Binds
    abstract fun bindSettingRepository(settingRepository: SettingRepository): ISettingRepository

    @Binds
    abstract fun bindVideoRepository(videoRepository: VideoRepository): IVideoRepository
    @Binds
    abstract fun bindFavRepository(favouriteRepository: FavouriteRepository): IFavouriteRepository

    @Binds
    abstract fun bindSubscriptionRepository(subscriptionRepository: SubscriptionRepository): ISubscriptionRepository

    @Binds
    abstract fun bindUpdateRepository(updateRepository: UpdateRepository): IUpdateRepository

}