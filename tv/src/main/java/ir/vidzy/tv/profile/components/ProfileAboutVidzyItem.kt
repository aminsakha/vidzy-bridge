package ir.vidzy.tv.profile.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.vidzy.tv.coreUi.model.AboutVidzyItemModel
import ir.vidzy.tv.coreUi.theme.AppTextStyles

@Composable
fun ProfileAboutVidzyItem(data: AboutVidzyItemModel, onItemClick: (Int) -> Unit) {

    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(targetValue = if (isFocused) 1.1f else 1f, label = "scaleAnim")

    Row(
        modifier =
            Modifier.onFocusChanged { focusState -> isFocused = focusState.isFocused }
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    onItemClick(data.id)
                },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(data.icon),
            contentDescription = null,
            modifier = Modifier.size(22.dp),
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(text = stringResource(data.title), style = AppTextStyles.textPurpleSmall)
    }
}
