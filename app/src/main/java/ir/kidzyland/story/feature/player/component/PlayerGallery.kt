package ir.kidzyland.story.feature.player.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicator
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicatorStyle
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract

@Composable
internal fun PlayerGallery(
    state: PlayerContract.State,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { state.slides.size }
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    val boundaries = remember(state.slides, state.durationMs) {
        state.slides.playbackBoundaries(state.durationMs)
    }
    val playbackPage = if (state.slides.isNotEmpty() && state.durationMs > 0L) {
        boundaries.galleryPageAt(state.positionMs).coerceIn(0, state.slides.lastIndex)
    } else null
    // Progress ticks must not cancel/restart a running pager animation.
    LaunchedEffect(playbackPage, state.gallerySnapToPage, if (state.gallerySnapToPage) state.positionMs else null) {
        val page = playbackPage ?: return@LaunchedEffect
        if (dragged && !state.gallerySnapToPage) return@LaunchedEffect
        if (pagerState.currentPage != page || pagerState.currentPageOffsetFraction != 0f) {
            pagerState.animateScrollToPage(page)
        }
    }

    Box(
        modifier = modifier.aspectRatio(360f / 200f)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(ParandeTheme.colors.surfaceBackground),
    ) {
        if (state.slides.isNotEmpty()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    PlayerGalleryImage(imageUrl = state.slides[page].imageUrl, title = state.details?.title.orEmpty())
                }
            }
        }

        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(24.dp)
                .background(Brush.verticalGradient(
                    0f to Color.Transparent,
                    0.44f to ParandeTheme.colors.surfaceBackground,
                )),
        )

        if (state.slides.size > 1) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                ParandePagerIndicator(
                    pageCount = state.slides.size,
                    currentPageFraction = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
                    style = ParandePagerIndicatorStyle.WithContainer,
                    dotSpacing = 4.dp,
                )
            }
        }

        val backLabel = stringResource(R.string.player_back)
        val fullscreenLabel = stringResource(R.string.player_fullscreen)
        // The DS top bar groups actions together; this overlay needs opposite-edge actions.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ParandeIconButton(
                    icon = R.drawable.ic_login_back,
                    onClick = rememberParandeClickAfterPress(onBackClick),
                    modifier = Modifier.semantics { contentDescription = backLabel },
                    size = ParandeButtonSize.Small,
                )
                ParandeIconButton(
                    icon = R.drawable.ic_player_fullscreen,
                    onClick = {},
                    modifier = Modifier.semantics { contentDescription = fullscreenLabel },
                    size = ParandeButtonSize.Small,
                    color = ParandeButtonColor.Secondary,
                )
            }
        }
    }
}
