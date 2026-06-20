package ir.kidzyland.core.ui.components.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun VidzySurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    elevation: Dp = 4.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier
                .shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.2f),
                )
                .clip(shape)
                .background(vidzySurfaceBackgroundBrush(), shape),
        content = content,
    )
}

@Composable
@ReadOnlyComposable
private fun vidzySurfaceBackgroundBrush(): Brush =
    Brush.verticalGradient(
        colorStops =
            arrayOf(
                0f to VidzyTheme.colors.onSurfaceBackground,
                0.40833f to VidzyTheme.colors.onSurfaceBackground,
                1f to VidzyTheme.colors.secondaryContainer,
            )
    )
