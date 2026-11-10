package ir.kidzyland.story

import android.app.Activity
import android.app.Application
import android.os.Bundle
import dagger.Lazy
import dagger.hilt.android.HiltAndroidApp
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.local.EnvironmentLocalDataSource
import ir.kidzyland.story.feature.crashrecovery.CrashRecoveryHandler
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {
    @Inject
    lateinit var environmentLocalDataSource: Lazy<EnvironmentLocalDataSource>

    override fun onCreate() {
        super.onCreate()

        if (CrashRecoveryHandler.isRecoveryProcess(this)) return

        RuntimeConfig.initialize(environmentLocalDataSource.get())

        val environment =
            if (BuildConfig.DEBUG) {
                AdTraceConfig.ENVIRONMENT_SANDBOX
            } else {
                AdTraceConfig.ENVIRONMENT_PRODUCTION
            }
        val config = AdTraceConfig(this, BuildConfig.ADTRACE_KEY, environment)
        config.setAppSecret(1, 810702948, 1932368372, 8408010769, 5835514500)
        config.setEventBufferingEnabled(true)
        config.isPlayStoreKidsAppEnabled = false

        AdTrace.onCreate(config)

        registerActivityLifecycleCallbacks(AdTraceLifecycleCallbacks())
        CrashRecoveryHandler.install(this)
    }

    inner class AdTraceLifecycleCallbacks : ActivityLifecycleCallbacks {
        override fun onActivityCreated(p0: Activity, p1: Bundle?) {}

        override fun onActivityStarted(p0: Activity) {}

        override fun onActivityResumed(activity: Activity) {
            AdTrace.onResume()
        }

        override fun onActivityPaused(activity: Activity) {
            AdTrace.onPause()
        }

        override fun onActivityStopped(p0: Activity) {}

        override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {}

        override fun onActivityDestroyed(p0: Activity) {}
    }
}
