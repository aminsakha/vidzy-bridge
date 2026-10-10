package ir.kidzyland.story.feature.search.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.component.StoryGridCard
import ir.kidzyland.story.feature.component.SuggestedStoryCard
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
internal fun SearchInput(
    query: String,
    showClear: Boolean,
    onQueryChanged: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier =
            modifier
                .height(48.dp)
                .background(ParandeTheme.colors.borderDefault, shape),
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp)
                    .clip(shape)
                    .background(ParandeTheme.colors.secondaryContainer)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            textStyle =
                ParandeTheme.typography.labelSmall.copy(
                    color = ParandeTheme.colors.textBrand,
                ),
            cursorBrush = SolidColor(ParandeTheme.colors.textBrand),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            BasicText(
                                text = stringResource(R.string.search_hint),
                                style =
                                    ParandeTheme.typography.labelSmall.copy(
                                        color = ParandeTheme.colors.textOnSurfaceVariant,

                                    ),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }

                    if (showClear) {
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_search_clear,
                            contentDescription = stringResource(R.string.search_clear_action),
                            onClick = onClearClick,
                        )
                    } else {
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_search,
                            contentDescription = stringResource(R.string.search_action),
                            onClick = onSearchClick,
                        )
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_voice,
                            contentDescription = stringResource(R.string.search_voice_action),
                            onClick = onVoiceClick,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun SearchActionButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    ParandeIconButton(
        icon = icon,
        onClick = onClick,
        modifier = Modifier.semantics { this.contentDescription = contentDescription },
        color = ParandeButtonColor.Tertiary,
        size = ParandeButtonSize.Small,
    )
}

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
                            leadingIcon = R.drawable.ic_retry,
                        )
                    }
                }

            is LoadState.NotLoading -> Unit
        }
    }
}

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

@Composable
internal fun SearchError(onRetryClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 104.dp, end = 24.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(199.dp)
                    .background(ParandeTheme.colors.borderDefault, shape),
        )
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(shape)
                    .background(ParandeTheme.colors.surface)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape)
                    .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.search_error_title),
                style = ParandeTheme.typography.labelSmall,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.search_error_description),
                style = ParandeTheme.typography.labelSmall,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            ParandeButton(
                text = stringResource(R.string.search_retry),
                onClick = onRetryClick,
                modifier = Modifier.padding(top = 32.dp).width(163.dp),
                size = ParandeButtonSize.Medium,
                leadingIcon = R.drawable.ic_retry,
            )
        }
    }
}

internal fun resolveSearchContentState(
    query: String,
    hasActiveSearch: Boolean,
    refreshLoadState: LoadState,
    itemCount: Int,
    firstItemIsSearchResult: Boolean?,
): SearchContentState =
    when {
        query.trim().length < MIN_QUERY_LENGTH -> SearchContentState.Default
        !hasActiveSearch -> SearchContentState.Pending
        refreshLoadState is LoadState.Loading -> SearchContentState.Loading
        refreshLoadState is LoadState.Error -> SearchContentState.Error
        firstItemIsSearchResult == false -> SearchContentState.Empty
        itemCount > 0 -> SearchContentState.Content
        else -> SearchContentState.Pending
    }

private const val MIN_QUERY_LENGTH = 2

internal enum class SearchContentState {
    Default,
    Pending,
    Loading,
    Content,
    Empty,
    Error,
}

private const val SUGGESTED_STORIES_LIMIT = 4
