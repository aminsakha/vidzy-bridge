package ir.kidzyland.core.ui.events.analytics

import ir.kidzyland.core.ui.events.AnalyticsEventModel

interface AnalyticsLogger {
    fun log(event: AnalyticsEventModel, commonAttributes: Map<String, String>)
}
