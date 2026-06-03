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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

@Composable
fun ParandeLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = ParandeTheme.colors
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
                    ParandeTheme.typography.labelSmall.copy(
                        color = colors.textOnSurface,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp,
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
                        .background(colors.surfaceCardContainer)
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
                            color = colors.primaryContainer,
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

@Composable
private fun LinearProgressPreviewContent() {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        ParandeLinearProgress(progress = 1f)
        ParandeLinearProgress(progress = 0.5f)
        ParandeLinearProgress(progress = 0.1f)
        ParandeLinearProgress(progress = 0f)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 620, heightDp = 160)
@Composable
private fun ParandeLinearProgressLightPreview() {
    ProvideParandeTheme(darkTheme = false) { LinearProgressPreviewContent() }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 620, heightDp = 160)
@Composable
private fun ParandeLinearProgressDarkPreview() {
    ProvideParandeTheme(darkTheme = true) { LinearProgressPreviewContent() }
}
