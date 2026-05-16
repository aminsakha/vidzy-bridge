package ir.kidzyland.core.ui.components.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme

internal object ParandeButtonDefaults {
    @Composable
    fun buttonColors(style: ParandeButtonStyle, enabled: Boolean): ResolvedParandeButtonColors {
        val colors = ParandeTheme.colors

        if (!enabled) {
            return when (style) {
                is ParandeButtonStyle.Filled ->
                    ResolvedParandeButtonColors(
                        background = SolidColor(colors.surfaceDisable),
                        contentColor = colors.onSurfaceDisable,
                        borderColor = colors.borderButton,
                    )

                is ParandeButtonStyle.Tonal,
                is ParandeButtonStyle.Outline ->
                    ResolvedParandeButtonColors(
                        background = SolidColor(Color.Transparent),
                        contentColor = colors.textDisable,
                        borderColor = colors.textDisable,
                    )

                is ParandeButtonStyle.Icon -> {
                    ResolvedParandeButtonColors(
                        background = SolidColor(Color.Transparent),
                        contentColor = colors.surfaceDisable,
                        borderColor = Color.Transparent,
                    )
                }
            }
        }

        return when (style) {
            ParandeButtonStyle.Filled.Primary ->
                ResolvedParandeButtonColors(
                    background =
                        Brush.verticalGradient(listOf(colors.brandSecondary, colors.brandPrimary)),
                    contentColor = colors.onBrandSecondary,
                    borderColor = colors.borderButton,
                )

            ParandeButtonStyle.Filled.Secondary ->
                ResolvedParandeButtonColors(
                    background =
                        Brush.verticalGradient(
                            listOf(colors.brandSecondary, colors.secondaryContainer)
                        ),
                    contentColor = colors.onBrandSecondary,
                    borderColor = colors.borderButton,
                )

            ParandeButtonStyle.Filled.Error ->
                ResolvedParandeButtonColors(
                    background = SolidColor(colors.error),
                    contentColor = colors.onError,
                    borderColor = colors.borderButton,
                )

            ParandeButtonStyle.Filled.Success ->
                ResolvedParandeButtonColors(
                    background = SolidColor(colors.success),
                    contentColor = colors.onSuccess,
                    borderColor = colors.borderButton,
                )

            ParandeButtonStyle.Tonal.Enabled ->
                ResolvedParandeButtonColors(
                    background = SolidColor(colors.primaryContainer),
                    contentColor = colors.brandPrimary,
                    borderColor = colors.borderButton,
                )

            ParandeButtonStyle.Tonal.Active ->
                ResolvedParandeButtonColors(
                    background = SolidColor(colors.tertiary),
                    contentColor = colors.brandPrimary,
                    borderColor = colors.borderButton,
                    hasShadow = true,
                )

            ParandeButtonStyle.Outline.Primary ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.brandPrimary,
                    borderColor = colors.brandPrimary,
                )

            ParandeButtonStyle.Outline.Secondary ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.brandSecondary,
                    borderColor = colors.brandSecondary,
                )

            ParandeButtonStyle.Outline.Error ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.error,
                    borderColor = colors.error,
                )

            ParandeButtonStyle.Outline.Success ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.success,
                    borderColor = colors.success,
                )

            ParandeButtonStyle.Icon.Error ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.error,
                    borderColor = Color.Transparent,
                )

            ParandeButtonStyle.Icon.Primary ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.brandPrimary,
                    borderColor = Color.Transparent,
                )

            ParandeButtonStyle.Icon.Secondary ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.brandSecondary,
                    borderColor = Color.Transparent,
                )

            ParandeButtonStyle.Icon.Success ->
                ResolvedParandeButtonColors(
                    background = SolidColor(Color.Transparent),
                    contentColor = colors.success,
                    borderColor = Color.Transparent,
                )
        }
    }
}

enum class ParandeButtonSpec(val buttonHeight: Dp, val iconHeight: Dp) {
    Small(buttonHeight = 32.dp, iconHeight = 12.dp),
    Medium(buttonHeight = 40.dp, iconHeight = 16.dp),
    Large(buttonHeight = 48.dp, iconHeight = 20.dp),
    Giant(buttonHeight = 56.dp, iconHeight = 24.dp);

    val textStyle: TextStyle
        @Composable
        get() =
            when (this) {
                Small,
                Medium -> ParandeTheme.typography.labelSmall
                Large -> ParandeTheme.typography.labelMedium
                Giant -> ParandeTheme.typography.labelLarge
            }
}

sealed interface ParandeButtonStyle {
    sealed interface Text : ParandeButtonStyle

    sealed interface Filled : Text {
        data object Secondary : Filled

        data object Primary : Filled

        data object Error : Filled

        data object Success : Filled
    }

    sealed interface Tonal : Text {
        data object Enabled : Tonal

        data object Active : Tonal
    }

    sealed interface Outline : Text {
        data object Primary : Outline

        data object Secondary : Outline

        data object Error : Outline

        data object Success : Outline
    }

    sealed interface Icon : ParandeButtonStyle {
        data object Primary : Icon

        data object Secondary : Icon

        data object Error : Icon

        data object Success : Icon
    }
}

@Immutable
internal data class ResolvedParandeButtonColors(
    val background: Brush,
    val contentColor: Color,
    val borderColor: Color = Color.Unspecified,
    val hasShadow: Boolean = false,
)
