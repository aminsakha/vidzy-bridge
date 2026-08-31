package ir.kidzyland.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.repositories.DownloadRepository
import ir.kidzyland.domain.repositories.IDownloadRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingDownloadModule {
    @Binds
    @Singleton
    abstract fun bindDownloadRepository(downloadRepository: DownloadRepository): IDownloadRepository
}
