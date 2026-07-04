package ir.vidzy.tv.mainActivity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.tv.BuildConfig
import ir.vidzy.tv.common.component.SideNavigationDrawer
import ir.vidzy.tv.common.component.toast.ToastDispatcher
import ir.vidzy.tv.common.component.toast.ToastProvider
import ir.vidzy.tv.common.component.toast.ToastState
import ir.vidzy.tv.common.ext.getAvailableStore
import ir.vidzy.tv.common.ext.onDataComposable
import ir.vidzy.tv.common.ext.openAppPageInMarket
import ir.vidzy.tv.common.navigation.MainNavHost
import ir.vidzy.tv.common.util.LocalNavigation
import ir.vidzy.tv.common.util.LocalToast
import ir.vidzy.tv.common.util.deeplink.HandleDeepLink
import ir.vidzy.tv.mainActivity.component.UpdateDialog
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var toastDispatcher: ToastDispatcher
    private val mainViewModel: MainViewModel by viewModels()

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
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
