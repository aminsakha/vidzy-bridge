package ir.vidzy.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.datasource.remote.SerialRemoteDataSource

@Module
@InstallIn(ActivityComponent::class)
class SerialModule {

    @Provides
    fun provideSerialRemoteDataSource(
        serialApiService: SerialApiService,
    ) = SerialRemoteDataSource(serialApiService)
}

