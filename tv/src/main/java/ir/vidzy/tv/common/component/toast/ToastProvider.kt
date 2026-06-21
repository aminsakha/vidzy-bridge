package ir.vidzy.tv.common.component.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.toast.VidzyToast
import ir.kidzyland.core.ui.components.toast.VidzyToastSize
import ir.kidzyland.core.ui.components.toast.VidzyToastStatusIcon
import kotlinx.coroutines.delay

@Composable
fun ToastProvider(toastState: ToastState, content: @Composable () -> Unit) {
    val toastData by toastState.toastData
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(toastData) {
        isVisible = true
        delay(3500)
        isVisible = false
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = AbsoluteAlignment.TopRight) {
        content()
        Box(modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .padding(8.dp)) {
            toastData?.let {
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                    modifier = Modifier.align(Alignment.Center),
                ) {
                    it.text?.let { message ->
                        VidzyToast(
                            modifier = Modifier.padding(top = 16.dp),
                            text = message,
                            state = it.state,
                            size = VidzyToastSize.Large,
                            leadingIcon = {
                                VidzyToastStatusIcon(modifier = Modifier.fillMaxSize())
                            },
                        )
                    }
                        ?: run {
                            it.textRes?.let { messageRes ->
                                VidzyToast(
                                    modifier = Modifier.padding(top = 16.dp),
                                    text = stringResource(messageRes),
                                    state = it.state,
                                    size = VidzyToastSize.Large,
                                    leadingIcon = {
                                        VidzyToastStatusIcon(modifier = Modifier.fillMaxSize())
                                    },
                                )
                            }
                        }
                }
            }
        }
    }
}
