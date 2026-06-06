package ir.kidzyland.core.ui.components.other

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import kotlin.math.*

enum class ParandeStarSize(val size: Dp) {
    Small(size = 29.dp),
    Medium(size = 40.dp),
}

@Composable
fun ParandeStar(
    progress: Float,
    modifier: Modifier = Modifier,
    size: ParandeStarSize = ParandeStarSize.Small,
) {
    val safeProgress = progress.coerceIn(0f, 1f)
    val fillColor = ParandeTheme.colors.yellow
    val strokeColor =
        if (ParandeTheme.colors.textOnSurface == Color.White) {
            ParandeTheme.colors.brandPrimary
        } else {
            Color.White
        }

    Canvas(modifier = modifier.size(size.size)) {
        val canvasSize = this.size
        val path =
            starPath(
                radius = canvasSize.minDimension / 2f,
                center = Offset(canvasSize.width / 2f, canvasSize.height / 2f),
            )
        if (safeProgress > 0f) {
            clipRect(right = canvasSize.width * safeProgress) {
                drawPath(path = path, color = fillColor)
            }
        }
        drawPath(
            path = path,
            color = strokeColor,
            style =
                Stroke(
                    width = 1.4.dp.toPx(),
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round,
                ),
        )
    }
}

private fun starPath(
    radius: Float,
    center: Offset,
): Path {
    val outerRadius = radius * 0.92f
    val innerRadius = outerRadius * 0.48f
    val path = Path()

    repeat(10) { index ->
        val angle = -PI / 2.0 + index * PI / 5.0
        val pointRadius = if (index % 2 == 0) outerRadius else innerRadius
        val x = center.x + cos(angle).toFloat() * pointRadius
        val y = center.y + sin(angle).toFloat() * pointRadius

        if (index == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}
