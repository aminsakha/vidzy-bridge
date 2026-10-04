package ir.vidzy.tv.mainActivity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.component.SideNavigationDrawer
import ir.vidzy.tv.common.component.dialogs.FeatureDisableDialog
import ir.vidzy.tv.common.component.toast.ToastDispatcher
import ir.vidzy.tv.common.component.toast.ToastProvider
import ir.vidzy.tv.common.component.toast.ToastState
import ir.vidzy.tv.common.ext.getAvailableStore
import ir.vidzy.tv.common.ext.onDataComposable
import ir.vidzy.tv.common.ext.openAppPageInMarket
import ir.vidzy.tv.common.navigation.MainNavHost
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.deeplink.HandleDeepLink
import ir.vidzy.tv.mainActivity.component.UpdateDialog
import javax.inject.Inject
import kotlin.system.exitProcess

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var toastDispatcher: ToastDispatcher
    private val mainViewModel: MainViewModel by viewModels()

    companion object {
        private const val CRASH_STACKTRACE_EXTRA = "crashStacktraceExtra"
        private const val CRASH_TITLE_EXTRA = "crashTitleExtra"

        fun createCrashIntent(context: Context, title: String, stacktrace: String): Intent {
            val intent = Intent(context, MainActivity::class.java)
            intent.putExtra(CRASH_TITLE_EXTRA, title)
            intent.putExtra(CRASH_STACKTRACE_EXTRA, stacktrace)
            return intent
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainViewModel.onLaunch()
        setContent {
            ProvideVidzyTheme {
                val toastState = remember { ToastState() }
                val navController = rememberNavController()
                val state by mainViewModel.uiState.collectAsStateWithLifecycle()

                val locals =
                    buildList {
                        add(LocalNavigation provides navController)
                        add(LocalToast provides toastState)
                    }
                        .toTypedArray()

                CompositionLocalProvider(values = locals) {
                    HandleDeepLink(intent)
                    val toast = LocalToast.current

                    LaunchedEffect(Unit) { toastDispatcher.events.collect { toast.showToast(it) } }

                    Box {
                        ToastProvider(toastState) { SideNavigationDrawer { MainNavHost() } }
                        state.updateReadyState.onDataComposable { update ->
                            if (update.isUpdateReady) {
                                UpdateDialog(
                                    newFeatures = update.newFeatures,
                                    onUpdateClick = {
                                        openAppPageInMarket(
                                            packageName = BuildConfig.APPLICATION_ID,
                                            link = update.link,
                                            storeType = getAvailableStore(),
                                        )
                                    },
                                    onDeniedClick = {
                                        if (update.isForceUpdate) finish()
                                        else mainViewModel.goneUpdateDialog()
                                    },
                                )
                            }
                        }

                        if (!state.appAccessEnabled) {
                            FeatureDisableDialog(
                                title = stringResource(R.string.enter_feature_disabled_dialog_text),
                                buttonText = stringResource(R.string.close_app_button),
                                onDismissRequest = { finish() }
                            )
                        }
                    }
                }
                intent.extras?.apply {
                    val title = getString(CRASH_TITLE_EXTRA)
                    val stacktrace = getString(CRASH_STACKTRACE_EXTRA)
                    if (!TextUtils.isEmpty(title) && !TextUtils.isEmpty(stacktrace)) {
                        navController.navigate(Screen.Crash.withArg(title!!, stacktrace!!))
                    }
                }
            }
        }

        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                val intent =
                    createCrashIntent(
                        this@MainActivity,
                        throwable.toString(),
                        getStackTrace(throwable),
                    )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            exitProcess(0)
        }
    }

    private fun getStackTrace(throwable: Throwable): String {
        val stack = throwable.stackTrace
        val report = StringBuffer()
        for (item in stack) {
            report.append(item.toString())
            report.append("\r\n")
        }
        return report.toString()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
