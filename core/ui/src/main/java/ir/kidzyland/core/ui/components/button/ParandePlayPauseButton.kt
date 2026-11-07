package ir.kidzyland.core.ui.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp

@Composable
fun ParandePlayPauseButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: ParandeButtonColor = ParandeButtonColor.Primary,
    size: ParandeButtonSize = ParandeButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    iconGlyphSize: Dp = size.iconGlyphSize,
) {
    val colors = ParandeButtonDefaults.colors(ParandeButtonStyle.Filled, color, enabled)
    val containerColor by animateColorAsState(colors.container, label = "playPauseButtonContainer")
    val morphProgress = animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(500),
        label = "playPauseMorph",
    )
    val path = remember { Path() }
    val stroke = remember { Stroke(width = 1.5f, join = StrokeJoin.Round) }

    ParandeButtonSurface(
        modifier = modifier.size(size.height),
        style = ParandeButtonStyle.Filled,
        size = size,
        colors = colors.copy(container = containerColor),
        enabled = enabled,
        loading = loading,
        contentPadding = PaddingValues(horizontal = size.iconButtonHorizontalPadding),
        onClick = onClick,
    ) {
        if (loading) ParandeButtonLoadingIndicator(size = size, color = colors.content)
        else Canvas(Modifier.size(iconGlyphSize)) {
                val progress = morphProgress.value
                scale(this.size.minDimension / 32f, pivot = Offset.Zero) {
                    path.reset()
                    path.moveTo(lerp(8f, 9.334f, progress), lerp(6f, 6.667f, progress))
                    path.lineTo(lerp(24f, 13.778f, progress), lerp(16f, 6.667f, progress))
                    path.lineTo(lerp(24f, 13.778f, progress), lerp(16f, 24f, progress))
                    path.lineTo(lerp(8f, 9.334f, progress), lerp(26f, 24f, progress))
                    path.close()
                    drawPath(path, colors.content, style = stroke)

                    if (progress > 0f) {
                        path.reset()
                        path.addRect(Rect(
                            left = lerp(24f, 18.223f, progress), top = lerp(16f, 6.667f, progress),
                            right = lerp(24f, 22.667f, progress), bottom = lerp(16f, 24f, progress),
                        ))
                        drawPath(path, colors.content, alpha = progress, style = stroke)
                    }
                }
        }
    }
}
