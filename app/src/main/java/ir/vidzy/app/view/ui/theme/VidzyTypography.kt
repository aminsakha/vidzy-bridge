package ir.vidzy.app.view.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import ir.vidzy.app.R

@Immutable
data class VidzyTypography(
    val label: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val buttonGiant: TextStyle,
    val buttonLarge: TextStyle,
    val buttonMedium: TextStyle,
    val buttonSmall: TextStyle,
    val paragraphLarge: TextStyle,
    val paragraphMedium: TextStyle,
    val paragraphSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val menuLarge: TextStyle,
    val menuMedium: TextStyle,
)

private val VidzyFontFamily =
    FontFamily(
        Font(R.font.yekanbakh_fanum_regular, FontWeight.Normal),
        Font(R.font.yekanbakh_fanum_medium, FontWeight.Medium),
        Font(R.font.yekanbakh_fanum_bold, FontWeight.Bold),
    )

internal fun vidzyTypography() =
    VidzyTypography(
        label =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
            ),
        buttonGiant =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            ),
        buttonLarge =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
        buttonMedium =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
        buttonSmall =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            ),
        paragraphLarge =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
            ),
        paragraphMedium =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
        paragraphSmall =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
            ),
        menuLarge =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
            ),
        menuMedium =
            TextStyle(
                fontFamily = VidzyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            ),
    )

@Suppress("Unused")
@Deprecated("Use label", ReplaceWith("label"))
val VidzyTypography.labelLarge: TextStyle
    get() = label
