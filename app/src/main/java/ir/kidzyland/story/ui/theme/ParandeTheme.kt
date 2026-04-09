package ir.kidzyland.story.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection

/**
 * Entry point for Compose tokens in Parande app.
 */
@Composable
fun ProvideParandeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) parandeDarkColors() else parandeLightColors()
    val typography = parandeDefaultTypography()

    CompositionLocalProvider(
        LocalParandeColors provides colors,
        LocalParandeTypography provides typography,
        LocalLayoutDirection provides LayoutDirection.Rtl,
        content = content,
    )
}

object ParandeTheme {
    val colors: ParandeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalParandeColors.current

    val typography: ParandeTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalParandeTypography.current
}
