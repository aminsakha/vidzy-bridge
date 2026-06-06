package ir.vidzy.tv.download.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.model.DownloadStateUiModel

@Composable
fun DownloadActionButtons(
    state: DownloadStateUiModel,
    onRemove: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit
) {

    var isFocused by remember { mutableStateOf(false) }
    var isDeleteFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.2f else 1f,
        label = "scaleAnim"
    )

    val deleteScale by animateFloatAsState(
        targetValue = if (isDeleteFocused) 1.2f else 1f,
        label = "scaleAnim"
    )

    Row(
        modifier = Modifier.width(80.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {

        Image(
            painter = painterResource(R.drawable.ic_delete_download),
            contentDescription = null,
            modifier = Modifier
                .onFocusChanged {
                    isDeleteFocused = it.isFocused
                }
                .graphicsLayer(
                    scaleX = deleteScale,
                    scaleY = deleteScale
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onRemove() }
        )

        if (state == DownloadStateUiModel.IS_DOWNLOADING)
            Image(
                painter = painterResource(R.drawable.ic_pause),
                contentDescription = null,
                modifier = Modifier
                    .onFocusChanged {
                        isFocused = it.isFocused
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onPause() }
            )

        if (state == DownloadStateUiModel.IS_PAUSED)
            Image(
                painter = painterResource(R.drawable.ic_resume_download),
                contentDescription = null,
                modifier = Modifier
                    .onFocusChanged {
                        isFocused = it.isFocused
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onResume() }
            )

        if (state == DownloadStateUiModel.HAS_ERROR)
            Image(
                painter = painterResource(R.drawable.ic_retry_download),
                contentDescription = null,
                modifier = Modifier
                    .onFocusChanged {
                        isFocused = it.isFocused
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onRetry() }
            )

    }
}