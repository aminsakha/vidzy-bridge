package ir.kidzyland.story.feature.search.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.component.SuggestedStoryCard
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel

@Composable
internal fun SearchEmpty(
    modifier: Modifier= Modifier,
    stories: LazyPagingItems<SearchStoryUiModel>,
    onStoryClick: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, top = 104.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "search-empty-state") {
            Column(
                modifier = Modifier.fillMaxWidth().height(186.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.search_no_results),
                    style = ParandeTheme.typography.titleLarge,
                    color = ParandeTheme.colors.textBrand,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Image(
                    painter = painterResource(R.drawable.search_no_results),
                    contentDescription = null,
                    modifier = Modifier.size(width = 112.dp, height = 147.dp),
                    contentScale = ContentScale.FillBounds,
                )
            }
        }

        item(key = "search-empty-spacing") {
            Spacer(modifier = Modifier.height(59.dp))
        }

        item(key = "search-suggestions-title") {
            SearchSuggestionsTitle()
        }

        item(key = "search-suggestions-spacing") {
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(
            count = minOf(stories.itemCount, SUGGESTED_STORIES_LIMIT),
            key = { index -> "suggested-${stories.peek(index)?.entityId}-$index" },
        ) { index ->
            stories[index]?.let { story ->
                Column {
                    SuggestedStoryCard(
                        title = story.title,
                        episode = story.episode,
                        imageUrl = story.imageUrl,
                        onClick = { onStoryClick(story.entityId) },
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchSuggestionsTitle() {
    Box(modifier = Modifier.fillMaxWidth().height(34.dp)) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .size(width = 52.dp, height = 34.dp)
                    .rotate(-10f).offset(x= (-12).dp)
                    .clip(RoundedCornerShape(2.dp)).background(ParandeTheme.colors.surfaceCard),
        )
        Text(
            text = stringResource(R.string.search_suggested_stories),
            modifier = Modifier.align(Alignment.TopStart).padding(top = 6.dp, end = 16.dp),
            style = ParandeTheme.typography.titleMedium,
            color = ParandeTheme.colors.textOnSurface,
            maxLines = 1,
        )
    }
}

private const val SUGGESTED_STORIES_LIMIT = 4
