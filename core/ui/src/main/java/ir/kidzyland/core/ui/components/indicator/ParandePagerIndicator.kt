package ir.kidzyland.core.ui.components.indicator

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
) {
    if (pageCount <= 0) return

    val lastPage = pageCount - 1
    val indicatorPageFraction =
        rememberUpdatedState(
            newValue = currentPageFraction.coerceIn(0f, lastPage.toFloat()),
        )

    Box(
        modifier =
            modifier
                .size(width = 48.dp, height = 14.dp)
                .then(
                    if (style == ParandePagerIndicatorStyle.WithContainer) {
                        Modifier.background(
                            color = ParandeTheme.colors.surfaceCard,
                            shape = RoundedCornerShape(7.dp),
                        )
                    } else {
                        Modifier
                    },
                ),
        contentAlignment = Alignment.Center,
    ) {
        PagerWormIndicator(
            pageCount = pageCount,
            currentPageFraction = indicatorPageFraction,
            activeDotColor = ParandeTheme.colors.brandPrimary,
            dotColor = ParandeTheme.colors.tertiary,
            activeDotSize = 6.dp,
            minDotSize = 6.dp,
            space = 2.dp,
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
