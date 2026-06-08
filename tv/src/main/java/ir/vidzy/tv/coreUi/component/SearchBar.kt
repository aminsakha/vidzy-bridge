package ir.vidzy.tv.coreUi.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.Secondary50
import ir.vidzy.tv.coreUi.theme.white

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SearchBar(
    value: String,
    hint: String,
    onChangeValue: (String) -> Unit,
    onSearchClicked: () -> Unit,
) {

    var isFocused by remember { mutableStateOf(false) }
    var isClearFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.1f else 1f, label = "scaleAnim")
    val clearScale by
        animateFloatAsState(
            targetValue = if (isClearFocused) 1.15f else 1f,
            label = "clearScaleAnim",
        )

    Row(
        Modifier.padding(vertical = 5.dp)
            .fillMaxWidth(0.65f)
            .height(50.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .background(white)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { onChangeValue(it) },
            modifier =
                Modifier.fillMaxHeight().fillMaxWidth(0.7f).onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                },
            placeholder = {
                Text(
                    text = hint,
                    modifier = Modifier.fillMaxSize(),
                    style = AppTextStyles.textSearchBar,
                )
            },
            textStyle = AppTextStyles.textSearchBar,
            singleLine = true,
            colors =
                OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    errorBorderColor = Color.Transparent,
                    focusedTextColor = Primary500,
                    unfocusedTextColor = Primary500,
                    cursorColor = Primary500,
                ),
        )

        Icon(
            painter = painterResource(R.drawable.ic_close_narrow),
            contentDescription = null,
            tint = Primary500,
            modifier =
                Modifier.padding(horizontal = 6.dp)
                    .size(25.dp)
                    .fillMaxHeight()
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                        isClearFocused = focusState.isFocused
                    }
                    .graphicsLayer(scaleX = clearScale, scaleY = clearScale)
                    .align(Alignment.CenterVertically)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        onChangeValue("")
                    },
        )

        Spacer(
            modifier =
                Modifier.fillMaxHeight(0.85f)
                    .width(Dimens.boarderWidthTiny)
                    .background(Primary500)
                    .align(Alignment.CenterVertically)
        )

        Box(
            modifier =
                Modifier.fillMaxSize().background(Secondary50).clickable { onSearchClicked() }
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = Primary500,
                modifier = Modifier.size(35.dp).fillMaxSize().align(Alignment.Center),
            )
        }
    }
}
