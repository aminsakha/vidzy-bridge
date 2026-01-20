package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SettingRepository
import ir.vidzy.data.source.SettingDataSource
import ir.vidzy.domain.usecase.SettingRepositoryUseCase

@Module
@InstallIn(ActivityComponent::class)
class SettingModule {


    @Provides
    fun provideSettingRepositoryUseCase(settingRepository: SettingRepository) =
        SettingRepositoryUseCase(settingRepository)

    @Provides
    fun provideSettingDataSource(
        vidzyPreferences: VidzyPreferences
    ) = SettingDataSource(vidzyPreferences)
}



