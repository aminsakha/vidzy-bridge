package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.valentinilk.shimmer.LocalShimmerTheme
import com.valentinilk.shimmer.defaultShimmerTheme

private val parandeShimmerTheme =
    defaultShimmerTheme.copy(
        blendMode = BlendMode.SrcIn,
        shaderColors =
            listOf(
                DefaultParandeColors.surfaceDisable,
                DefaultParandeColors.surfaceCard,
                DefaultParandeColors.surfaceDisable,
            ),
    )

/** Entry point for Compose tokens in Parande app. */
@Composable
fun ProvideParandeTheme(
    content: @Composable () -> Unit,
) {
    val typography = parandeDefaultTypography()

    CompositionLocalProvider(
        LocalParandeColors provides DefaultParandeColors,
        LocalParandeTypography provides typography,
        LocalShimmerTheme provides parandeShimmerTheme,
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
