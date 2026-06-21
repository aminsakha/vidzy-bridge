package ir.vidzy.data.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.preferences.EnvironmentPreferences
import ir.vidzy.data.preferences.VidzyPreferences
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {
    // FIXME: Rename sharedPreferences name
    const val VIDZY_PREFERENCES_NAME = "VidzyPreferences"
    const val ENVIRONMENT_PREFERENCES_NAME = "environment_preferences"

    @Singleton
    @Provides
    fun provideStorySharedPreferences(@ApplicationContext appContext: Context): VidzyPreferences {
        val sharedPreferences =
            appContext.getSharedPreferences(VIDZY_PREFERENCES_NAME, Context.MODE_PRIVATE)
        return VidzyPreferences(sharedPreferences)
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
}
