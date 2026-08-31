package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R

@Immutable
data class ParandeTypography(
    val headingLarge: TextStyle,
    val paragraphMedium: TextStyle,
    val paragraphLarge: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
)

private val parandeFontFamily =
    FontFamily(
        Font(R.font.pelak_regular, FontWeight.Normal),
        Font(R.font.pelak_medium, FontWeight.Medium),
        Font(R.font.pelak_bold, FontWeight.Bold),
    )

internal fun parandeDefaultTypography(): ParandeTypography =
    ParandeTypography(
        headingLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
            ),
        paragraphMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            ),
        paragraphLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = parandeFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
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
    )
