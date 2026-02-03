@file:OptIn(UnstableApi::class)
package ir.kidzyland.story.di

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.DefaultDownloadIndex
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.scheduler.Requirements
import androidx.media3.exoplayer.scheduler.Requirements.DEVICE_STORAGE_NOT_LOW
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.domain.usecases.RefreshUserTokenRepositoryUseCase
import ir.kidzyland.story.playback.data.Media3AuthHttpDataSourceFactory
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.downloader.Media3DownloadController
import java.io.File
import java.util.concurrent.Executor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Media3DownloadModule {

    @Provides
    @Singleton
    fun provideDatabaseProvider(
        @ApplicationContext context: Context
    ): StandaloneDatabaseProvider = StandaloneDatabaseProvider(context)

    @Provides
    @Singleton
    fun provideDownloadCache(
        @ApplicationContext context: Context,
        databaseProvider: StandaloneDatabaseProvider
    ): SimpleCache {
        val cacheDir = File(context.filesDir, "media3_cache")
        return SimpleCache(cacheDir, NoOpCacheEvictor(), databaseProvider)
    }

    @Provides
    @Singleton
    fun provideDownloadIndex(
        databaseProvider: StandaloneDatabaseProvider
    ): DefaultDownloadIndex = DefaultDownloadIndex(databaseProvider)

    @Provides
    @Singleton
    fun provideHttpDataSourceFactory(
        refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
    ): HttpDataSource.Factory {
        return Media3AuthHttpDataSourceFactory { refreshUserTokenRepositoryUseCase.getToken() ?: "" }
    }

    @UnstableApi
    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        databaseProvider: StandaloneDatabaseProvider,
        cache: SimpleCache,
        httpDataSourceFactory: HttpDataSource.Factory
    ): DownloadManager {
        val downloadExecutor = Executor(Runnable::run)
        val downloadManager = DownloadManager(
            context,
            databaseProvider,
            cache,
            httpDataSourceFactory,
            downloadExecutor
        )

        downloadManager.setRequirements(Requirements(Requirements.NETWORK or DEVICE_STORAGE_NOT_LOW))
        downloadManager.setMaxParallelDownloads(1)
        downloadManager.setMinRetryCount(3)

        return downloadManager
    }

    @Provides
    @Singleton
    fun provideDownloadController(
        controller: Media3DownloadController
    ): DownloadController = controller
}
