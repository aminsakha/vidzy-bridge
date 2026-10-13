package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
internal fun PlayerFavoriteButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var previousFavorite by remember { mutableStateOf(isFavorite) }
    val buttonScale = remember { Animatable(1f) }
    val rotation = remember { Animatable(0f) }
    val burstTime = remember { Animatable(HEART_BURST_DURATION_MS.toFloat()) }
    val burstOpacity = remember { Animatable(0f) }
    var burstFavorite by remember { mutableStateOf(isFavorite) }
    var hearts by remember { mutableStateOf(emptyList<Offset>()) }
    val colors = ParandeTheme.colors
    val favoriteLabel = stringResource(
        if (isFavorite) R.string.player_unfavorite else R.string.player_favorite
    )
    val heartPath = remember {
        Path().apply {
            moveTo(0f, 5f)
            cubicTo(-2f, 3f, -6f, 0f, -6f, -3f)
            cubicTo(-6f, -7f, -2f, -8f, 0f, -5f)
            cubicTo(2f, -8f, 6f, -7f, 6f, -3f)
            cubicTo(6f, 0f, 2f, 3f, 0f, 5f)
            close()
        }
    }

    LaunchedEffect(isFavorite) {
        if (isFavorite == previousFavorite) return@LaunchedEffect
        previousFavorite = isFavorite
        launch {
            buttonScale.animateTo(0.9f, tween(70, easing = FastOutSlowInEasing))
            buttonScale.animateTo(
                if (isFavorite) 1.14f else 1.04f,
                tween(110, easing = FastOutSlowInEasing),
            )
            buttonScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            )
        }
        launch {
            rotation.animateTo(if (isFavorite) -6f else 6f, tween(100))
            rotation.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium))
        }
        if (hearts.isNotEmpty()) burstOpacity.animateTo(0f, tween(60))
        hearts = List(HEART_COUNT) {
            val angle = Math.toRadians(Random.nextDouble(-90.0, 180.0))
            val radius = Random.nextDouble(100.0, 500.0).toFloat() * 0.08f
            Offset(radius * cos(angle).toFloat(), -radius * sin(angle).toFloat() - 32f)
        }
        burstFavorite = isFavorite
        burstTime.snapTo(0f)
        burstOpacity.snapTo(1f)
        burstTime.animateTo(
            HEART_BURST_DURATION_MS.toFloat(),
            tween(HEART_BURST_DURATION_MS, easing = LinearEasing),
        )
        hearts = emptyList()
    }

    Box(modifier = modifier) {
        ParandeIconButton(
            icon = R.drawable.ic_player_favorite,
            onClick = onClick,
            modifier = Modifier
                .semantics {
                    contentDescription = favoriteLabel
                    selected = isFavorite
                }
                .graphicsLayer {
                    scaleX = buttonScale.value
                    scaleY = buttonScale.value
                    rotationZ = rotation.value
                },
            style = if (isFavorite) ParandeButtonStyle.Filled else ParandeButtonStyle.Outline,
            color = ParandeButtonColor.Secondary,
            size = ParandeButtonSize.Small,
            iconGlyphSize = 24.dp,
        )
        Canvas(Modifier.matchParentSize()) {
            hearts.forEachIndexed { index, destination ->
                // HeartConfig's delays accumulate: 0, 100, 300, 600, 1000 ms.
                val delayMs = index * (index + 1) / 2 * HEART_DELAY_MS
                val elapsed = burstTime.value - delayMs
                if (elapsed < 0f || elapsed >= HEART_DURATION_MS) return@forEachIndexed
                val progress = elapsed / HEART_DURATION_MS
                val travel = if (burstFavorite) progress else progress * 0.55f
                val alpha = 0.5f * (1f - progress) * burstOpacity.value
                val particleScale = if (burstFavorite) 0.65f + progress * 0.35f else 1f - progress * 0.65f
                translate(
                    left = center.x + destination.x.dp.toPx() * travel,
                    top = center.y - 6.dp.toPx() + destination.y.dp.toPx() * travel,
                ) {
                    scale(scale = 1.dp.toPx() * particleScale, pivot = Offset.Zero) {
                        drawPath(heartPath, colors.brandSecondary, alpha = alpha)
                        drawPath(heartPath, colors.borderDefault, alpha = alpha, style = Stroke(width = 1f))
                    }
                }
            }
        }
    }
}

private const val HEART_COUNT = 5
private const val HEART_DELAY_MS = 100
private const val HEART_DURATION_MS = 1400
private const val HEART_BURST_DURATION_MS = HEART_DURATION_MS + HEART_DELAY_MS * HEART_COUNT * (HEART_COUNT - 1) / 2

@Preview(showBackground = true)
@Composable
private fun PlayerFavoriteButtonPreview() {
    ProvideParandeTheme {
        var isFavorite by remember { mutableStateOf(false) }
        PlayerFavoriteButton(
            isFavorite = isFavorite,
            onClick = { isFavorite = !isFavorite },
            modifier = Modifier.padding(64.dp),
        )
    }
}
