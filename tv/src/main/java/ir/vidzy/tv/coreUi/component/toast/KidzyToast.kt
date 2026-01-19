package ir.vidzy.tv.coreUi.component.toast

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.primaryColorPurple50
import ir.vidzy.tv.coreUi.theme.toasterBackgroundColor
import ir.vidzy.tv.coreUi.theme.white
import kotlinx.coroutines.delay

data class KidzyToastModel(
    val text: String? = null,
    val textRes: Int? = null,
    val state: KidzyToastState = KidzyToastState.Default,
)

enum class KidzyToastState {
    Default,
    Error,
}

@Composable
fun KidzyToast(
    data: KidzyToastModel,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
) {
    val borderAndIconColor = data.state.borderAndIconColor()
    val backgroundColor = data.state.backgroundColor()
    val rightIcon = data.state.rightIcon()
    val leftIcon = data.state.leftIcon()

    LaunchedEffect(data) {
        delay(3500)
        onDismiss()
    }

    if (data.textRes != null || data.text != null)
        Box(
            modifier = modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.wrapContentWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth(0.65f)
                        .wrapContentHeight()
                        .shadow(8.dp, RoundedCornerShape(8.dp))
                        .background(backgroundColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        painter = painterResource(rightIcon),
                        contentDescription = null,
                        tint = borderAndIconColor
                    )
                    Spacer(Modifier.width(15.dp))
                    Text(
                        text = data.text ?: stringResource(data.textRes!!),
                        style = AppTextStyles.textWhiteBold,
                        color = borderAndIconColor,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    )
                    Spacer(Modifier.width(15.dp))
                    /*Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = null,
                        tint = borderAndIconColor
                    )*/
                }
            }
        }
}

@Composable
private fun KidzyToastState.backgroundColor(): Color {
    return when (this) {
        KidzyToastState.Default -> primaryColorPurple50
        KidzyToastState.Error -> toasterBackgroundColor
    }
}

@Composable
private fun KidzyToastState.borderAndIconColor(): Color {
    return when (this) {
        KidzyToastState.Default -> Primary500
        KidzyToastState.Error -> white
    }
}

@Composable
private fun KidzyToastState.leftIcon(): Int {
    return when (this) {
        KidzyToastState.Default -> R.drawable.ic_close_narrow
        KidzyToastState.Error -> R.drawable.ic_close_narrow
    }
}

@Composable
private fun KidzyToastState.rightIcon(): Int {
    return when (this) {
        KidzyToastState.Default -> R.drawable.ic_toast_info
        KidzyToastState.Error -> R.drawable.ic_toast_error
    }
}

@Preview
@Composable
private fun KidzyToastPreview() {

    KidzyToastState.entries.forEach {
        KidzyToast(
            data = KidzyToastModel(
                text = stringResource(R.string.home_more_item_text),
                state = it,
            )
        )
    }

}
