package ir.kidzyland.core.ui.components.button

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val minimumPressDuration = 120.milliseconds

/** Shared DS press depth in pixels; read the returned state during placement. */
@Composable
fun rememberParandePressOffset(interactionSource: InteractionSource, depth: Dp): State<Float> {
    var isPressed by remember(interactionSource) { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        val presses = mutableSetOf<PressInteraction.Press>()
        var pressedAt = TimeSource.Monotonic.markNow()
        var releaseJob: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    releaseJob?.cancel()
                    presses.add(interaction)
                    pressedAt = TimeSource.Monotonic.markNow()
                    isPressed = true
                }
                is PressInteraction.Release -> {
                    if (presses.remove(interaction.press) && presses.isEmpty()) {
                        releaseJob = launch {
                            // Keep even same-frame taps visible without delaying the click.
                            delay(minimumPressDuration - pressedAt.elapsedNow())
                            isPressed = false
                        }
                    }
                }
                is PressInteraction.Cancel -> {
                    if (presses.remove(interaction.press) && presses.isEmpty()) {
                        releaseJob?.cancel()
                        isPressed = false
                    }
                }
            }
        }
    }
    val depthPx = with(LocalDensity.current) { depth.toPx() }
    return animateFloatAsState(
        targetValue = if (isPressed) depthPx else 0f,
        animationSpec = tween(if (isPressed) 100 else 250, easing = FastOutSlowInEasing),
        label = "ParandePressOffset",
    )
}

/** Use for actions that remove the pressed UI, such as navigation. Other actions stay immediate. */
@Composable
fun rememberParandeClickAfterPress(onClick: () -> Unit, enabled: Boolean = true): () -> Unit {
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnClick by rememberUpdatedState(onClick)
    val currentEnabled by rememberUpdatedState(enabled)
    var clickJob by remember { mutableStateOf<Job?>(null) }
    return remember(scope, lifecycle) {
        {
            if (currentEnabled && clickJob?.isActive != true) {
                clickJob = scope.launch {
                    val motionScale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
                    delay(minimumPressDuration * motionScale.toDouble())
                    if (currentEnabled && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                        currentOnClick()
                    }
                }
            }
        }
    }
}
