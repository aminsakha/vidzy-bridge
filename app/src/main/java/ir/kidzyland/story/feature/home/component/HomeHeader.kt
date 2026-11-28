package ir.kidzyland.story.feature.home.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import ir.kidzyland.core.ui.components.banner.BannerImage
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.Banner
import ir.kidzyland.domain.models.BannerType
import ir.kidzyland.story.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds
import ir.kidzyland.core.ui.R as CoreR

@Composable
internal fun HomeHeader(
    banners: List<Banner>,
    onBannerLinkClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onInteractiveStoriesClick: () -> Unit,
    onChallengeListClick: () -> Unit,
) {
    var failedImageUrls by remember(banners) { mutableStateOf(emptySet<String>()) }
    val availableBanners = remember(banners, failedImageUrls) {
        banners.filter { it.imageUrl.isNotBlank() && it.imageUrl !in failedImageUrls }
    }
    val hasVisibleBanner = availableBanners.isNotEmpty()

    // Let the feature artwork overlap the banner while measuring the header to its visible bottom.
    Column(verticalArrangement = Arrangement.spacedBy(if (hasVisibleBanner) (-4).dp else 0.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .condition(!hasVisibleBanner) {
                    padding(bottom = 16.dp)
                },
        ) {
            if (hasVisibleBanner) {
                key(availableBanners) {
                    HomeBannerCarousel(
                        banners = availableBanners,
                        onBannerLinkClick = onBannerLinkClick,
                        onImageError = { failedUrl ->
                            failedImageUrls = failedImageUrls + failedUrl
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                    )
                }
            }
            val searchDescription = stringResource(R.string.search_action)
            ParandeIconButton(
                icon = CoreR.drawable.ic_parande_search,
                onClick = rememberParandeClickAfterPress(onSearchClick),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
                    .padding(end = 23.dp, top = 24.dp)
                    .semantics { contentDescription = searchDescription },
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HomeFeatureButton(
                image = R.drawable.challenge,
                description = stringResource(R.string.home_feature_challenge),
                onClick = onChallengeListClick,
                modifier = Modifier.weight(1f),
            )
            HomeFeatureButton(
                image = R.drawable.interactive_stories,
                description = stringResource(R.string.home_feature_interactive_stories),
                onClick = onInteractiveStoriesClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeFeatureButton(
    @DrawableRes image: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val painter = painterResource(image)
    Image(
        painter = painter,
        contentDescription = description,
        modifier = modifier
            .aspectRatio(painter.intrinsicSize.width / painter.intrinsicSize.height)
            .clickable(
                role = Role.Button,
                onClick = rememberParandeClickAfterPress(onClick),
            ),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun HomeBannerCarousel(
    banners: List<Banner>,
    onBannerLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    onImageError: (String) -> Unit = {},
) {
    val canLoop = banners.size > 1
    val middlePage = Int.MAX_VALUE / 2
    val initialPage = if (canLoop) middlePage - middlePage % banners.size else 0
    val pagerState = rememberPagerState(initialPage = initialPage) {
        if (canLoop) Int.MAX_VALUE else 1
    }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(pagerState, lifecycle, canLoop, isDragged) {
        if (!canLoop || isDragged) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                delay(5_000.milliseconds)
                if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage((pagerState.currentPage + 1) % pagerState.pageCount)
                }
            }
        }
    }

    Box(modifier) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                key = { page -> "${banners[page % banners.size].entityId}-$page" },
            ) { page ->
                val banner = banners[page % banners.size]
                BannerImage(
                    imageUrl = banner.imageUrl,
                    link = banner.link,
                    onLinkClick = onBannerLinkClick,
                    onError = { onImageError(banner.imageUrl) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(24.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ParandeTheme.colors.surfaceBackground),
                    ),
                ),
        )
    }
}

@Preview(name = "HomeHeader - با بنر", showBackground = true)
@Composable
private fun HomeHeaderWithBannerPreview() {
    ProvideParandeTheme {
        HomeHeader(
            banners = listOf(
                Banner(
                    entityId = 1L,
                    name = "بنر تستی",
                    type = BannerType.HomePage,
                    imageUrl = "https://example.com/banner.png",
                    link = null,
                )
            ),
            onBannerLinkClick = {},
            onSearchClick = {},
            onInteractiveStoriesClick = {},
            onChallengeListClick = {},
        )
    }
}

@Preview(name = "Compact phone", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "Design reference", widthDp = 360, heightDp = 760, showBackground = true)
@Preview(name = "Large phone", widthDp = 432, heightDp = 960, showBackground = true)
@Preview(name = "Tablet", widthDp = 800, heightDp = 1024, showBackground = true)
@Composable
private fun HomeHeaderWithoutBannerPreview() {
    ProvideParandeTheme {
        HomeHeader(
            banners = emptyList(),
            onBannerLinkClick = {},
            onSearchClick = {},
            onInteractiveStoriesClick = {},
            onChallengeListClick = {},
        )
    }
}
