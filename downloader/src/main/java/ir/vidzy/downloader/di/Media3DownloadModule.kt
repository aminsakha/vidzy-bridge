package ir.vidzy.downloader.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.scheduler.Requirements
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.util.AppVersionProvider
import ir.vidzy.domain.usecase.authentication.GetTokenUseCase
import ir.vidzy.downloader.DownloadController
import ir.vidzy.downloader.Media3DownloadController
import ir.vidzy.downloader.playback.data.Media3AuthHttpDataSourceFactory
import java.util.concurrent.Executor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
@OptIn(UnstableApi::class)
object Media3DownloadModule {

    @Provides
    @Singleton
    fun provideHttpDataSourceFactory(
        getTokenUseCase: GetTokenUseCase,
        appVersionProvider: AppVersionProvider,
    ): HttpDataSource.Factory {
        return Media3AuthHttpDataSourceFactory(appVersionProvider) { getTokenUseCase() ?: "" }
    }

    @UnstableApi
    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        databaseProvider: StandaloneDatabaseProvider,
        cache: SimpleCache,
        httpDataSourceFactory: HttpDataSource.Factory,
    ): DownloadManager {
        val downloadExecutor = Executor(Runnable::run)
        val downloadManager =
            DownloadManager(
                context,
                databaseProvider,
                cache,
                httpDataSourceFactory,
                downloadExecutor,
            )

        downloadManager.requirements =
            Requirements(Requirements.NETWORK or Requirements.DEVICE_STORAGE_NOT_LOW)
        downloadManager.maxParallelDownloads = 1
        downloadManager.minRetryCount = 3

        return downloadManager
    }

    @Provides
    @Singleton
    fun provideDownloadController(controller: Media3DownloadController): DownloadController =
        controller
}
