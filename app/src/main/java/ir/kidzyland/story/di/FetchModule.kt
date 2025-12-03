package ir.kidzyland.story.di


import android.content.Context
import com.tonyodev.fetch2.Fetch
import com.tonyodev.fetch2.FetchConfiguration
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.story.BuildConfig
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FetchModule {

    @Provides
    @Singleton
    fun provideFetchConfiguration(
        @ApplicationContext context: Context
    ): FetchConfiguration {
        return FetchConfiguration.Builder(context)
            .setDownloadConcurrentLimit(1)
            .enableLogging(BuildConfig.DEBUG)
            .build()
    }

    @Provides
    @Singleton
    fun provideFetch(fetchConfiguration: FetchConfiguration): Fetch {
        return Fetch.getInstance(fetchConfiguration)
    }
}
