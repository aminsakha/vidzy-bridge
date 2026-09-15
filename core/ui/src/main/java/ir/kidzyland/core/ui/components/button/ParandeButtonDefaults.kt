package ir.kidzyland.core.ui.components.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme

enum class ParandeButtonStyle {
    Filled,
    Outline,
    Text,
}

enum class ParandeButtonColor {
    Primary,
    Secondary,
    Tertiary,
    Error,
    Success,
}

enum class ParandeButtonSize(
    internal val height: Dp,
    internal val horizontalPadding: Dp,
    internal val contentSpacing: Dp,
    internal val iconSize: Dp,
    internal val iconGlyphSize: Dp,
    internal val cornerRadius: Dp,
) {
    Tiny(24.dp, 8.dp, 8.dp, 20.dp, 12.dp, 6.dp),
    Small(32.dp, 8.dp, 8.dp, 24.dp, 16.dp, 8.dp),
    Medium(40.dp, 8.dp, 8.dp, 24.dp, 16.dp, 10.dp),
    Large(48.dp, 8.dp, 8.dp, 32.dp, 20.dp, 10.dp);

    internal val textStyle: TextStyle
        @Composable
        get() =
            when (this) {
                Tiny -> ParandeTheme.typography.labelTiny
                Small,
                Medium -> ParandeTheme.typography.labelSmall
                Large -> ParandeTheme.typography.labelMedium
            }

    internal val iconButtonHorizontalPadding: Dp
        get() = (height - iconSize) / 2
}

internal object ParandeButtonDefaults {
    @Composable
    fun colors(
        style: ParandeButtonStyle,
        color: ParandeButtonColor,
        enabled: Boolean,
    ): ResolvedParandeButtonColors {
        val colors = ParandeTheme.colors

        if (!enabled) {
            return when (style) {
                ParandeButtonStyle.Filled ->
                    ResolvedParandeButtonColors(
                        container = colors.surfaceDisable,
                        content = colors.onSurfaceDisable,
                        border = colors.borderDisabled,
                    )

                ParandeButtonStyle.Outline ->
                    ResolvedParandeButtonColors(
                        container = colors.surfaceCard,
                        content = colors.onSurfaceDisable,
                        border = colors.borderDisabled,
                    )

                ParandeButtonStyle.Text ->
                    ResolvedParandeButtonColors(
                        container = Color.Transparent,
                        content = colors.onSurfaceDisable,
                        border = Color.Transparent,
                    )
            }
        }

        val semanticColor =
            when (color) {
                ParandeButtonColor.Primary -> colors.brandPrimary
                ParandeButtonColor.Secondary -> colors.brandSecondary
                ParandeButtonColor.Tertiary -> colors.tertiary
                ParandeButtonColor.Error -> colors.error
                ParandeButtonColor.Success -> colors.success
            }
        val onSemanticColor =
            when (color) {
                ParandeButtonColor.Primary -> colors.onBrandPrimary
                ParandeButtonColor.Secondary -> colors.onBrandSecondary
                ParandeButtonColor.Tertiary -> colors.onTertiary
                ParandeButtonColor.Error -> colors.onError
                ParandeButtonColor.Success -> colors.onSuccess
            }

        return when (style) {
            ParandeButtonStyle.Filled ->
                ResolvedParandeButtonColors(
                    container = semanticColor,
                    content = onSemanticColor,
                    border = colors.borderDefault,
                )

            ParandeButtonStyle.Outline ->
                ResolvedParandeButtonColors(
                    container = colors.surfaceCard,
                    content = semanticColor,
                    border = semanticColor,
                )

            ParandeButtonStyle.Text ->
                ResolvedParandeButtonColors(
                    container = Color.Transparent,
                    content = semanticColor,
                    border = Color.Transparent,
                )
        }
    }
}

@Immutable
internal data class ResolvedParandeButtonColors(
    val container: Color,
    val content: Color,
    val border: Color,
)
