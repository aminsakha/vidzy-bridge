package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.source.SettingDataSource

@Module
@InstallIn(ActivityComponent::class)
class SettingModule {

    @Provides
    fun provideSettingDataSource(
        vidzyPreferences: VidzyPreferences
    ) = SettingDataSource(vidzyPreferences)
}



