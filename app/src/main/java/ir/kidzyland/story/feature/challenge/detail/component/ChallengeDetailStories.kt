package ir.kidzyland.story.feature.challenge.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.chip.ParandeChip
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicator
import ir.kidzyland.core.ui.components.indicator.ParandePagerIndicatorStyle
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.challenge.detail.ChallengeDetailContract
import ir.kidzyland.story.feature.challenge.detail.model.ChallengeStoryUiModel

@Composable
internal fun ChallengeDetailStories(
    stories: List<ChallengeStoryUiModel>,
    onAction: (ChallengeDetailContract.Action) -> Unit,
) {
    val pagerState = rememberPagerState { stories.size }
    val shape = RoundedCornerShape(10.dp)
    val isInspection = LocalInspectionMode.current
    val layoutDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                pageSpacing = 24.dp,
                key = { index -> "${stories[index].id}-$index" },
            ) { page ->
                val story = stories[page]
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    Box(
                        Modifier.fillMaxWidth().height(154.dp).background(ParandeTheme.colors.borderDefault, shape)
                            .padding(bottom = 1.dp).clip(shape).border(1.dp, ParandeTheme.colors.borderDefault, shape),
                        contentAlignment = Alignment.Center,
                    ) {
                        SubcomposeAsyncImage(
                            model = story.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                Box(Modifier.fillMaxSize().condition(!isInspection) { shimmer() }.background(ParandeTheme.colors.surface))
                            },
                        )
                        ParandeIconButton(
                            icon = R.drawable.ic_player_play,
                            onClick = rememberParandeClickAfterPress({ onAction(ChallengeDetailContract.Action.StoryClicked(story.id)) }),
                            size = ParandeButtonSize.Large,
                            iconGlyphSize = 32.dp,
                        )
                        if (stories.size > 1) {
                            ParandeChip(
                                text = story.title,
                                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                            )
                        }
                    }
                }
            }
            if (stories.size > 1) {
                ParandePagerIndicator(
                    pageCount = stories.size,
                    currentPageFraction = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    style = ParandePagerIndicatorStyle.WithoutContainer,
                )
            }
        }
    }
}
