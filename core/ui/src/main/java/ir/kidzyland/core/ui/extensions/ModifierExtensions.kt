package ir.kidzyland.core.ui.extensions

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

inline fun Modifier.conditional(
    condition: Boolean,
    ifFalse: Modifier.() -> Modifier = { this },
    ifTrue: Modifier.() -> Modifier,
): Modifier = if (condition) ifTrue() else ifFalse()

@Composable
fun Modifier.animateToggleScale(selected: Boolean): Modifier {
    val scale = remember { Animatable(1f) }
    var previousSelected by remember { mutableStateOf(selected) }

    LaunchedEffect(selected) {
        if (selected == previousSelected) return@LaunchedEffect
        previousSelected = selected
        scale.animateTo(
            targetValue = 1f,
            animationSpec = keyframes {
                durationMillis = 220
                scale.value at 0 using FastOutSlowInEasing
                1.10f at 80 using FastOutSlowInEasing
                1f at 220
            },
        )
    }

    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}
