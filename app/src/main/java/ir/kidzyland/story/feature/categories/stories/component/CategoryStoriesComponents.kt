package ir.kidzyland.story.feature.categories.stories.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.stories.CategoryStoriesContract
import ir.kidzyland.story.feature.categories.stories.model.CategoryFilterUiModel
import ir.kidzyland.story.feature.categories.stories.model.CategoryStoryUiModel
import ir.kidzyland.story.feature.component.StoryGridCard

@Composable
internal fun CategoryStoriesLoading() {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(ParandeTheme.colors.surfaceBackground),
        contentAlignment = Alignment.Center,
    ) {
        ParandeLoadingIndicator(
            modifier = Modifier.size(48.dp),
            showContainer = true,
        )
    }
}

@Composable
internal fun CategoryStoriesGrid(
    parentCategoryId: Long?,
    children: List<CategoryFilterUiModel>,
    selectedCategoryId: Long?,
    stories: LazyPagingItems<CategoryStoryUiModel>,
    onFilterSelected: (Long) -> Unit,
    onPagingRetry: () -> Unit,
    onStoryClick: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding =
            PaddingValues(
                start = 24.dp,
                //   top = 66.dp,
                end = 24.dp,
                bottom = 24.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (parentCategoryId != null && children.isNotEmpty()) {
            item(
                key = "category-filters",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                CategoryFilters(
                    parentCategoryId = parentCategoryId,
                    children = children,
                    selectedCategoryId = selectedCategoryId,
                    onFilterSelected = onFilterSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        items(
            count = stories.itemCount,
            key = { index -> "${stories.peek(index)?.entityId}-$index" },
        ) { index ->
            stories[index]?.let { story ->
                StoryGridCard(
                    title = story.name,
                    imageUrl = story.previewImageUrl,
                    rate = story.rate,
                    onClick = { onStoryClick(story.entityId) },
                )
            }
        }

        when (stories.loadState.append) {
            LoadState.Loading ->
                item(
                    key = "append-loading",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeLoadingIndicator(
                            modifier = Modifier.size(40.dp),
                            showContainer = true,
                        )
                    }
                }

            is LoadState.Error ->
                item(
                    key = "append-error",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeButton(
                            text = stringResource(R.string.categories_retry),
                            onClick = onPagingRetry,
                            modifier = Modifier.width(163.dp),
                            size = ParandeButtonSize.Medium,
                            leadingIcon = ir.kidzyland.core.ui.R.drawable.ic_parande_retry,
                        )
                    }
                }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun CategoryFilters(
    parentCategoryId: Long,
    children: List<CategoryFilterUiModel>,
    selectedCategoryId: Long?,
    onFilterSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters =
        listOf(
            CategoryFilterUiModel(
                id = parentCategoryId,
                name = stringResource(R.string.category_stories_all),
            ),
        ) + children

    FlowRow(
        modifier = modifier.padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { filter ->
            key(filter.id) {
                val selected = filter.id == selectedCategoryId
                ParandeButton(
                    text = filter.name,
                    onClick = { onFilterSelected(filter.id) },
                    style =
                        if (selected) {
                            ParandeButtonStyle.Filled
                        } else {
                            ParandeButtonStyle.Outline
                        },
                    color = ParandeButtonColor.Secondary,
                    size = ParandeButtonSize.Small,
                )
            }
        }
    }
}

internal fun resolveScreenContentState(
    metadataLoadState: CategoryStoriesContract.MetadataLoadState,
    refreshLoadState: LoadState,
): ScreenContentState =
    when {
        metadataLoadState == CategoryStoriesContract.MetadataLoadState.Error ->
            ScreenContentState.Error

        refreshLoadState is LoadState.Error -> ScreenContentState.Error
        metadataLoadState != CategoryStoriesContract.MetadataLoadState.Success ->
            ScreenContentState.Loading

        refreshLoadState is LoadState.Loading -> ScreenContentState.Loading
        else -> ScreenContentState.Content
    }

internal enum class ScreenContentState {
    Loading,
    Error,
    Content,
}

internal val previewStories =
    listOf(
        CategoryStoryUiModel(1L, "خاله پیرزن خسته", null, 3.1f),
        CategoryStoryUiModel(2L, "حسین قلی غصه خورک", null, 4f),
        CategoryStoryUiModel(3L, "خاله پیرزن خسته", null, 2.4f),
        CategoryStoryUiModel(4L, "خاله پیرزن خسته", null, 5f),
    )
