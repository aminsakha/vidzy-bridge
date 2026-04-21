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
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val error: Color,
    val borderDefault: Color,
    val borderDivider: Color,
)

internal val LightVidzyColors =
    VidzyColors(
        brandPrimary = Color(0xFF6126C1),
        brandSecondary = Color(0xFFE6C518),
        surfaceBackground = Color(0xFF6126C1),
        surfaceCard = Color(0xFFBCCEFF),
        surfaceDisable = Color(0xFFD2D2D2),
        textOnSurface = Color(0xFF001C67),
        textOnSurfaceVariant = Color(0xFF0038CE),
        textDisable = Color(0xFFD2D2D2),
        textOnPrimary = Color(0xFFDCDCDC),
        textBrand = Color(0xFF366DFF),
        success = Color(0xFF12B76A),
        onSuccess = Color(0xFFFFFFFF),
        successContainer = Color(0xFFF6FEF9),
        onSuccessContainer = Color(0xFF027948),
        warning = Color(0xFFD8EB00),
        onWarning = Color(0xFFFFFFFF),
        warningContainer = Color(0xFFFDFFEC),
        onWarningContainer = Color(0xFFFDFFEC),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFFFAFA),
        onErrorContainer = Color(0xFFB32318),
        error = Color(0xFFF54235),
        borderDefault = Color(0xFF366DFF),
        borderDivider = Color(0xFFFFFFFF),
    )
