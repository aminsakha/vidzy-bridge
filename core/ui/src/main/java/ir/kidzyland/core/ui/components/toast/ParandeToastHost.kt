package ir.kidzyland.core.ui.components.toast

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.common.UiText

@Stable
class ParandeToastHostState internal constructor() {
    internal var currentToast by mutableStateOf<ParandeToastData?>(null)
        private set

    private var nextId = 0L

    fun show(
        message: UiText,
        type: ParandeTopToastType = ParandeTopToastType.Primary,
        duration: ParandeTopToastDuration = ParandeTopToastDuration.Short,
    ) {
        currentToast =
            ParandeToastData(
                id = nextId++,
                message = message,
                type = type,
                duration = duration,
            )
    }
}

val LocalParandeToastHost =
    staticCompositionLocalOf<ParandeToastHostState> {
        error("ParandeToastHost is not present")
    }

@Composable
fun ParandeToastHost(content: @Composable () -> Unit) {
    val state = remember { ParandeToastHostState() }

    CompositionLocalProvider(LocalParandeToastHost provides state) {
        content()

        state.currentToast?.let { toast ->
            val message = toast.message.asString()
            if (message.isNotBlank()) {
                key(toast.id) {
                    ParandeTopToast(
                        message = message,
                        modifier = Modifier.width(312.dp),
                        type = toast.type,
                        duration = toast.duration,
                    )
                }
            }
        }
    }
}

internal data class ParandeToastData(
    val id: Long,
    val message: UiText,
    val type: ParandeTopToastType,
    val duration: ParandeTopToastDuration,
)
