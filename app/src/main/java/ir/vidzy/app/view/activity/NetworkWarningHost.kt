package ir.vidzy.app.view.activity

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ir.kidzyland.core.ui.components.toast.*
import ir.vidzy.app.R
import ir.vidzy.domain.util.INetworkWarningMonitor
import ir.vidzy.domain.util.NetworkWarning
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.time.Duration.Companion.milliseconds
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
internal fun NetworkWarningHost(monitor: INetworkWarningMonitor) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var activeWarning by remember { mutableStateOf<NetworkWarning?>(null) }
    LaunchedEffect(monitor, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            monitor.warnings.collectLatest { warning ->
                activeWarning = warning
                try {
                    delay(4_000L.milliseconds)
                } finally {
                    activeWarning = null
                }
            }
        }
    }

    val warning = activeWarning ?: return
    val message = when (warning) {
        NetworkWarning.LOW_BANDWIDTH -> R.string.network_quality_poor
        NetworkWarning.OFFLINE -> R.string.network_quality_offline
        NetworkWarning.SLOW_REQUEST -> R.string.network_slow_request
    }

    VidzyToast(
        text = stringResource(message),
        modifier = Modifier.fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .wrapContentWidth(),
        state = VidzyToastState.Warning,
        showCloseIcon = false,
        leadingIcon = {
            if (warning == NetworkWarning.OFFLINE) {
                Icon(painterResource(CoreUiR.drawable.ic_no_internet), null, Modifier.fillMaxSize())
            } else {
                VidzyToastStatusIcon(Modifier.fillMaxSize())
            }
        },
    )
}
