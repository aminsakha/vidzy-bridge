package ir.vidzy.app.di

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.api.DownloadApiService
import ir.vidzy.data.db.dao.VideoDAO
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.repository.DownloadRepository
import ir.vidzy.data.source.DownloadDataSource
import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.data.util.FileUtil
import ir.vidzy.domain.repository.IDownloadRepository
import ir.vidzy.domain.usecase.DownloadRepositoryUseCase


@Module
@InstallIn(SingletonComponent::class)
abstract class DownloadBindingModule {

    @Binds
    abstract fun bindDownloadRepository(downloadRepository: DownloadRepository): IDownloadRepository

}


@Module
@InstallIn(SingletonComponent::class)
class DownloadModule {

    @Provides
    fun provideDownloadRepositoryUseCase(downloadRepository: DownloadRepository) =
        DownloadRepositoryUseCase(downloadRepository)

    @Provides
    fun providesDownloadDataSource(
        videoDAO: VideoDAO,
        downloadApiService: DownloadApiService,
        videoDataSource: VideoDataSource,
        vidzyPreferences: VidzyPreferences,
        fileUtil: FileUtil,
        @ApplicationContext context: Context
    ) = DownloadDataSource(downloadApiService,videoDataSource, videoDAO, vidzyPreferences, fileUtil,context)

}