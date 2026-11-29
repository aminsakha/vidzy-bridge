package ir.kidzyland.story

import android.animation.ValueAnimator
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.components.dialog.AppUpdateDialog
import ir.kidzyland.core.ui.components.dialog.FeatureUnavailableDialog
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.toast.ParandeToastHost
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.navigation.ParandeNavigation

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var pendingLink by mutableStateOf<String?>(null)
    private var showStartupVideo by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) receiveLink(intent)
        showStartupVideo =
            pendingLink == null && !hasOpenedActivity && savedInstanceState == null &&
                    intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_LAUNCHER) &&
                    animationsEnabled()
        hasOpenedActivity = true
        viewModel.initialize()
        enableEdgeToEdge()
        setContent {
            ProvideParandeTheme {
                val colors = ParandeTheme.colors
                LaunchedEffect(colors.surfaceBackground, colors.borderDefault) {
                    configureSystemBars(
                        backgroundColor = colors.surfaceBackground,
                        borderColor = colors.borderDefault,
                    )
                }
                // Comment out this line to skip the startup video during testing.
                if (showStartupVideoSplash()) return@ProvideParandeTheme
                if (viewModel.isInitializing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.surfaceBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeLoadingIndicator()
                    }
                    return@ProvideParandeTheme
                }
                if (!viewModel.isAppAccessEnabled) {
                    FeatureUnavailableDialog(onBack = ::finish)
                    return@ProvideParandeTheme
                }
                val appUpdate = viewModel.appUpdate
                val updateUrl = appUpdate?.updateUrl(BuildConfig.FLAVOR)
                if (appUpdate != null && updateUrl != null) {
                    AppUpdateDialog(
                        title = appUpdate.title,
                        description = appUpdate.description,
                        newFeatures = appUpdate.newFeatures,
                        canDismiss = !appUpdate.isForceUpdate,
                        onUpdate = { openAppUpdate(updateUrl) },
                        onDismiss = viewModel::dismissAppUpdate,
                    )
                    if (appUpdate.isForceUpdate) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(colors.surfaceBackground)
                        )
                        return@ProvideParandeTheme
                    }
                }
                ParandeToastHost {
                    ParandeNavigation(
                        pendingLink = pendingLink,
                        onLinkHandled = { url ->
                            if (pendingLink == url) pendingLink = null
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    @Composable
    private fun showStartupVideoSplash(): Boolean {
        if (!showStartupVideo) return false
        StartupVideoSplash(
            environment = viewModel.splashEnvironment,
            onFinished = { showStartupVideo = false },
        )
        return true
    }

    private fun openAppUpdate(url: String) {
        val uri = url.toUri()
        val storePackage = when (uri.scheme) {
            "bazaar" -> "com.farsitel.bazaar"
            "myket" -> "ir.mservices.market"
            else -> null
        }
        val updateIntent = Intent(Intent.ACTION_VIEW, uri).setPackage(storePackage)
        if (runCatching { startActivity(updateIntent) }.isSuccess) viewModel.dismissAppUpdate()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveLink(intent)
    }

    private fun receiveLink(intent: Intent) {
        val link = if (intent.action == Intent.ACTION_VIEW) {
            intent.dataString
        } else {
            intent.getStringExtra(NOTIFICATION_LINK_EXTRA)
        }
        if (!link.isNullOrBlank()) {
            intent.removeExtra(NOTIFICATION_LINK_EXTRA)
            showStartupVideo = false
            pendingLink = link
        }
    }

    private fun animationsEnabled(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ValueAnimator.areAnimatorsEnabled()
        } else {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }

    private fun configureSystemBars(backgroundColor: Color, borderColor: Color) {
        val darkBackground = backgroundColor.luminance() < 0.5f
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(), Color.Transparent.toArgb(),
            ) { darkBackground },
            navigationBarStyle = SystemBarStyle.auto(
                Color.Transparent.toArgb(), borderColor.toArgb(),
            ) { darkBackground },
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    companion object {
        internal const val NOTIFICATION_LINK_EXTRA = "Link"
        private var hasOpenedActivity = false
    }
}
