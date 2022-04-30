package ir.vidzy.app.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ViewModelComponent
import ir.vidzy.data.api.SerialApiService
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.SerialRepository
import ir.vidzy.data.source.SerialDataSource
import ir.vidzy.data.source.cache.CachedSerialDataSource
import ir.vidzy.data.source.remote.RemoteSerialDataSource
import ir.vidzy.data.util.Cacher
import ir.vidzy.domain.repository.ISerialRepository
import ir.vidzy.domain.usecase.SerialRepositoryUseCase


@Module
@InstallIn(ViewModelComponent::class)
abstract class SerialBindingModule {

    @Binds
    abstract fun bindSerialRepository(serialRepository: SerialRepository): ISerialRepository

}

@Module
@InstallIn(ActivityComponent::class)
class SerialModule {

    @Provides
    fun provideSerialRepositoryUseCase(serialRepository: SerialRepository) = SerialRepositoryUseCase(serialRepository)

    @Provides
    fun provideCachedSerialDataSource(cacher: Cacher) = CachedSerialDataSource(cacher)

    @Provides
    fun provideSerialRemoteDataSource(
        serialApiService: SerialApiService,
        cachedSerialDataSource: CachedSerialDataSource
    ) = RemoteSerialDataSource(serialApiService, cachedSerialDataSource)


    @Provides
    fun provideSerialDataSource(
        remoteSerialDataSource: RemoteSerialDataSource,
        cachedSerialDataSource: CachedSerialDataSource,
        vidzyPreferences: VidzyPreferences
    ) = SerialDataSource(remoteSerialDataSource, cachedSerialDataSource, vidzyPreferences)
}

