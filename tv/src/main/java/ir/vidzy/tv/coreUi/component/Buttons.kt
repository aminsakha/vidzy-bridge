package ir.vidzy.tv.coreUi.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.colorWhite25Percent
import ir.vidzy.tv.coreUi.theme.primaryColorPurple100
import ir.vidzy.tv.coreUi.theme.primaryColorPurple700
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow500
import ir.vidzy.tv.coreUi.theme.white

@Composable
fun PurpleButton(
    @StringRes textRes: Int = R.string.empty_hint_text,
    text: String? = null,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )


    TextButton(
        onClick = onClick,
        modifier = modifier
            .width(170.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            ),
        elevation = ButtonDefaults.buttonElevation(6.dp),
        colors = ButtonDefaults.buttonColors(Primary500),
        shape = RoundedCornerShape(4.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            icon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp),
                    tint = white
                )
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = text ?: stringResource(textRes),
                style = AppTextStyles.textButtonWhite,
                textAlign = TextAlign.Center
            )

        }
    }
}

@Composable
fun WhiteButton(
    @StringRes textRes: Int = R.string.empty_hint_text,
    text: String? = null,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    TextButton(
        onClick = onClick,
        modifier = modifier
            .width(170.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            ),
        elevation = ButtonDefaults.buttonElevation(6.dp),
        colors = ButtonDefaults.buttonColors(colorWhite25Percent),
        shape = RoundedCornerShape(4.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            icon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp),
                    tint = Primary500
                )
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = text ?: stringResource(textRes),
                style = AppTextStyles.textButtonPurple,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DarkPurpleButton(
    @StringRes text: Int,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    TextButton(
        onClick = onClick,
        modifier = modifier
            .width(170.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            ),
        elevation = ButtonDefaults.buttonElevation(6.dp),
        colors = ButtonDefaults.buttonColors(primaryColorPurple700),
        shape = RoundedCornerShape(4.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            icon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp),
                    tint = white
                )
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = stringResource(text),
                style = AppTextStyles.textButtonWhite,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun HoverPurpleButton(
    @StringRes text: Int,
    @DrawableRes icon: Int? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    TextButton(
        onClick = onClick,
        modifier = modifier
            .width(170.dp)
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
            }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            ),
        elevation = ButtonDefaults.buttonElevation(6.dp),
        colors = ButtonDefaults.buttonColors(primaryColorPurple100),
        shape = RoundedCornerShape(4.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            icon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp),
                    tint = Primary500
                )
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = stringResource(text),
                style = AppTextStyles.textButtonPurple,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun YellowButton(
    @StringRes text: Int,
    @DrawableRes icon: Int? = null,
    elevation: Dp = 6.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    TextButton(
        onClick = onClick,
        modifier = modifier
            .width(170.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
            ),
        elevation = ButtonDefaults.buttonElevation(elevation),
        colors = ButtonDefaults.buttonColors(secondaryColorYellow500),
        shape = RoundedCornerShape(4.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {

            icon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(16.dp),
                    tint = Primary500
                )
            }

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = stringResource(text),
                style = AppTextStyles.textButtonPurple,
                textAlign = TextAlign.Center
            )
        }
    }
}