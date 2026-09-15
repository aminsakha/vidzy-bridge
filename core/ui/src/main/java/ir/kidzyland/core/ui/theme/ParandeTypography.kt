package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R

@Immutable
data class ParandeTypography(
    val headingMedium: TextStyle,
    val headingSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
    val labelTiny: TextStyle,
    val caption: TextStyle,
    val overlineMedium: TextStyle,
    val overlineSmall: TextStyle,
) {
    val headingLarge: TextStyle get() = headingMedium
    val paragraphMedium: TextStyle get() = bodyLarge
    val paragraphLarge: TextStyle get() = titleMedium
}

private val parandeFontFamily =
    FontFamily(
        Font(R.font.pelak_regular, FontWeight.Normal),
        Font(R.font.pelak_medium, FontWeight.Medium),
        Font(R.font.pelak_bold, FontWeight.Bold),
    )

internal fun parandeDefaultTypography(): ParandeTypography =
    ParandeTypography(
        headingMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
            ),
        headingSmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 28.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 28.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            ),
        labelTiny =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 20.sp,
            ),
        caption =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
            ),
        overlineMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
            ),
        overlineSmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
            ),
    )
