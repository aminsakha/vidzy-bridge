package ir.vidzy.app

import android.Manifest
import android.app.Activity
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.checkconnectivity.CheckConnectivityModule
import dagger.hilt.android.HiltAndroidApp
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import ir.kidzy.logger.Logger
import ir.vidzy.app.env.VidzyEnvironmentProduction
import ir.vidzy.app.env.VidzyEnvironmentSandbox
import ir.vidzy.app.util.DeveloperToolsNotifier
import ir.vidzy.data.preferences.VidzyPreferences
import ir.vidzy.data.runtime.EnvironmentType
import ir.vidzy.data.runtime.RuntimeConfig
import javax.inject.Inject


@HiltAndroidApp
class VidzyApp : Application() {

    @Inject lateinit var vidzyPreferences: VidzyPreferences

    override fun onCreate() {
        super.onCreate()

        CheckConnectivityModule.initialize(applicationContext)

        RuntimeConfig.initialize(
            context = this,
            preferences = vidzyPreferences,
            productionEnv = VidzyEnvironmentProduction(BuildConfig.MARKET_PAGE),
            sandboxEnv = VidzyEnvironmentSandbox(BuildConfig.MARKET_PAGE),
            defaultEnvironment = EnvironmentType.PRODUCTION,
        )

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
