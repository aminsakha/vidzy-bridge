package ir.kidzyland.core.ui.components.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

@Composable
fun VidzyLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = VidzyTheme.colors
    val safeProgress = progress.coerceIn(0f, 1f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier.height(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = safeProgress.progressLabel(),
                style =
                    VidzyTheme.typography.caption.copy(
                        color = colors.textOnSurface,
                        textAlign = TextAlign.Right,
                    ),
                maxLines = 1,
            )

            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .background(colors.surface)
            ) {
                if (safeProgress > 0f) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(safeProgress)
                                .height(8.dp)
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(9999.dp))
                                .background(colors.brandPrimary)
                    ) {
                        ProgressStripes(
                            color = colors.surfaceCardContainer,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStripes(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val spacing = 9.95.dp.toPx()
        val strokeWidth = 3.dp.toPx()
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(
                color = color,
                start = Offset(x + size.height, 0f),
                end = Offset(x, size.height),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Butt,
            )
            x += spacing
        }
    }
}

private fun Float.progressLabel(): String {
    val percent = (this * 100).toInt()
    return if (percent == 100) {
        "100%"
    } else {
        "$percent٪"
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 620, heightDp = 160)
@Composable
private fun VidzyLinearProgressLightPreview() {
    ProvideVidzyTheme { LinearProgressPreviewContent() }
}

@Composable
private fun LinearProgressPreviewContent() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        VidzyLinearProgress(progress = 1f)
        VidzyLinearProgress(progress = 0.5f)
        VidzyLinearProgress(progress = 0.2f)
        VidzyLinearProgress(progress = 0f)
    }
}
