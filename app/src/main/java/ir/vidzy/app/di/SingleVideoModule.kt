package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.api.VideoApiService
import ir.vidzy.data.datasource.remote.VideoRemoteDataSource

@Module
@InstallIn(SingletonComponent::class)
class SingleVideoModule {

    @Provides
    fun providesVideoDataSource(
        videoApiService: VideoApiService,
    ) = VideoRemoteDataSource(videoApiService)

}
