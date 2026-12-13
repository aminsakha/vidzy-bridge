package ir.kidzyland.core.ui.events.usecase

import ir.kidzyland.core.ui.BuildConfig
import ir.kidzyland.core.ui.events.AnalyticsEventModel
import ir.kidzyland.core.ui.events.analytics.AdTraceLogger
import ir.kidzyland.core.ui.events.analytics.FirebaseLogger
import javax.inject.Inject

class SendEventUseCase
@Inject
constructor(private val firebaseLogger: FirebaseLogger, private val adTraceLogger: AdTraceLogger) :
    ISendEventUseCase {
    override operator fun invoke(
        event: AnalyticsEventModel,
        sendFirebase: Boolean,
        sendAdTrace: Boolean,
    ) {
        if (sendFirebase) firebaseLogger.log(event)
        if (sendAdTrace && !BuildConfig.DEBUG) adTraceLogger.log(event)
    }
}
