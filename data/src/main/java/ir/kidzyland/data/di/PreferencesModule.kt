package ir.kidzyland.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.preferences.EnvironmentPreferences
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.preferences.TusPreferences
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    // FIXME: Rename sharedPreferences name
    const val STORY_PREFERENCES_NAME = "parentPreferences"
    const val ENVIRONMENT_PREFERENCES_NAME = "environment_preferences"
    const val TUS_PREFERENCES_NAME = "tus_preferences"

    @Singleton
    @Provides
    fun provideStorySharedPreferences(@ApplicationContext appContext: Context): StoryPreferences {
        val sharedPreferences =
            appContext.getSharedPreferences(STORY_PREFERENCES_NAME, Context.MODE_PRIVATE)
        return StoryPreferences(sharedPreferences)
    }

    @Singleton
    @Provides
    fun provideEnvironmentSharedPreferences(
        @ApplicationContext appContext: Context
    ): EnvironmentPreferences {
        val sharedPreferences =
            appContext.getSharedPreferences(ENVIRONMENT_PREFERENCES_NAME, Context.MODE_PRIVATE)
        return EnvironmentPreferences(sharedPreferences)
    }

    @Singleton
    @Provides
    fun provideTusSharedPreferences(@ApplicationContext appContext: Context): TusPreferences {
        val sharedPreferences =
            appContext.getSharedPreferences(TUS_PREFERENCES_NAME, Context.MODE_PRIVATE)
        return TusPreferences(sharedPreferences)
    }
}
