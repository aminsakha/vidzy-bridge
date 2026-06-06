package ir.vidzy.tv

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import ir.vidzy.tv.coreUi.component.SideNavigationDrawer
import ir.vidzy.tv.coreUi.component.toast.ToastDispatcher
import ir.vidzy.tv.coreUi.component.toast.ToastProvider
import ir.vidzy.tv.coreUi.component.toast.ToastState
import ir.vidzy.tv.coreUi.navigation.MainNavHost
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.LocalToast
import ir.vidzy.tv.coreUi.util.deeplink.HandleDeepLink
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var toastDispatcher: ToastDispatcher
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainViewModel.onLaunch()
        setContent {
            val toastState = remember { ToastState() }
            val navController = rememberNavController()

            val locals =
                buildList {
                        add(LocalNavigation provides navController)
                        add(LocalLayoutDirection provides LayoutDirection.Rtl)
                        add(LocalToast provides toastState)
                    }
                    .toTypedArray()

            CompositionLocalProvider(values = locals) {
                HandleDeepLink(intent)
                ToastProvider(toastState) {
                    val toast = LocalToast.current
                    LaunchedEffect(Unit) {
                        toastDispatcher.events.collect { message -> toast.showToast(message) }
                    }
                    SideNavigationDrawer { MainNavHost() }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}
