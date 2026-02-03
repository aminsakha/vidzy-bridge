package ir.vidzy.tv.coreUi.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.datasource.local.VideoLocalDataSource
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource
import ir.vidzy.data.preferences.VidzyPreferences

@Module
@InstallIn(ActivityComponent::class)
class VideoModule {

    @Provides
    fun providesVideoRemoteDataSource(
        videoApiService: VideoApiService
    ) = VideoRemoteDataSource(videoApiService)

    @Provides
    fun providesVideoLocalDataSource(
        preferences: VidzyPreferences
    ) = VideoLocalDataSource(preferences)
}

