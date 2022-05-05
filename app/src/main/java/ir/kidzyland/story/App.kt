package ir.kidzyland.story

import android.app.Activity
import android.app.Application
import android.os.Bundle
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import dagger.hilt.android.HiltAndroidApp
import ir.kidzy.logger.Logger
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.getImageSizeBaseOnDensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.beryukhov.reactivenetwork.ReactiveNetwork

@HiltAndroidApp
class App : Application() {

    companion object {
        var isApplicationUp = false
        var hasInternetConnection = true
        var imageSize = ImageSize.ACTUAL

    }

    override fun onCreate() {
        super.onCreate()

        imageSize = getImageSizeBaseOnDensity(this)


        val environment = if (BuildConfig.DEBUG) {
            AdTraceConfig.ENVIRONMENT_SANDBOX
        } else {
            AdTraceConfig.ENVIRONMENT_PRODUCTION
        }
        val config = AdTraceConfig(this, BuildConfig.ADTRACE_KEY, environment)
        config.setAppSecret(1, 810702948, 1932368372, 8408010769, 5835514500)
        config.setEventBufferingEnabled(true)
        config.setPlayStoreKidsAppEnabled(true)
        if (BuildConfig.DEBUG) config.setLogLevel(LogLevel.VERBOSE)
        AdTrace.onCreate(config)

        registerActivityLifecycleCallbacks(AdTraceLifecycleCallbacks())


        //observe network connectivity
        ReactiveNetwork().observeNetworkConnectivity(this).onEach { connection ->
            hasInternetConnection = connection.available
            Logger.d("Has connection ? -> ${connection.available}")
        }.launchIn(CoroutineScope(Dispatchers.Default))
    }

    inner class AdTraceLifecycleCallbacks: ActivityLifecycleCallbacks {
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