package ir.kidzyland.core.ui.components.indicator

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import mx.platacard.pagerindicator.PagerIndicatorOrientation
import mx.platacard.pagerindicator.PagerWormIndicator

enum class ParandePagerIndicatorStyle {
    WithContainer,
    WithoutContainer,
}

@Composable
fun ParandePagerIndicator(
    pageCount: Int,
    currentPageFraction: Float,
    modifier: Modifier = Modifier,
    style: ParandePagerIndicatorStyle = ParandePagerIndicatorStyle.WithContainer,
    dotSpacing: Dp = 2.dp,
) {
    if (pageCount <= 0) return

    val lastPage = pageCount - 1
    val withContainer = style == ParandePagerIndicatorStyle.WithContainer
    val indicatorPageFraction =
        rememberUpdatedState(
            newValue = currentPageFraction.coerceIn(0f, lastPage.toFloat()),
        )

    Box(
        modifier =
            modifier
                .condition(withContainer, ifFalse = { size(width = 48.dp, height = 14.dp) }) {
                    widthIn(min = 48.dp)
                        .height(14.dp)
                        .background(
                            color = ParandeTheme.colors.surfaceCard,
                            shape = RoundedCornerShape(5.dp),
                        )
                        .padding(4.dp)
                },
        contentAlignment = Alignment.Center,
    ) {
        PagerWormIndicator(
            pageCount = pageCount,
            currentPageFraction = indicatorPageFraction,
            activeDotColor = ParandeTheme.colors.brandPrimary,
            dotColor = ParandeTheme.colors.tertiary,
            activeDotSize = 6.dp,
            minDotSize = 6.dp,
            space = dotSpacing,
            dotCount = pageCount,
            orientation = PagerIndicatorOrientation.Horizontal,
        )
    }
}

@Preview(showBackground = true, widthDp = 120, heightDp = 80)
@Composable
private fun ParandePagerIndicatorPreview() {
    val previewFraction = remember { Animatable(0f) }

    LaunchedEffect(previewFraction) {
        while (true) {
            for (targetPage in 1 until 4) {
                previewFraction.animateTo(
                    targetValue = targetPage.toFloat(),
                    animationSpec = tween(durationMillis = 700, easing = LinearEasing),
                )
            }
            for (targetPage in 2 downTo 0) {
                previewFraction.animateTo(
                    targetValue = targetPage.toFloat(),
                    animationSpec = tween(durationMillis = 700, easing = LinearEasing),
                )
            }
        }
    }

    ProvideParandeTheme {
        Column(
            modifier =
                Modifier
                    .background(ParandeTheme.colors.surfaceBackground)
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandePagerIndicator(
                pageCount = 4,
                currentPageFraction = previewFraction.value,
            )
            ParandePagerIndicator(
                pageCount = 4,
                currentPageFraction = previewFraction.value,
                style = ParandePagerIndicatorStyle.WithoutContainer,
            )
        }
    }
}
