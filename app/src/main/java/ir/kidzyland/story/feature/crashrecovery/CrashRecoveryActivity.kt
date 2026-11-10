package ir.kidzyland.story.feature.crashrecovery

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.data.runtime.RuntimeConfig
import ir.kidzyland.data.source.local.EnvironmentLocalDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.usecases.base_info.ReportClientMessageUseCase
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.MainActivity
import ir.kidzyland.story.di.ApplicationScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class CrashRecoveryActivity : ComponentActivity() {
    @Inject lateinit var environmentLocalDataSource: Lazy<EnvironmentLocalDataSource>
    @Inject lateinit var reportClientMessage: Lazy<ReportClientMessageUseCase>
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    private var isRestarting by mutableStateOf(false)
    private var restartFailed by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val metadata = intent.getBundleExtra(EXTRA_CRASH_METADATA)
            if (metadata != null) reportCrash(metadata)
            else if (BuildConfig.DEBUG) Log.w(CRASH_REPORT_TAG, "Recovery opened without crash metadata")
        }
        intent.removeExtra(EXTRA_CRASH_METADATA)
        enableEdgeToEdge()
        setContent {
            ProvideParandeTheme {
                CrashRecoveryScreen(
                    isRestarting = isRestarting,
                    restartFailed = restartFailed,
                    onRestart = ::restartApp,
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun reportCrash(report: Bundle) {
        applicationScope.launch {
            try {
                if (BuildConfig.DEBUG) Log.d(CRASH_REPORT_TAG, "Sending POST /api/client-message")
                RuntimeConfig.initialize(environmentLocalDataSource.get())
                val metadata = report.keySet().associateWith { report[it] }
                when (val result = reportClientMessage.get()(ReportClientMessageUseCase.APP_CRASH, metadata)) {
                    is Result.Success ->
                        if (BuildConfig.DEBUG) Log.d(CRASH_REPORT_TAG, "Crash report accepted")
                    is Result.Error ->
                        if (BuildConfig.DEBUG) {
                            Log.w(CRASH_REPORT_TAG, "Crash report failed: ${result.error.javaClass.simpleName}")
                        }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (BuildConfig.DEBUG) {
                    Log.w(CRASH_REPORT_TAG, "Crash report could not be sent: ${error.javaClass.simpleName} at ${error.stackTrace.firstOrNull()}")
                }
            }
        }
    }

    private fun restartApp() {
        if (isRestarting) return
        isRestarting = true
        restartFailed = false

        lifecycleScope.launch {
            try {
                val crashedPid = intent.getIntExtra(EXTRA_CRASHED_PID, -1)
                if (waitForProcessExit(crashedPid)) {
                    if (!lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) return@launch
                    startActivity(
                        Intent(this@CrashRecoveryActivity, MainActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )
                    finishAndRemoveTask()
                } else {
                    restartFailed = true
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                restartFailed = true
            } finally {
                isRestarting = false
            }
        }
    }

    private suspend fun waitForProcessExit(crashedPid: Int): Boolean {
        val manager = getSystemService(ActivityManager::class.java)
        return withTimeoutOrNull(PROCESS_EXIT_TIMEOUT_MS.milliseconds) {
            withContext(Dispatchers.IO) {
                while (manager?.runningAppProcesses?.any { it.pid == crashedPid } == true) {
                    delay(PROCESS_EXIT_POLL_MS.milliseconds)
                }
            }
            true
        } == true
    }

    companion object {
        internal const val CRASH_REPORT_TAG = "ParandeCrashReport"
        private const val EXTRA_CRASH_METADATA = "crash_metadata"
        private const val EXTRA_CRASHED_PID = "crashed_pid"
        private const val PROCESS_EXIT_TIMEOUT_MS = 3_000L
        private const val PROCESS_EXIT_POLL_MS = 100L

        internal fun createIntent(context: Context, crashedPid: Int, metadata: Bundle?): Intent =
            Intent(context, CrashRecoveryActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra(EXTRA_CRASHED_PID, crashedPid)
                .putExtra(EXTRA_CRASH_METADATA, metadata)
    }
}
