package ir.kidzyland.story.feature.crashrecovery

import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.util.Log
import ir.kidzyland.story.BuildConfig
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.system.exitProcess

internal class CrashRecoveryHandler private constructor(
    private val application: Application,
    private val previousHandler: Thread.UncaughtExceptionHandler,
) : Thread.UncaughtExceptionHandler, Application.ActivityLifecycleCallbacks {
    private val handlingCrash = AtomicBoolean(false)
    private val startedActivities = AtomicInteger()

    override fun uncaughtException(thread: Thread, error: Throwable) {
        if (!handlingCrash.compareAndSet(false, true)) return

        try {
            if (startedActivities.get() > 0 && claimRecoveryAttempt()) {
                val metadata = runCatching { crashMetadata(error) }.onFailure { failure ->
                    if (BuildConfig.DEBUG) {
                        Log.w(CrashRecoveryActivity.CRASH_REPORT_TAG, "Crash metadata capture failed: ${failure.javaClass.simpleName}")
                    }
                }.getOrNull()
                application.startActivity(
                    CrashRecoveryActivity.createIntent(application, Process.myPid(), metadata)
                )
            }
        } catch (_: Throwable) {
        } finally {
            try {
                previousHandler.uncaughtException(thread, error)
            } finally {
                Process.killProcess(Process.myPid())
                exitProcess(1)
            }
        }
    }

    private fun crashMetadata(error: Throwable): Bundle {
        val timestamp = System.currentTimeMillis()
        val context = CrashReportContext.snapshot()
        return Bundle().apply {
            CrashDiagnostics.collect(error).forEach { (key, value) ->
                putString(key, value)
            }
            putLong("timestamp_ms", timestamp)
            putString("app_version", BuildConfig.VERSION_NAME)
            putInt("app_version_code", BuildConfig.VERSION_CODE)
            putString("app_flavor", BuildConfig.FLAVOR)
            putBoolean("debug_build", BuildConfig.DEBUG)
            putString("android_version", Build.VERSION.RELEASE)
            putString("device_architecture", Build.SUPPORTED_ABIS.firstOrNull())
            putBoolean("is_fatal", true)
            putString("screen", context.screen)
            putString("breadcrumbs", context.breadcrumbs.joinToString("\n"))
        }
    }

    private fun claimRecoveryAttempt(): Boolean {
        val marker = File(application.cacheDir, "crash-recovery-attempt")
        val now = System.currentTimeMillis()
        val previousAttempt = marker.lastModified()
        if (previousAttempt > 0L && now - previousAttempt in 0L until RECOVERY_INTERVAL_MS) {
            return false
        }
        if (!marker.exists() && !marker.createNewFile()) return false
        return marker.setLastModified(now)
    }

    override fun onActivityStarted(activity: Activity) {
        startedActivities.incrementAndGet()
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivities.decrementAndGet()
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    companion object {
        private const val RECOVERY_INTERVAL_MS = 30_000L
        private const val RECOVERY_PROCESS_SUFFIX = ":crash_recovery"

        fun isRecoveryProcess(application: Application): Boolean {
            val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Application.getProcessName()
            } else {
                application.getSystemService(ActivityManager::class.java)
                    ?.runningAppProcesses?.firstOrNull { it.pid == Process.myPid() }?.processName
            }
            return processName == application.packageName + RECOVERY_PROCESS_SUFFIX
        }

        fun install(application: Application) {
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler() ?: return
            if (previousHandler is CrashRecoveryHandler) return
            val handler = CrashRecoveryHandler(application, previousHandler)
            application.registerActivityLifecycleCallbacks(handler)
            Thread.setDefaultUncaughtExceptionHandler(handler)
        }
    }
}
