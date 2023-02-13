package ir.kidzyland.data.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.preferences.StoryPreferences
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Singleton
    @Provides
    fun provideSharedPreferences(@ApplicationContext appContext: Context): SharedPreferences {
        return appContext.getSharedPreferences("parentPreferences", Context.MODE_PRIVATE)
    }

    @Provides
    fun provideParentPreferences(sharedPreferences: SharedPreferences): StoryPreferences {
        return StoryPreferences(sharedPreferences)
    }

}