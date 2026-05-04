package ir.kidzyland.core.ui.events

abstract class AnalyticsEventModel() {
    abstract val firebaseKey: String?
    abstract val adTraceKey: String?
    abstract val params: Map<String, Any?>
}
