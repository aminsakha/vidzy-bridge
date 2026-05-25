package ir.kidzyland.core.ui.events.usecase

import ir.kidzyland.core.ui.BuildConfig
import ir.kidzyland.core.ui.events.AnalyticsEventModel
import ir.kidzyland.core.ui.events.analytics.AdTraceLogger
import ir.kidzyland.core.ui.events.analytics.FirebaseLogger
import saman.zamani.persiandate.PersianDate
import saman.zamani.persiandate.PersianDateFormat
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
        val dateTime = PersianDateFormat.format(PersianDate(), "Y/m/d H:i")
        if (BuildConfig.DEBUG.not()) {
            val commonAttributes = mapOf<String, String>("dateTime" to dateTime)
            if (sendFirebase) firebaseLogger.log(event, commonAttributes)
            if (sendAdTrace) adTraceLogger.log(event, commonAttributes)
        }
    }
}
