package ir.kidzyland.story.feature.interactivestories.web.component

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.story.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun InteractiveStoryBackButton(
    onClick: () -> Unit,
    isContentReady: Boolean,
    modifier: Modifier = Modifier,
) {
    var hintShown by rememberSaveable { mutableStateOf(false) }
    key(LocalConfiguration.current.orientation) {
        var areaSize by remember { mutableStateOf(IntSize.Zero) }
        var buttonSize by remember { mutableStateOf(IntSize.Zero) }
        var position by remember { mutableStateOf(Offset.Zero) }
        var snapJob by remember { mutableStateOf<Job?>(null) }
        val scope = rememberCoroutineScope()
        val maxX = (areaSize.width - buttonSize.width).coerceAtLeast(0).toFloat()
        val maxY = (areaSize.height - buttonSize.height).coerceAtLeast(0).toFloat()
        val backLabel = stringResource(R.string.player_back)
        val hintDistance = with(LocalDensity.current) { 16.dp.toPx() }.coerceAtMost(maxX)

        LaunchedEffect(isContentReady, maxX) {
            if (!isContentReady || hintShown || maxX <= 0f || buttonSize.width == 0) return@LaunchedEffect
            hintShown = true
            if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
            snapJob = coroutineContext.job
            animate(
                initialValue = 0f,
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 700
                    0f at 0 using FastOutSlowInEasing
                    hintDistance at 300 using FastOutSlowInEasing
                },
            ) { value, _ -> position = Offset(value, 0f) }
        }

        fun snapToEdge() {
            snapJob?.cancel()
            snapJob = scope.launch {
                val startX = position.x.coerceIn(0f, maxX)
                animate(
                    initialValue = startX,
                    targetValue = if (startX < maxX / 2f) 0f else maxX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { value, _ -> position = Offset(value, position.y.coerceIn(0f, maxY)) }
            }
        }

        Box(modifier.onSizeChanged { areaSize = it }) {
            ParandeIconButton(
                icon = R.drawable.ic_login_back,
                onClick = rememberParandeClickAfterPress(onClick),
                size = ParandeButtonSize.Large,
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset {
                        IntOffset(
                            position.x.coerceIn(0f, maxX).roundToInt(),
                            position.y.coerceIn(0f, maxY).roundToInt(),
                        )
                    }
                    .onSizeChanged { buttonSize = it }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            hintShown = true
                            snapJob?.cancel()
                        }
                    }
                    .pointerInput(maxX, maxY) {
                        detectDragGestures(
                            onDragEnd = { snapToEdge() },
                            onDragCancel = { snapToEdge() },
                        ) { change, delta ->
                            change.consume()
                            position = Offset(
                                (position.x + delta.x).coerceIn(0f, maxX),
                                (position.y + delta.y).coerceIn(0f, maxY),
                            )
                        }
                    }
                    .dropShadow(
                        shape = RoundedCornerShape(10.dp),
                        shadow = Shadow(
                            radius = 6.dp,
                            color = Color.Black.copy(alpha = 0.3f),
                            offset = DpOffset(0.dp, 2.dp),
                        ),
                    )
                    .semantics { contentDescription = backLabel },
            )
        }
    }
}
