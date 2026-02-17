package ir.vidzy.tv.coreUi.component.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ToastProvider(
    toastState: ToastState,
    content: @Composable () -> Unit
) {
    val toastData by toastState.toastData

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = AbsoluteAlignment.TopRight
    ) {
        content()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(8.dp)
        ) {
            toastData?.let {
                AnimatedVisibility(
                    visible = true,
                    enter = expandHorizontally(expandFrom = Alignment.CenterHorizontally),
                    exit = shrinkHorizontally(shrinkTowards = Alignment.CenterHorizontally),
                    modifier = Modifier
                        .align(Alignment.Center)
                ) {
                    KidzyToast(
                        data = it,
                        onDismiss = toastState::clearToast,
                        modifier = Modifier
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}
