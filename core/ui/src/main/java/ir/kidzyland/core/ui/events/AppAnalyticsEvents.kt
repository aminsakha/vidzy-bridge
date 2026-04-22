package ir.kidzyland.core.ui.events

sealed class AppAnalyticsEvents(
    override val firebaseKey: String?,
    override val adTraceKey: String?,
    override val params: Map<String, Any?> = emptyMap(),
) : AnalyticsEventModel() {

    companion object Param {
        const val X_PREFIX = "X_FEATURE"
    }

    data object WithOutParam :
        AppAnalyticsEvents(
            firebaseKey = "${X_PREFIX}WITHOUT_PARAM",
            adTraceKey = "12dsfsd"
        )

    data class OneParam(val isOpen: Boolean) :
        AppAnalyticsEvents(
            firebaseKey = "${X_PREFIX}ONE_PARAM",
            adTraceKey = "12dsfsd",
            params = mapOf("isOpen" to isOpen),
        )

    data class MultiParam(
        val isOpen: Boolean,
        val isClose: Boolean
    ) :
        AppAnalyticsEvents(
            firebaseKey = "${X_PREFIX}MULTI_PARAM",
            adTraceKey = "12dsfsd",
            params = mapOf(
                "isOpen" to isOpen,
                "isClose" to isClose
            ),
        )
}