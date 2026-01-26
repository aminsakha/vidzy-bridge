package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.source.SerialDataSource
import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.data.util.Cacher

@Module
@InstallIn(ActivityComponent::class)
class SerialModule {

    @Provides
    fun provideCachedSerialDataSource(cacher: Cacher) = CachedSerialDataSource(cacher)

    @Provides
    fun provideSerialRemoteDataSource(
        serialApiService: SerialApiService,
    ) = RemoteSerialDataSource(serialApiService)


    @Provides
    fun provideSerialDataSource(
        remoteSerialDataSource: RemoteSerialDataSource,
    ) = SerialDataSource(remoteSerialDataSource)
}

