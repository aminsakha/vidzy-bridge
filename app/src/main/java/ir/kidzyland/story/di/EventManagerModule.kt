package ir.kidzyland.story.di

import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.data.firebase.EventManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EventManagerModule {

    @Singleton
    @Provides
    fun provideEventManagerInstance(firebaseAnalytics: FirebaseAnalytics): EventManager {
        return EventManager(firebaseAnalytics)
    }

}