package ir.vidzy.data.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.vidzy.data.preferences.VidzyPreferences
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Singleton
    @Provides
    fun provideSharedPreferences(@ApplicationContext appContext: Context): SharedPreferences {
        return appContext.getSharedPreferences("VidzyPreferences", Context.MODE_PRIVATE)
    }

    @Provides
    fun provideVidzyPreferences(sharedPreferences: SharedPreferences): VidzyPreferences {
        return VidzyPreferences(sharedPreferences)
    }

}