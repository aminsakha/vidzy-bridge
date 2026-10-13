package ir.kidzyland.story.feature.categorystories.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categorystories.model.CategoryFilterUiModel
import ir.kidzyland.story.feature.categorystories.model.CategoryStoryUiModel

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
    categoryFilters: List<CategoryFilterUiModel>,
    selectedCategoryId: Long?,
    stories: LazyPagingItems<CategoryStoryUiModel>,
    onFilterSelected: (Long) -> Unit,
    onPagingRetry: () -> Unit,
    onStoryClick: (Long) -> Unit,
) {
    StoriesGrid(stories, onPagingRetry, onStoryClick) {
        if (parentCategoryId != null && categoryFilters.isNotEmpty()) {
            item(key = "category-filters", span = { GridItemSpan(maxLineSpan) }) {
                CategoryFilters(
                    parentCategoryId = parentCategoryId,
                    categoryFilters = categoryFilters,
                    selectedCategoryId = selectedCategoryId,
                    onFilterSelected = onFilterSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CategoryFilters(
    parentCategoryId: Long,
    categoryFilters: List<CategoryFilterUiModel>,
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
        ) + categoryFilters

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
