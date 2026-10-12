package ir.kidzyland.story

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.components.toast.ParandeToastHost
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.navigation.ParandeNavigation

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideParandeTheme {
                val colors = ParandeTheme.colors
                LaunchedEffect(colors.surfaceBackground, colors.borderDefault) {
                    val darkBackground = colors.surfaceBackground.luminance() < 0.5f
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            Color.Transparent.toArgb(), Color.Transparent.toArgb(),
                        ) { darkBackground },
                        navigationBarStyle = SystemBarStyle.auto(
                            // Dark fallback for API 24–25, which cannot display dark navigation icons.
                            Color.Transparent.toArgb(), colors.borderDefault.toArgb(),
                        ) { darkBackground },
                    )
                    // App surfaces provide contrast; keep three-button navigation transparent.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        window.isNavigationBarContrastEnforced = false
                    }
                }
                ParandeToastHost {
                    ParandeNavigation(
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
