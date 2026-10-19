package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicator
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicatorStyle
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import java.util.concurrent.TimeUnit

@Composable
internal fun PlayerGallery(
    state: PlayerContract.State,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAction: (PlayerContract.Action) -> Unit = {},
    isFullscreen: Boolean = false,
    onFullscreenChange: (Boolean) -> Unit = {},
) {
    val pagerState = rememberPagerState { state.slides.size }
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    val boundaries = remember(state.slides, state.durationMs) {
        state.slides.playbackBoundaries(state.durationMs)
    }
    val playbackPage = if (state.slides.isNotEmpty() && state.durationMs > 0L) {
        boundaries.galleryPageAt(state.positionMs).coerceIn(0, state.slides.lastIndex)
    } else null
    LaunchedEffect(playbackPage, state.gallerySnapToPage, if (state.gallerySnapToPage) state.positionMs else null) {
        val page = playbackPage ?: return@LaunchedEffect
        if (dragged && !state.gallerySnapToPage) return@LaunchedEffect
        if (pagerState.currentPage != page || pagerState.currentPageOffsetFraction != 0f) {
            pagerState.animateScrollToPage(page)
        }
    }

    BoxWithConstraints(
        modifier = modifier.condition(!isFullscreen) {
            aspectRatio(360f / 200f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(ParandeTheme.colors.surfaceBackground)
        },
    ) {
        val galleryWidth = maxWidth
        val galleryHeight = maxHeight
        PlayerFullscreen(
            enabled = isFullscreen,
            state = state,
            onAction = onAction,
            onExit = { onFullscreenChange(false) },
            modifier = Modifier.fillMaxSize(),
        ) { controlsVisible ->
            val pageHeight by animateDpAsState(
                targetValue = if (isFullscreen) {
                    minOf(
                        galleryHeight * (if (controlsVisible) 205f else 278f) / 360f,
                        galleryWidth * 0.9f * 205f / 435f,
                    )
                } else galleryHeight,
                animationSpec = tween(240),
                label = "PlayerGalleryHeight",
            )
            val pageOffset by animateDpAsState(
                targetValue = if (isFullscreen && controlsVisible) -galleryHeight * 13.5f / 360f else 0.dp,
                animationSpec = tween(240),
                label = "PlayerGalleryOffset",
            )
            val pageWidth = minOf(pageHeight * 435f / 205f, galleryWidth)
            if (state.slides.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                            .height(if (isFullscreen) pageHeight.coerceAtMost(galleryHeight) else galleryHeight)
                            .align(Alignment.Center).offset(y = pageOffset),
                        pageSize = if (isFullscreen) PageSize.Fixed(pageWidth) else PageSize.Fill,
                        pageSpacing = when {
                            !isFullscreen -> 0.dp
                            controlsVisible -> 24.dp
                            else -> 16.dp
                        },
                        contentPadding = PaddingValues(
                            horizontal = if (isFullscreen) (galleryWidth - pageWidth) / 2 else 0.dp,
                        ),
                    ) { page ->
                        Box(Modifier.fillMaxSize().condition(isFullscreen) {
                            clip(RoundedCornerShape(19.dp))
                                .border(1.dp, ParandeTheme.colors.surfaceCard.copy(alpha = 0.8f), RoundedCornerShape(19.dp))
                        }) {
                            PlayerGalleryImage(
                                imageUrl = state.slides[page].imageUrl,
                                title = state.details?.title.orEmpty(),
                            )
                        }
                    }
                }
            }

            if (!isFullscreen) {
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
                            onClick = rememberParandeClickAfterPress({ onFullscreenChange(true) }),
                            modifier = Modifier.semantics { contentDescription = fullscreenLabel },
                            size = ParandeButtonSize.Small,
                            color = ParandeButtonColor.Secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerGalleryImage(imageUrl: String, title: String) {
    val isInspection = LocalInspectionMode.current
    SubcomposeAsyncImage(
        model = imageUrl,
        contentDescription = title,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        loading = {
            Box(
                Modifier.fillMaxSize().condition(!isInspection) { shimmer() }
                    .background(ParandeTheme.colors.primaryContainer),
            )
        },
        success = {
            SubcomposeAsyncImageContent(modifier = Modifier.graphicsLayer { alpha = 0.8f })
        },
        error = {
            Box(Modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground))
        },
    )
}

/** Playback boundaries between images; the final image stays visible until audio ends. */
internal fun List<PlayerSlideUiModel>.playbackBoundaries(durationMs: Long): List<Long> {
    if (size < 2 || durationMs <= 0L) return emptyList()

    var totalMs = 0L
    val boundaries = mutableListOf<Long>()
    for (slide in this) {
        val seconds = slide.durationSeconds?.takeIf { it > 0 }
        val imageDurationMs = seconds?.let { TimeUnit.SECONDS.toMillis(it.toLong()) }
        if (imageDurationMs == null || imageDurationMs > durationMs - totalMs) {
            return List(size - 1) { index ->
                val step = index + 1L
                durationMs / size * step + durationMs % size * step / size
            }
        }
        totalMs += imageDurationMs
        boundaries.add(totalMs)
    }
    return boundaries.dropLast(1)
}

private fun List<Long>.galleryPageAt(positionMs: Long): Int =
    indexOfFirst { positionMs.coerceAtLeast(0L) < it }.takeIf { it >= 0 } ?: size
