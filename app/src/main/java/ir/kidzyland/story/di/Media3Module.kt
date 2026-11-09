@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.kidzyland.story.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.scheduler.Requirements
import androidx.media3.exoplayer.scheduler.Requirements.DEVICE_STORAGE_NOT_LOW
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.BuildConfig
import ir.kidzyland.domain.usecases.auth.GetTokenUseCase
import ir.kidzyland.story.util.downloader.DownloadController
import ir.kidzyland.story.util.downloader.Media3DownloadController
import java.io.File
import java.util.concurrent.Executor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Media3Module {

    @Provides
    @Singleton
    fun provideDatabaseProvider(@ApplicationContext context: Context): StandaloneDatabaseProvider =
        StandaloneDatabaseProvider(context)

    @Provides
    @Singleton
    fun provideDownloadCache(
        @ApplicationContext context: Context,
        databaseProvider: StandaloneDatabaseProvider,
    ): SimpleCache {
        val cacheDir = File(context.filesDir, "media3_cache")
        return SimpleCache(cacheDir, NoOpCacheEvictor(), databaseProvider)
    }

    @Provides
    @Singleton
    fun provideMediaDataSourceFactory(getTokenUseCase: GetTokenUseCase): DataSource.Factory {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        return ResolvingDataSource.Factory(httpDataSourceFactory) { dataSpec ->
            dataSpec.withAdditionalHeaders(
                mapOf(
                    "Authorization" to "Bearer ${getTokenUseCase().orEmpty()}",
                    "App-Version" to BuildConfig.VERSION_NAME,
                    "Origin" to "Android App",
                    "Accept-Language" to "fa",
                )
            )
        }
    }

    @Provides
    @Singleton
    fun provideDownloadManager(
        @ApplicationContext context: Context,
        databaseProvider: StandaloneDatabaseProvider,
        cache: SimpleCache,
        mediaDataSourceFactory: DataSource.Factory,
    ): DownloadManager {
        val downloadManager =
            DownloadManager(
                context,
                databaseProvider,
                cache,
                mediaDataSourceFactory,
                Executor(Runnable::run),
            )

        downloadManager.setRequirements(
            Requirements(Requirements.NETWORK or DEVICE_STORAGE_NOT_LOW)
        )
        downloadManager.setMaxParallelDownloads(1)
        downloadManager.setMinRetryCount(3)
        return downloadManager
    }

    @Provides
    @Singleton
    fun provideDownloadController(controller: Media3DownloadController): DownloadController =
        controller
}
