package ir.kidzyland.core.ui.components.progress

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ParandeProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val targetFraction = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = 500f,
            visibilityThreshold = 0.0001f,
        ),
        label = "ParandeProgress",
    )
    val fraction = animatedFraction.coerceIn(0f, 1f)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val colors = ParandeTheme.colors
    val textStyle = ParandeTheme.typography.caption.copy(color = colors.textBrand)
    val percentage = (fraction * 100).roundToInt().toString().map { '۰' + (it - '0') }.joinToString("")

    Row(
        modifier =
            modifier
                .width(328.dp)
                .height(18.dp)
                .clearAndSetSemantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!isRtl) {
            BasicText(text = "$percentage٪", style = textStyle, maxLines = 1)
        }
        Canvas(modifier = Modifier.weight(1f).height(8.dp)) {
            drawRoundRect(
                color = colors.primaryContainer,
                cornerRadius = CornerRadius(size.height / 2),
            )
            if (fraction > 0f && size.width > 0f) {
                val fillWidth = size.width * fraction
                val left = if (layoutDirection == LayoutDirection.Rtl) size.width - fillWidth else 0f
                val right = left + fillWidth
                val radius = minOf(size.height, fillWidth) / 2
                val fillPath =
                    Path().apply {
                        addRoundRect(RoundRect(left, 0f, right, size.height, CornerRadius(radius)))
                    }
                clipPath(fillPath) {
                    drawRect(color = colors.brandPrimary)
                    var stripeX = right - 0.982.dp.toPx() + 9.9501.dp.toPx()
                    while (stripeX >= left - 3.dp.toPx()) {
                        drawLine(
                            color = colors.tertiary,
                            start = Offset(stripeX, -1.dp.toPx()),
                            end = Offset(stripeX - 11.5464.dp.toPx(), size.height + 1.dp.toPx()),
                            strokeWidth = 3.dp.toPx(),
                        )
                        stripeX -= 9.9501.dp.toPx()
                    }
                }
            }
        }
        if (isRtl) {
            BasicText(text = "$percentage٪", style = textStyle, maxLines = 1)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 88)
@Composable
private fun ParandeProgressLivePreview() {
    var percentage by remember { mutableIntStateOf(0) }
    var steppedPercentage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            for (value in 1..100) {
                percentage = value
                delay(600.milliseconds)
            }
            delay(1000.milliseconds)
            percentage = 0
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            for (value in listOf(0, 20, 50, 70, 100)) {
                steppedPercentage = value
                delay(900.milliseconds)
            }
        }
    }

    ProvideParandeTheme {
        Column(
            modifier = Modifier.background(ParandeTheme.colors.surfaceCard).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ParandeProgress(progress = steppedPercentage / 100f)
            ParandeProgress(progress = percentage / 100f)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 164)
@Composable
private fun ParandeProgressPreview() {
    ProvideParandeTheme {
        Column(
            modifier = Modifier.background(ParandeTheme.colors.surfaceCard).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ParandeProgress(progress = 0f)
            ParandeProgress(progress = 0.5f)
            ParandeProgress(progress = 0.7f)
            ParandeProgress(progress = 1f)
        }
    }
}
