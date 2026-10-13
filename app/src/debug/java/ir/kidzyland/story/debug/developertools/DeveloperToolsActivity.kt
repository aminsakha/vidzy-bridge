package ir.kidzyland.story.debug.developertools

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Action
import ir.kidzyland.story.debug.developertools.DeveloperToolsContract.Effect
import ir.kidzyland.story.debug.developertools.util.copyDebugText
import ir.kidzyland.story.debug.developertools.util.readDebugClipboard
import kotlinx.serialization.Serializable

@Serializable
internal data object SettingsRoute : NavKey
@Serializable
internal data object LogsRoute : NavKey
@Serializable
internal data class LogDetailsRoute(val id: String) : NavKey

@AndroidEntryPoint
class DeveloperToolsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideParandeTheme {
                val colors = ParandeTheme.colors
                val typography = ParandeTheme.typography
                MaterialExpressiveTheme(
                    colorScheme = expressiveLightColorScheme().copy(
                        primary = colors.brandPrimary, onPrimary = colors.onBrandPrimary,
                        primaryContainer = colors.primaryContainer,
                        onPrimaryContainer = colors.onPrimaryContainer,
                        secondary = colors.brandSecondary, onSecondary = colors.onBrandSecondary,
                        surface = colors.surfaceBackground, onSurface = colors.textOnSurface,
                        surfaceContainer = colors.surface, outline = colors.borderDefault,
                        error = colors.error,
                    ),
                    typography = Typography(
                        titleLarge = typography.titleLarge, titleMedium = typography.titleMedium,
                        bodyLarge = typography.bodyLarge, bodyMedium = typography.bodyMedium,
                        labelLarge = typography.labelLarge, labelMedium = typography.labelSmall,
                    ),
                ) {
                    ParandeToastHost {
                        val backStack = rememberNavBackStack(SettingsRoute)
                        val viewModel: DeveloperToolsViewModel = hiltViewModel()
                        val toast = LocalParandeToastHost.current
                        val onBack = {
                            if (backStack.size > 1) backStack.removeLastOrNull() else finish()
                            Unit
                        }
                        CollectSideEffect(viewModel.sideEffect) { effect ->
                            when (effect) {
                                Effect.Back -> onBack()
                                Effect.OpenLogs -> if (backStack.lastOrNull() == SettingsRoute) backStack.add(LogsRoute)
                                is Effect.OpenLog -> if (backStack.lastOrNull() == LogsRoute) backStack.add(LogDetailsRoute(effect.id))
                                Effect.Restart -> restartApp()
                                Effect.Paste -> viewModel.onAction(Action.RefreshTokenChanged(readDebugClipboard()))
                                is Effect.Copy -> {
                                    copyDebugText(effect.text)
                                    toast.show(UiText.StringResource(R.string.dev_done), ParandeTopToastType.Success)
                                }
                                is Effect.Message -> toast.show(effect.text,
                                    if (effect.isError) ParandeTopToastType.Error else ParandeTopToastType.Success)
                            }
                        }
                        NavDisplay(
                            modifier = Modifier.fillMaxSize().background(colors.surfaceBackground)
                                .safeDrawingPadding(),
                            backStack = backStack,
                            onBack = onBack,
                            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
                            entryProvider = entryProvider {
                                entry<SettingsRoute> { DeveloperToolsScreenRoot(it, viewModel) }
                                entry<LogsRoute> { DeveloperToolsScreenRoot(it, viewModel) }
                                entry<LogDetailsRoute> { DeveloperToolsScreenRoot(it, viewModel) }
                            },
                        )
                    }
                }
            }
        }
    }

    private fun restartApp() {
        val launchIntent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        val component = launchIntent.component ?: return
        startActivity(Intent.makeRestartActivityTask(component))
        Runtime.getRuntime().exit(0)
    }
}
