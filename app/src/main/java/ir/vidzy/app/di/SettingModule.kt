package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.SettingApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SettingRepository
import ir.vidzy.data.source.SettingDataSource
import ir.vidzy.domain.repository.ISettingRepository
import ir.vidzy.domain.usecase.SettingRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class SettingBindingModule {

    @Binds
    abstract fun bindSettingRepository(settingRepository: SettingRepository): ISettingRepository

}

@Module
@InstallIn(ActivityComponent::class)
class SettingModule {


    @Provides
    fun provideSettingRepositoryUseCase(settingRepository: SettingRepository) =
        SettingRepositoryUseCase(settingRepository)

    @Provides
    fun provideSettingDataSource(
        settingApiService: SettingApiService,
        vidzyPreferences: VidzyPreferences
    ) = SettingDataSource(settingApiService, vidzyPreferences)
}



