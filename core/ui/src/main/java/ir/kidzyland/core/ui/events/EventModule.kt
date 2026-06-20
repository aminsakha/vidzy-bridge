package ir.kidzyland.core.ui.events

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ir.kidzyland.core.ui.events.analytics.AdTraceLogger
import ir.kidzyland.core.ui.events.analytics.FirebaseLogger
import ir.kidzyland.core.ui.events.usecase.ISendEventUseCase
import ir.kidzyland.core.ui.events.usecase.SendEventUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class EventModule {

    @Singleton
    @Provides
    fun provideFirebaseAnalyticsInstance(
        @ApplicationContext appContext: Context
    ): FirebaseAnalytics {
        return FirebaseAnalytics.getInstance(appContext)
    }

    @Provides
    @Singleton
    fun bindSendEventUseCase(
        firebaseLogger: FirebaseLogger,
        adTraceLogger: AdTraceLogger,
    ): ISendEventUseCase = SendEventUseCase(firebaseLogger, adTraceLogger)
}
