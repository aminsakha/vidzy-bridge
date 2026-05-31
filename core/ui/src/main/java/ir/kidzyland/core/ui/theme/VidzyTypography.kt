package ir.kidzyland.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R

@Immutable
data class VidzyTypography(
    val label: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val titleDesktopLarge: TextStyle,
    val titleDesktopMedium: TextStyle,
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
    val caption: TextStyle,
    val overline: TextStyle,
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
    run {
        val labelLarge = vidzyTextStyle(FontWeight.Bold, 16)
        val labelMedium = vidzyTextStyle(FontWeight.Normal, 14)
        val labelSmall = vidzyTextStyle(FontWeight.Medium, 12)
        val titleLarge = vidzyTextStyle(FontWeight.Bold, 18)
        val titleMedium = vidzyTextStyle(FontWeight.Medium, 16)
        val titleSmall = vidzyTextStyle(FontWeight.Medium, 14)
        val paragraphLarge = vidzyTextStyle(FontWeight.Medium, 18)
        val paragraphMedium = vidzyTextStyle(FontWeight.Bold, 14)
        val paragraphSmall = vidzyTextStyle(FontWeight.Medium, 14)
        val bodyMedium = vidzyTextStyle(FontWeight.Medium, 15)
        val bodySmall = vidzyTextStyle(FontWeight.Normal, 12)
        val caption = vidzyTextStyle(FontWeight.Medium, 12)
        val overline = vidzyTextStyle(FontWeight.Medium, 10)
        val titleDesktopLarge = vidzyTextStyle(FontWeight.Bold, 24)
        val titleDesktopMedium = vidzyTextStyle(FontWeight.Medium, 20)

        VidzyTypography(
            label = labelMedium,
            labelLarge = labelLarge,
            labelMedium = labelMedium,
            labelSmall = labelSmall,
            titleLarge = titleLarge,
            titleMedium = titleMedium,
            titleSmall = titleSmall,
            titleDesktopLarge = titleDesktopLarge,
            titleDesktopMedium = titleDesktopMedium,
            buttonGiant = titleDesktopMedium,
            buttonLarge = labelLarge,
            buttonMedium = paragraphMedium,
            buttonSmall = labelSmall,
            paragraphLarge = paragraphLarge,
            paragraphMedium = paragraphMedium,
            paragraphSmall = paragraphSmall,
            bodyLarge = paragraphLarge,
            bodyMedium = bodyMedium,
            bodySmall = bodySmall,
            caption = caption,
            overline = overline,
            menuLarge = bodyMedium,
            menuMedium = caption,
        )
    }

private fun vidzyTextStyle(
    fontWeight: FontWeight,
    fontSize: Int,
) = TextStyle(
    fontFamily = VidzyFontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize.sp,
    letterSpacing = 0.sp,
)
