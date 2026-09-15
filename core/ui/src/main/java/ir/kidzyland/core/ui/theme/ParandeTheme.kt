package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/** Entry point for Compose tokens in Parande app. */
@Composable
fun ProvideParandeTheme(
    content: @Composable () -> Unit,
) {
    val typography = parandeDefaultTypography()

    CompositionLocalProvider(
        LocalParandeColors provides DefaultParandeColors,
        LocalParandeTypography provides typography,
        LocalLayoutDirection provides LayoutDirection.Rtl,
        content = content,
    )
}

object ParandeTheme {
    val colors: ParandeColors
        @Composable @ReadOnlyComposable get() = LocalParandeColors.current

    val typography: ParandeTypography
        @Composable @ReadOnlyComposable get() = LocalParandeTypography.current
}
