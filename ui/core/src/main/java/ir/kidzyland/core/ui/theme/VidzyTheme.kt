package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Composable
fun ProvideVidzyTheme(content: @Composable () -> Unit) {
    val colors = LightVidzyColors
    val typography = vidzyTypography()

    CompositionLocalProvider(
        LocalVidzyColors provides colors,
        LocalVidzyTypography provides typography,
        LocalLayoutDirection provides LayoutDirection.Rtl,
        content = content,
    )
}

object VidzyTheme {
    val colors: VidzyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalVidzyColors.current

    val typography: VidzyTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalVidzyTypography.current
}
