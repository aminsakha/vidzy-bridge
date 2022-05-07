package ir.vidzy.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import dagger.hilt.android.HiltAndroidApp
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import ir.kidzy.logger.Logger
import ir.vidzy.app.util.extension.ImageSize
import ir.vidzy.app.util.extension.getImageSizeBaseOnDensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.beryukhov.reactivenetwork.ReactiveNetwork


@HiltAndroidApp
class VidzyApp : Application() {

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
        config.setAppSecret(1, 8281610733, 5165093853, 414281840, 3765619044)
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