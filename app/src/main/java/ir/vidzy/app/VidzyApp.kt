package ir.vidzy.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.checkconnectivity.CheckConnectivityModule
import dagger.hilt.android.HiltAndroidApp
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import ir.kidzy.logger.Logger
import ir.vidzy.app.util.extension.ImageSize
import ir.vidzy.app.util.extension.getImageSizeBaseOnDensity


@HiltAndroidApp
class VidzyApp : Application() {

    companion object {
        var imageSize = ImageSize.ACTUAL
    }

    override fun onCreate() {
        super.onCreate()

        CheckConnectivityModule.initialize(applicationContext)


        val environment = if (BuildConfig.DEBUG) {
            AdTraceConfig.ENVIRONMENT_SANDBOX
        } else {
            AdTraceConfig.ENVIRONMENT_PRODUCTION
        }
        val config = AdTraceConfig(this, BuildConfig.ADTRACE_KEY, environment)
        config.setAppSecret(1, 8281610733, 5165093853, 414281840, 3765619044)
        config.setEventBufferingEnabled(true)
        config.setPlayStoreKidsAppEnabled(BuildConfig.FLAVOR == "playstore")
        if (BuildConfig.DEBUG) config.setLogLevel(LogLevel.VERBOSE)
        AdTrace.onCreate(config)

        registerActivityLifecycleCallbacks(AdTraceLifecycleCallbacks())
    }

    inner class AdTraceLifecycleCallbacks : ActivityLifecycleCallbacks {
        override fun onActivityCreated(p0: Activity, p1: Bundle?) {
            Logger.d("AdTraceLifecycleCallbacks : onActivityCreated")
        }

        override fun onActivityStarted(p0: Activity) {
            Logger.d("AdTraceLifecycleCallbacks : onActivityStarted")
        }

        override fun onActivityResumed(activity: Activity) {
            AdTrace.onResume()
        }

        override fun onActivityPaused(activity: Activity) {
            AdTrace.onPause()
        }

        override fun onActivityStopped(p0: Activity) {
            Logger.d("AdTraceLifecycleCallbacks : onActivityStopped")
        }

        override fun onActivitySaveInstanceState(p0: Activity, p1: Bundle) {
            Logger.d("AdTraceLifecycleCallbacks : onActivitySaveInstanceState")
        }

        override fun onActivityDestroyed(p0: Activity) {
            Logger.d("AdTraceLifecycleCallbacks : onActivityDestroyed")
        }
    }


}