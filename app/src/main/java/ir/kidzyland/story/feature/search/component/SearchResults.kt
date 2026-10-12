package ir.kidzyland.story.feature.search.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.stories.component.StoryGridCard
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
internal fun SearchLoading() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ParandeLoadingIndicator(
            modifier = Modifier.size(48.dp),
            showContainer = true,
        )
    }
}

@Composable
internal fun SearchResults(
    stories: LazyPagingItems<SearchStoryUiModel>,
    onRetryClick: () -> Unit,
    onStoryClick: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 24.dp, top = 96.dp, end = 24.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(
            count = stories.itemCount,
            key = { index -> "${stories.peek(index)?.entityId}-$index" },
        ) { index ->
            stories[index]?.let { story ->
                StoryGridCard(
                    title = story.title,
                    imageUrl = story.imageUrl,
                    rate = story.rate,
                    onClick = { onStoryClick(story.entityId) },
                )
            }
        }

        when (stories.loadState.append) {
            LoadState.Loading ->
                item(key = "search-append-loading", span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeLoadingIndicator(
                            modifier = Modifier.size(40.dp),
                            showContainer = true,
                        )
                    }
                }

            is LoadState.Error ->
                item(key = "search-append-error", span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeButton(
                            text = stringResource(R.string.search_retry),
                            onClick = onRetryClick,
                            modifier = Modifier.width(163.dp),
                            size = ParandeButtonSize.Medium,
                            leadingIcon = CoreUiR.drawable.ic_parande_retry,
                        )
                    }
                }

            is LoadState.NotLoading -> Unit
        }
    }
}
