package ir.kidzyland.core.ui.components.button

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

/** Shared DS press depth in pixels; read the returned state during placement. */
@Composable
fun rememberParandePressOffset(interactionSource: InteractionSource, depth: Dp): State<Float> {
    val isPressed by interactionSource.collectIsPressedAsState()
    val depthPx = with(LocalDensity.current) { depth.toPx() }
    return animateFloatAsState(
        targetValue = if (isPressed) depthPx else 0f,
        animationSpec = tween(if (isPressed) 100 else 250, easing = FastOutSlowInEasing),
        label = "ParandePressOffset",
    )
}
