package ir.kidzyland.core.ui.events.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import ir.kidzyland.core.ui.events.AnalyticsEventModel
import javax.inject.Inject

class FirebaseLogger @Inject constructor(private val firebaseAnalytics: FirebaseAnalytics) :
    AnalyticsLogger {
    override fun log(event: AnalyticsEventModel, commonAttributes: Map<String, String>) {
        event.firebaseKey?.let { key ->
            val bundle =
                Bundle().apply {
                    event.params.forEach { param -> putString(param.key, param.value.toString()) }
                    commonAttributes.forEach { putString(it.key, it.value) }
                }
            firebaseAnalytics.logEvent(key, bundle)
        }
    }
}
