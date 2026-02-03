@file:OptIn(UnstableApi::class)
package ir.kidzyland.story.di

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.DefaultDownloadIndex
import androidx.media3.exoplayer.offline.DefaultDownloaderFactory
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloaderFactory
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
    @OptIn(UnstableApi::class)
    fun provideHttpDataSourceFactory(
        refreshUserTokenRepositoryUseCase: RefreshUserTokenRepositoryUseCase
    ): HttpDataSource.Factory {
        return Media3AuthHttpDataSourceFactory { refreshUserTokenRepositoryUseCase.getToken() ?: "" }
    }

    @Provides
    @Singleton
    fun provideDownloaderFactory(
        cache: SimpleCache,
        httpDataSourceFactory: HttpDataSource.Factory
    ): DownloaderFactory {
        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(httpDataSourceFactory)
        return DefaultDownloaderFactory(cacheDataSourceFactory)
    }

    @UnstableApi
    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        downloadIndex: DefaultDownloadIndex,
        downloaderFactory: DownloaderFactory
    ): DownloadManager {
        val downloadManager = DownloadManager(context, downloadIndex, downloaderFactory)
        downloadManager.setMaxParallelDownloads(1)
        downloadManager.setMinRetryCount(3)
        downloadManager.resumeDownloads()
        return downloadManager
    }

    @Provides
    @Singleton
    fun provideDownloadController(
        controller: Media3DownloadController
    ): DownloadController = controller
}
