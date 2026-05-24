package ir.vidzy.tv.coreUi.component.dialogs

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.component.HoverPurpleButton
import ir.vidzy.tv.coreUi.component.PurpleButton
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.secondaryColorYellow50
import ir.vidzy.tv.coreUi.theme.white

@Composable
fun BaseDialog(
    showDialog: Boolean,
    onDismiss: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    if (showDialog) {
        Dialog(onDismissRequest = { onDismiss?.invoke() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryColorYellow50, white
                                ),
                                center = Offset(1000f, 1500f),
                                radius = 1400f
                            )
                        )
                        .padding(bottom = 18.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(R.drawable.ic_close_purple),
                        contentDescription = null,
                        modifier = Modifier
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                            )
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onDismiss?.invoke() }
                            .align(AbsoluteAlignment.Left)
                            .padding(top = 10.dp, end = 10.dp, start = 10.dp)
                    )

                    content()
                }
            }
        }
    }
}

@Composable
fun InformationDialog(
    showDialog: Boolean,
    @DrawableRes image: Int? = null,
    @StringRes title: Int? = null,
    @StringRes description: Int,
    @StringRes buttonText: Int = R.string.home_more_item_text,
    onDismiss: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null
) {

    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    if (showDialog) {
        Dialog(onDismissRequest = { onDismiss?.invoke() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryColorYellow50, white
                                ),
                                center = Offset(1000f, 1500f),
                                radius = 1400f
                            )
                        )
                        .padding(bottom = 18.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(R.drawable.ic_close_purple),
                        contentDescription = null,
                        modifier = Modifier
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                            )
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onDismiss?.invoke() }
                            .align(AbsoluteAlignment.Left)
                            .padding(top = 10.dp, end = 10.dp, start = 10.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    title?.let {
                        Text(
                            text = stringResource(it),
                            style = AppTextStyles.textPurpleBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = stringResource(description),
                        style = AppTextStyles.textPurple,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    image?.let {
                        Image(
                            painter = painterResource(id = it),
                            contentDescription = null,
                            modifier = Modifier.size(200.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    onConfirm?.let {
                        PurpleButton(
                            textRes = buttonText,
                            modifier = Modifier
                                .fillMaxWidth(0.6f),
                            onClick = {
                                it()
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ConfirmationDialog(
    showDialog: Boolean,
    @DrawableRes image: Int? = null,
    @StringRes title: Int? = null,
    @StringRes description: Int,
    @StringRes buttonAcceptText: Int = R.string.home_more_item_text,
    @StringRes buttonDeniedText: Int = R.string.home_more_item_text,
    @DrawableRes buttonAcceptIcon: Int? = null,
    @DrawableRes buttonDeniedIcon: Int? = null,
    onDismiss: (() -> Unit)? = null,
    onConfirm: (() -> Unit)? = null,
    onDenied: (() -> Unit)? = null
) {

    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.1f else 1f,
        label = "scaleAnim"
    )

    if (showDialog) {
        Dialog(onDismissRequest = { onDismiss?.invoke() }) {
            Card(
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    secondaryColorYellow50, white
                                ),
                                center = Offset(1000f, 1500f),
                                radius = 1400f
                            )
                        )
                        .padding(bottom = 18.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(R.drawable.ic_close_purple),
                        contentDescription = null,
                        modifier = Modifier
                            .align(AbsoluteAlignment.Left)
                            .padding(top = 10.dp, end = 10.dp, start = 10.dp)
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                            )
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onDismiss?.invoke() }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    title?.let {
                        Text(
                            text = stringResource(it),
                            style = AppTextStyles.textPurpleBold,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = stringResource(description),
                        style = AppTextStyles.textPurple,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    image?.let {
                        Image(
                            painter = painterResource(id = it),
                            contentDescription = null,
                            modifier = Modifier.size(180.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {

                        onDenied?.let {
                            HoverPurpleButton(
                                text = buttonDeniedText,
                                modifier = Modifier.width(130.dp),
                                icon = buttonDeniedIcon,
                                onClick = {
                                    it()
                                }
                            )
                        }

                        onConfirm?.let {
                            PurpleButton(
                                textRes = buttonAcceptText,
                                modifier = Modifier.width(130.dp),
                                icon = buttonAcceptIcon,
                                onClick = {
                                    it()
                                }
                            )
                        }

                    }
                }
            }
        }
    }

}

