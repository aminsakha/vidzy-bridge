package ir.vidzy.app.view.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class VidzyColors(
    val brandPrimary: Color,
    val brandSecondary: Color,
    val surfaceBackground: Color,
    val surfaceCard: Color,
    val surfaceDisable: Color,
    val textOnSurface: Color,
    val textOnSurfaceVariant: Color,
    val textDisable: Color,
    val textOnPrimary: Color,
    val textBrand: Color,
    val feedbackSuccess: Color,
    val feedbackError: Color,
    val feedbackWarning: Color,
    val borderDefault: Color,
    val borderDivider: Color,
)

internal val LightVidzyColors =
    VidzyColors(
        brandPrimary = Color(0xFF6126C1),
        brandSecondary = Color(0xFFE9C911),
        surfaceBackground = Color(0xFF6126C1),
        surfaceCard = Color(0xFFA0AED7),
        surfaceDisable = Color(0xFFB9B9B9),
        textOnSurface = Color(0xFF02237E),
        textOnSurfaceVariant = Color(0xFF0D45D4),
        textDisable = Color(0xFFD6D6D6),
        textOnPrimary = Color(0xFFDCDCDC),
        textBrand = Color(0xFF3D6CE2),
        feedbackSuccess = Color(0xFF19BB74),
        feedbackError = Color(0xFFF54236),
        feedbackWarning = Color(0xFFD4ED00),
        borderDefault = Color(0xFF3D6CE2),
        borderDivider = Color(0xFFD4D4D4),
    )
