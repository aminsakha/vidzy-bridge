package ir.vidzy.app.di

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ApplicationComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import ir.vidzy.data.firebase.MetricsEvent
import javax.inject.Singleton

@Module
@InstallIn(ApplicationComponent::class)
object FirebaseModule {

    @Singleton
    @Provides
    fun provideFirebaseAnalyticsInstance(@ApplicationContext appContext: Context): FirebaseAnalytics {
        return FirebaseAnalytics.getInstance(appContext)
    }


    @Singleton
    @Provides
    fun provideMetrixAnalyticsInstance(): MetricsEvent {
        return MetricsEvent()
    }
}