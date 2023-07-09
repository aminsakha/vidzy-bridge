package ir.kidzyland.story.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.util.FileUtil
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object FileModule {

    @Provides
    @Singleton
    fun provideFileUtil(@ApplicationContext appContext: Context): FileUtil{
        return FileUtil(appContext)
    }
}