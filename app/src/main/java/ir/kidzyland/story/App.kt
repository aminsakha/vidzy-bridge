package ir.kidzyland.story

import android.app.Activity
import android.app.Application
import android.os.Bundle
import dagger.hilt.android.HiltAndroidApp
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.local.EnvironmentLocalDataSource
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    companion object {
        var isApplicationUp = false

        const val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
    }

    @Inject
    lateinit var environmentLocalDataSource: EnvironmentLocalDataSource

    override fun onCreate() {
        super.onCreate()

        RuntimeConfig.initialize(environmentLocalDataSource)

        val environment = if (BuildConfig.DEBUG) {
            AdTraceConfig.ENVIRONMENT_SANDBOX
        } else {
            AdTraceConfig.ENVIRONMENT_PRODUCTION
        }
        val config = AdTraceConfig(this, BuildConfig.ADTRACE_KEY, environment)
        config.setAppSecret(1, 810702948, 1932368372, 8408010769, 5835514500)
        config.setEventBufferingEnabled(true)

        if (isPlayStoreVersion) {
            config.setPlayStoreKidsAppEnabled(true)
        } else
            config.setPlayStoreKidsAppEnabled(false)

        if (BuildConfig.DEBUG) config.setLogLevel(LogLevel.VERBOSE)
        AdTrace.onCreate(config)

        registerActivityLifecycleCallbacks(AdTraceLifecycleCallbacks())
    }

    inner class AdTraceLifecycleCallbacks : ActivityLifecycleCallbacks {
        override fun onActivityCreated(p0: Activity, p1: Bundle?) {
        }

        override fun onActivityStarted(p0: Activity) {
        }

        override fun onActivityResumed(activity: Activity) {
            AdTrace.onResume()
        }

        override fun onActivityPaused(activity: Activity) {
            AdTrace.onPause()
        }

        override fun onActivityStopped(p0: Activity) {
        }

        override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {
        }

        override fun onActivityDestroyed(p0: Activity) {
        }
    }
}
