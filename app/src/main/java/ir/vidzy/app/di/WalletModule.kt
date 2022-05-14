package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.WalletApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.WalletRepository
import ir.vidzy.data.source.WalletDataSource
import ir.vidzy.domain.repository.IWalletRepository
import ir.vidzy.domain.usecase.WalletRepositoryUseCase
import javax.inject.Singleton


@Module
@InstallIn(ViewModelComponent::class)
abstract class WalletBindingModule {
    @Binds
    abstract fun bindWalletRepository(walletRepository: WalletRepository): IWalletRepository
}

@Module
@InstallIn(ActivityRetainedComponent::class)
class WalletModule {
    @Provides
    fun provideWalletUseCases(
        walletRepository: WalletRepository
    ): WalletRepositoryUseCase =
        WalletRepositoryUseCase(walletRepository)

    @Provides
    fun provideWalletDataSource(
        vidzyPreferences: VidzyPreferences,
        walletApiService: WalletApiService
    ): WalletDataSource =
        WalletDataSource(vidzyPreferences, walletApiService)
}