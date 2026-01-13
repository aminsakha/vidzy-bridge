package ir.kidzyland.story

import android.app.Activity
import android.app.Application
import android.os.Bundle
import io.adtrace.sdk.AdTrace
import io.adtrace.sdk.AdTraceConfig
import io.adtrace.sdk.LogLevel
import dagger.hilt.android.HiltAndroidApp
import ir.kidzy.logger.Logger
import ir.kidzyland.connectivitymanager.CheckConnectivityModule
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.runtime.EnvironmentType
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.story.env.ParandeEnvironmentProduction
import ir.kidzyland.story.env.ParandeEnvironmentSandbox
import ir.kidzyland.story.util.DeveloperToolsNotifier
import ir.kidzyland.story.view.utils.extension.ImageSize
import ir.kidzyland.story.view.utils.extension.getImageSizeBaseOnDensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.beryukhov.reactivenetwork.ReactiveNetwork
import javax.inject.Inject

@HiltAndroidApp
class App : Application() {

    companion object {
        var isApplicationUp = false
        var imageSize = ImageSize.ACTUAL

        const val isPlayStoreVersion = BuildConfig.FLAVOR == "playstore"
    }

    @Inject
    lateinit var storyPreferences: StoryPreferences

    override fun onCreate() {
        super.onCreate()

        val marketPage = resolveMarketPage()
        val sandboxEnv = ParandeEnvironmentSandbox(marketPage)
        val productionEnv = ParandeEnvironmentProduction(marketPage)

        RuntimeConfig.initialize(
            context = applicationContext,
            preferences = storyPreferences,
            productionEnv = productionEnv,
            sandboxEnv = sandboxEnv,
            defaultEnvironment = if (BuildConfig.DEBUG) {
                EnvironmentType.SANDBOX
            } else {
                EnvironmentType.PRODUCTION
            },
        )

        CheckConnectivityModule.initialize(applicationContext)
        imageSize = getImageSizeBaseOnDensity(this)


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

    private fun resolveMarketPage(): String {
        return when (BuildConfig.FLAVOR) {
            "bazaar" -> "https://cafebazaar.ir/app/ir.kidzyland.story"
            "myket" -> "https://myket.ir/app/ir.kidzyland.story"
            "podbox" -> "https://podspace.pod.ir/nzh/drive/downloadFile?hash=P8YUN9RN52PY9LRE"
            "playstore" -> "https://play.google.com/store/apps/details?id=ir.kidzyland.story"
            "direct" -> "https://podspace.pod.ir/api/files/T91DDTQJIY1CKETG"
            else -> "https://cafebazaar.ir/app/ir.kidzyland.story"
        }
    }
}
