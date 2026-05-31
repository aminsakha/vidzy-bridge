package ir.kidzyland.core.ui.components.button

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme

internal object VidzyButtonDefaults {
    @Composable
    fun buttonColors(
        style: VidzyButtonStyle,
        enabled: Boolean,
    ): ResolvedVidzyButtonColors {
        val colors = VidzyTheme.colors

        if (!enabled && style is VidzyButtonStyle.Text) {
            return when (style) {
                is VidzyButtonStyle.Text.Outline ->
                    ResolvedVidzyButtonColors(
                        background = Color.Transparent,
                        contentColor = colors.textDisable,
                        borderColor = colors.borderDisable,
                        borderWidth = 2.dp,
                    )

                else ->
                    ResolvedVidzyButtonColors(
                        background =
                            if (style is VidzyButtonStyle.Text.Filled ||
                                style is VidzyButtonStyle.Text.Tonal
                            ) {
                                colors.surfaceDisable
                            } else {
                                Color.Transparent
                            },
                        contentColor =
                            if (style is VidzyButtonStyle.Text.Filled ||
                                style is VidzyButtonStyle.Text.Tonal
                            ) {
                                colors.onSurfaceDisable
                            } else {
                                colors.textDisable
                            },
                    )
            }
        }

        return when (style) {
            VidzyButtonStyle.Text.Filled.Primary ->
                ResolvedVidzyButtonColors(
                    background = colors.brandPrimary,
                    contentColor = colors.onPrimary,
                )

            VidzyButtonStyle.Text.Filled.Secondary ->
                ResolvedVidzyButtonColors(
                    background = colors.brandSecondary,
                    contentColor = colors.brandPrimary,
                )

            VidzyButtonStyle.Text.Filled.Error ->
                ResolvedVidzyButtonColors(
                    background = colors.error,
                    contentColor = colors.onError,
                )

            VidzyButtonStyle.Text.Filled.Success ->
                ResolvedVidzyButtonColors(
                    background = colors.success,
                    contentColor = colors.onSuccess,
                )

            VidzyButtonStyle.Text.Tonal ->
                ResolvedVidzyButtonColors(
                    background = colors.primaryContainer,
                    contentColor = colors.brandPrimary,
                )

            VidzyButtonStyle.Text.Outline.Primary ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.brandPrimary,
                    borderColor = colors.borderDefault,
                    borderWidth = 2.dp,
                )

            VidzyButtonStyle.Text.Outline.Secondary ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.brandSecondary,
                    borderColor = colors.brandSecondary,
                    borderWidth = 2.dp,
                )

            VidzyButtonStyle.Text.Outline.Error ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.error,
                    borderColor = colors.error,
                    borderWidth = 2.dp,
                )

            VidzyButtonStyle.Text.Outline.Success ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.success,
                    borderColor = colors.success,
                    borderWidth = 2.dp,
                )

            VidzyButtonStyle.Text.Primary ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.brandPrimary,
                )

            VidzyButtonStyle.Text.White ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.textOnPrimary,
                )

            VidzyButtonStyle.Icon.Primary ->
                ResolvedVidzyButtonColors(
                    background = colors.brandPrimary,
                    contentColor = colors.onPrimary,
                )

            VidzyButtonStyle.Icon.Tonal ->
                ResolvedVidzyButtonColors(
                    background = colors.primaryContainer,
                    contentColor = colors.brandPrimary,
                )

            VidzyButtonStyle.Icon.Elevated ->
                ResolvedVidzyButtonColors(
                    background = colors.onPrimary,
                    contentColor = colors.brandPrimary,
                    hasShadow = true,
                )

            VidzyButtonStyle.Icon.NoBack ->
                ResolvedVidzyButtonColors(
                    background = Color.Transparent,
                    contentColor = colors.brandPrimary,
                )
        }
    }
}

enum class VidzyButtonSpec(
    val buttonHeight: Dp,
    val buttonWidth: Dp,
    val buttonRadius: Dp,
    val buttonIconSize: Dp,
    val iconButtonSize: Dp,
    val iconButtonRadius: Dp,
    val iconButtonIconSize: Dp,
) {
    Giant(
        buttonHeight = 56.dp,
        buttonWidth = 170.dp,
        buttonRadius = 12.dp,
        buttonIconSize = 24.dp,
        iconButtonSize = 56.dp,
        iconButtonRadius = 12.dp,
        iconButtonIconSize = 40.dp,
    ),
    Large(
        buttonHeight = 48.dp,
        buttonWidth = 170.dp,
        buttonRadius = 12.dp,
        buttonIconSize = 24.dp,
        iconButtonSize = 48.dp,
        iconButtonRadius = 12.dp,
        iconButtonIconSize = 38.dp,
    ),
    Medium(
        buttonHeight = 40.dp,
        buttonWidth = 170.dp,
        buttonRadius = 10.dp,
        buttonIconSize = 24.dp,
        iconButtonSize = 40.dp,
        iconButtonRadius = 8.dp,
        iconButtonIconSize = 32.dp,
    ),
    Small(
        buttonHeight = 32.dp,
        buttonWidth = 170.dp,
        buttonRadius = 8.dp,
        buttonIconSize = 24.dp,
        iconButtonSize = 32.dp,
        iconButtonRadius = 6.dp,
        iconButtonIconSize = 24.dp,
    ),
    Tiny(
        buttonHeight = 24.dp,
        buttonWidth = 150.dp,
        buttonRadius = 6.dp,
        buttonIconSize = 20.dp,
        iconButtonSize = 24.dp,
        iconButtonRadius = 4.5.dp,
        iconButtonIconSize = 20.dp,
    );

    val textStyle: TextStyle
        @Composable
        get() =
            when (this) {
                Giant,
                Large,
                Medium -> VidzyTheme.typography.labelLarge

                Small -> VidzyTheme.typography.labelMedium
                Tiny -> VidzyTheme.typography.labelSmall
            }
}

sealed interface VidzyButtonStyle {
    sealed interface Text : VidzyButtonStyle {
        sealed interface Filled : Text {
            data object Primary : Filled

            data object Secondary : Filled

            data object Error : Filled

            data object Success : Filled
        }

        data object Tonal : Text

        sealed interface Outline : Text {
            data object Primary : Outline

            data object Secondary : Outline

            data object Error : Outline

            data object Success : Outline
        }

        data object Primary : Text

        data object White : Text
    }

    sealed interface Icon : VidzyButtonStyle {
        data object Primary : Icon

        data object Tonal : Icon

        data object Elevated : Icon

        data object NoBack : Icon
    }
}

@Immutable
internal data class ResolvedVidzyButtonColors(
    val background: Color,
    val contentColor: Color,
    val borderColor: Color = Color.Transparent,
    val borderWidth: Dp = 0.dp,
    val hasShadow: Boolean = false,
)
