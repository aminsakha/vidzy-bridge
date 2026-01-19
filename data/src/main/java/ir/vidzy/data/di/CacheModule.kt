package ir.vidzy.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.util.Cacher
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CacheModule {

    @Singleton
    @Provides
    fun provideChacher(@ApplicationContext appContext: Context): Cacher {
        return Cacher(appContext.cacheDir.path + File.separator + Cacher.CACHE_DIRECTORY_NAME + File.separator)
    }
}