package ir.kidzyland.story.feature.challenge.detail.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import ir.kidzyland.core.ui.theme.ParandeTheme
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val BURST_SIZE = 32
private const val MAX_PARTICLES = 384

@Composable
internal fun ChallengeCelebration(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current.density
    val colors = ParandeTheme.colors
    val palette = remember(colors) {
        listOf(colors.brandPrimary, colors.brandSecondary, colors.tertiary, colors.yellow, colors.onBrandPrimary)
    }
    val particles = remember(density) { mutableStateListOf<CelebrationParticle>() }
    var frameNanos by remember(density) { mutableLongStateOf(0L) }

    LaunchedEffect(density) {
        val motionScale = currentCoroutineContext()[MotionDurationScale]
        while (isActive) {
            snapshotFlow { particles.isNotEmpty() }.first { it }
            var previousFrame = withFrameNanos { it }
            while (particles.isNotEmpty()) {
                val now = withFrameNanos { it }
                val scale = motionScale?.scaleFactor ?: 1f
                if (scale == 0f) {
                    particles.clear()
                    break
                }
                val elapsedMs = (now - previousFrame) / 1_000_000f / scale
                val seconds = elapsedMs.coerceAtMost(50f) / 1000f
                val damping = exp(-1.4f * seconds)
                previousFrame = now
                particles.forEach { particle ->
                    particle.ageMs += elapsedMs
                    particle.velocity = Offset(
                        particle.velocity.x * damping,
                        (particle.velocity.y + 440f * density * seconds) * damping,
                    )
                    val flutter = sin(particle.ageMs * 0.006f + particle.phase) * 30f * density
                    particle.position += Offset(particle.velocity.x + flutter, particle.velocity.y) * seconds
                    particle.rotation += particle.spin * seconds
                }
                particles.removeAll { it.ageMs >= it.lifetimeMs }
                frameNanos = now
            }
        }
    }

    Box(
        modifier.pointerInput(density, palette) {
            val motionScale = currentCoroutineContext()[MotionDurationScale]
            val presses = mutableMapOf<PointerId, PointerInputChange>()
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    for (change in event.changes) {
                        if (change.isConsumed) {
                            presses.remove(change.id)
                            continue
                        }
                        if (change.changedToDownIgnoreConsumed()) presses[change.id] = change
                        val down = presses[change.id] ?: continue
                        if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                            presses.remove(change.id)
                            continue
                        }
                        if (!change.changedToUpIgnoreConsumed()) continue
                        presses.remove(change.id)
                        if (change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis ||
                            motionScale?.scaleFactor == 0f
                        ) continue
                        while (particles.size > MAX_PARTICLES - BURST_SIZE) particles.removeAt(0)
                        particles.addAll(List(BURST_SIZE) {
                            val angle = (-90f + Random.nextFloat() * 110f - 55f) * (PI / 180).toFloat()
                            val speed = (280f + Random.nextFloat() * 280f) * density
                            val size = (0.7f + Random.nextFloat() * 0.6f) * density
                            CelebrationParticle(
                                position = change.position,
                                velocity = Offset(cos(angle), sin(angle)) * speed,
                                rotation = Random.nextFloat() * 360f,
                                spin = (Random.nextFloat() * 2f - 1f) * 720f,
                                lifetimeMs = 1400f + Random.nextFloat() * 1000f,
                                color = palette.random(),
                                size = Size(5f * size, 10f * size),
                                phase = Random.nextFloat() * (2f * PI).toFloat(),
                            )
                        })
                        frameNanos = System.nanoTime()
                    }
                }
            }
        },
    ) {
        content()
        Canvas(Modifier.matchParentSize().clipToBounds()) {
            if (frameNanos == 0L) return@Canvas
            particles.forEach { particle ->
                rotate(particle.rotation, pivot = particle.position) {
                    drawRect(
                        color = particle.color,
                        topLeft = particle.position - Offset(particle.size.width / 2f, particle.size.height / 2f),
                        size = particle.size,
                        alpha = ((1f - particle.ageMs / particle.lifetimeMs) / 0.3f).coerceIn(0f, 1f),
                    )
                }
            }
        }
    }
}

private class CelebrationParticle(
    var position: Offset,
    var velocity: Offset,
    var rotation: Float,
    val spin: Float,
    val lifetimeMs: Float,
    val color: Color,
    val size: Size,
    val phase: Float,
    var ageMs: Float = 0f,
)
