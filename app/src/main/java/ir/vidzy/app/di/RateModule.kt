package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.RateApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.RateRepository
import ir.vidzy.data.source.RateDataSource
import ir.vidzy.domain.repository.IRateRepository
import ir.vidzy.domain.usecase.RateRepositoryUseCase
import ir.vidzy.domain.usecase.SetRateDontShowDateUseCase
import ir.vidzy.domain.usecase.SetRateRememberMeDateUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class RateBindingModule() {

    @Binds
    abstract fun bindRateRepository(rateRepository: RateRepository): IRateRepository

}


@Module
@InstallIn(ActivityComponent::class)
class RateModule() {

    @Provides
    fun provideRateRepositoryUseCase(rateRepository: RateRepository) =
        RateRepositoryUseCase(rateRepository)

    @Provides
    fun provideSetRateDontShowDateUseCase(rateRepository: RateRepository) =
        SetRateDontShowDateUseCase(rateRepository)

    @Provides
    fun provideSetRateRememberMeDateUseCase(rateRepository: RateRepository) =
        SetRateRememberMeDateUseCase(rateRepository)

    @Provides
    fun provideRateDataSource(vidzyPreferences: VidzyPreferences, rateApiService: RateApiService) =
        RateDataSource(vidzyPreferences, rateApiService)

}
