package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

internal val LocalVidzyColors =
    staticCompositionLocalOf<VidzyColors> {
        error("Vidzy colors are not provided. Wrap your UI with ProvideVidzyTheme.")
    }

internal val LocalVidzyTypography =
    staticCompositionLocalOf<VidzyTypography> {
        error("Vidzy typography is not provided. Wrap your UI with ProvideVidzyTheme.")
    }
