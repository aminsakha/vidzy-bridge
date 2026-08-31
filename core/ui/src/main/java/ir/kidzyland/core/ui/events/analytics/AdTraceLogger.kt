package ir.kidzyland.core.ui.events.analytics

import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceEvent
import ir.kidzyland.core.ui.events.AnalyticsEventModel
import javax.inject.Inject

class AdTraceLogger @Inject constructor() : AnalyticsLogger {
    override fun log(event: AnalyticsEventModel, commonAttributes: Map<String, String>) {
        event.adTraceKey?.let { key ->
            AdTrace.trackEvent(
                AdTraceEvent(key).apply {
                    event.params.forEach { param ->
                        addEventParameter(param.key, param.value.toString())
                    }
                    commonAttributes.forEach { addEventParameter(it.key, it.value) }
                }
            )
        }
    }
}
