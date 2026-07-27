package ir.vidzy.app.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.domain.model.HomeProduct
import kotlinx.coroutines.delay
import mx.platacard.pagerindicator.PagerIndicatorOrientation
import mx.platacard.pagerindicator.PagerWormIndicator
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun HomeBannerCarousel(
    banners: List<HomeProduct>,
    onBannerClick: (HomeProduct) -> Unit,
) {
    if (banners.isEmpty()) return

    val bottomGradientColor = VidzyTheme.colors.surfaceBackground
    val brush = remember(bottomGradientColor) {
        Brush.verticalGradient(
            colors =
                listOf(
                    Color.Transparent,
                    bottomGradientColor.copy(alpha = 0.35f),
                    bottomGradientColor.copy(alpha = 0.75f),
                    bottomGradientColor,
                ),
        )
    }
    val pageCount = if (banners.size == 1) 1 else Int.MAX_VALUE
    val initialPage =
        if (banners.size == 1) {
            0
        } else {
            val middle = Int.MAX_VALUE / 2
            middle - middle % banners.size
        }
    val pagerState =
        rememberPagerState(
            initialPage = initialPage,
            pageCount = { pageCount },
        )
    val indicatorPageFraction =
        remember(pagerState, banners.size) {
            derivedStateOf {
                val wrappedPage = pagerState.currentPage % banners.size
                val pageFraction = wrappedPage + pagerState.currentPageOffsetFraction

                pageFraction.coerceIn(
                    minimumValue = 0f,
                    maximumValue = banners.lastIndex.toFloat(),
                )
            }
        }

    LaunchedEffect(banners, pagerState) {
        if (banners.size <= 1) return@LaunchedEffect

        while (true) {
            delay(BANNER_AUTO_SCROLL_DELAY_MILLIS.milliseconds)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .aspectRatio(BANNER_ASPECT_RATIO),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            reverseLayout = true,
            userScrollEnabled = banners.size > 1,
        ) { page ->
            val banner = banners[page % banners.size]
            HomeImage(
                imageHash =
                    banner.thumbnail?.takeIf { it.isNotBlank() }
                        ?: banner.gifHash,
                contentDescription = banner.name,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clickable { onBannerClick(banner) },
            )
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = brush
                    )
        )
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = brush
                    )
        )

        if (banners.size > 1) {
            PagerWormIndicator(
                pageCount = banners.size,
                currentPageFraction = indicatorPageFraction,
                activeDotColor = Color.White,
                dotColor = Color.White.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset {
                        IntOffset(
                            x = -24.dp.roundToPx(),
                            y = -16.dp.roundToPx()
                        )
                    }
                        .padding(bottom = 10.dp),
                activeDotSize = 8.dp,
                minDotSize = 6.dp,
                space = 6.dp,
                dotCount = banners.size,
                orientation = PagerIndicatorOrientation.Horizontal,
            )
        }
    }
}

private const val BANNER_ASPECT_RATIO = 1f
private const val BANNER_AUTO_SCROLL_DELAY_MILLIS = 5_000L
