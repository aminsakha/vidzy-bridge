package ir.vidzy.tv.coreUi.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp

object AppTextStyles {

    val text = TextStyle(
        fontFamily = pelakFont,
        fontSize = 13.sp,
        color = primaryText,
        textAlign = TextAlign.Right,
        textDirection = TextDirection.Rtl
    )

    val textEnglish = TextStyle(
        fontSize = 13.sp,
        color = primaryText,
        textAlign = TextAlign.Right,
        textDirection = TextDirection.Rtl
    )

    val textEnglishSmall = TextStyle(
        fontSize = 11.sp,
        color = primaryText,
        textAlign = TextAlign.Right,
        textDirection = TextDirection.Rtl
    )

    val textBold = text.copy(
        fontFamily = pelakBoldFont
    )

    val textSecondary = text.copy(
        color = secondaryText
    )

    // color text
    val textWhite = text.copy(
        color = white
    )

    val textPurple = text.copy(
        color = Primary500
    )

    val textPurpleDark = text.copy(
        color = Primary800
    )

    // color text bold
    val textPurpleDarkBold = textPurpleDark.copy(
        fontFamily = pelakBoldFont
    )

    val textPurpleBold = textPurple.copy(
        fontFamily = pelakBoldFont
    )

    val textPurpleSmall = textPurple.copy(
        fontSize = 11.sp
    )

    val textPurpleLarge = textPurple.copy(
        fontSize = 15.sp
    )

    val textWhiteBold = textWhite.copy(
        fontFamily = pelakBoldFont
    )

    val textWhiteSmall = textWhite.copy(
        fontSize = 11.sp
    )

    val textWhiteLarge = textWhite.copy(
        fontSize = 15.sp
    )

    val textWhiteVeryLarge = textWhite.copy(
        fontSize = 18.sp
    )

    val textWhiteLargeBold = textWhiteLarge.copy(
        fontFamily = pelakBoldFont
    )

    val textLargeBold = textPurpleLarge.copy(
        fontFamily = pelakBoldFont
    )

    val textWhiteVeryLargeBold = textWhiteVeryLarge.copy(
        fontFamily = pelakBoldFont
    )

    // title text
    val listHeader = textWhiteBold.copy(
        fontSize = 18.sp,
        shadow = Shadow(
            color = shadow,
            offset = Offset(0f, 4f),
            blurRadius = 3f
        )
    )

    val textTitle = text.copy(
        fontSize = 16.sp,
    )

    val textTitleBold = textTitle.copy(
        fontFamily = pelakBoldFont
    )

    val textTitleWhite = textTitle.copy(
        color = white
    )

    val textTitleWhiteBold = textTitleBold.copy(
        color = white
    )


    val textWhiteCenterAlign = textWhite.copy(
        textAlign = TextAlign.Center
    )

    val textSearchBar = text.copy(
        color = primaryColorPurple500
    )

    val textButtonWhite = textWhiteBold.copy(
        fontSize = 10.sp
    )

    val textButtonPurple = textPurpleBold.copy(
        fontSize = 10.sp
    )

}