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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.components.toast.ParandeToastHost
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.story.navigation.ParandeNavigation
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var preferences: StoryPreferences

    private val splashExitAnimator = SplashExitAnimator()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setOnExitAnimationListener { splash ->
            configureSystemBars(
                Color(getColor(R.color.splash_background)),
                Color(getColor(R.color.splash_border)),
            )
            splashExitAnimator.animate(
                splash,
                skipAnimation = savedInstanceState != null || isFinishing ||
                    !lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED),
            )
        }
        enableEdgeToEdge()
        setContent {
            ProvideParandeTheme {
                val colors = ParandeTheme.colors
                LaunchedEffect(colors.surfaceBackground, colors.borderDefault) {
                    configureSystemBars(colors.surfaceBackground, colors.borderDefault)
                }
                ParandeToastHost {
                    ParandeNavigation(
                        preferences = preferences,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    override fun onStop() {
        splashExitAnimator.cancel()
        super.onStop()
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
}
