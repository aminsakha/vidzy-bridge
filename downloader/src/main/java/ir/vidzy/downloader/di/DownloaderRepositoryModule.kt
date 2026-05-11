package ir.vidzy.downloader.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.vidzy.downloader.data.DownloaderRepository
import ir.vidzy.downloader.domain.IDownloaderRepository

@Module
@InstallIn(SingletonComponent::class)
abstract class DownloaderRepositoryModule {

    @Binds
    abstract fun bindDownloaderRepository(repository: DownloaderRepository): IDownloaderRepository
}
