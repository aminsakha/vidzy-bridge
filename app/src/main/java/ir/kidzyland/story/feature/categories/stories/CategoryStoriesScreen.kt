package ir.kidzyland.story.feature.categories.stories

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.*
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.CategoriesError
import ir.kidzyland.story.feature.categories.stories.model.CategoryFilterUiModel
import ir.kidzyland.story.feature.categories.stories.model.CategoryStoryUiModel
import kotlinx.coroutines.flow.flowOf
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CategoryStoriesScreenRoot(
    parentCategoryId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryStoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedCategoryId = state.selectedCategoryId ?: parentCategoryId
    val storiesFlow = remember(selectedCategoryId) { viewModel.storiesFor(selectedCategoryId) }
    val stories = storiesFlow.collectAsLazyPagingItems()

    LaunchedEffect(parentCategoryId) {
        viewModel.onAction(CategoryStoriesContract.Action.Started(parentCategoryId))
    }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            CategoryStoriesContract.Effect.NavigateBack -> onNavigateBack()
            is CategoryStoriesContract.Effect.NavigateToPlayer ->
                onNavigateToPlayer(effect.storyId)
        }
    }

    val screenContentState =
        resolveScreenContentState(
            metadataLoadState = state.metadataLoadState,
            refreshLoadState = stories.loadState.refresh,
        )

    CategoryStoriesScreen(
        state = state,
        stories = stories,
        screenContentState = screenContentState,
        onAction = viewModel::onAction,
        onPagingRetry = stories::retry,
        modifier = modifier,
    )
}

@Composable
private fun CategoryStoriesScreen(
    state: CategoryStoriesContract.State,
    stories: LazyPagingItems<CategoryStoryUiModel>,
    screenContentState: ScreenContentState,
    onAction: (CategoryStoriesContract.Action) -> Unit,
    onPagingRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground)) {
            ParandeTopBar(
                title =
                    state.categoryName.ifBlank {
                        stringResource(R.string.categories_title)
                    },
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick = {
                    onAction(CategoryStoriesContract.Action.BackClicked)
                },
                modifier =
                    Modifier
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .condition(screenContentState == ScreenContentState.Loading) {
                            blur(3.dp)
                        },
            )

            Box(
            ) {
                Crossfade(
                    targetState = screenContentState,
                    label = "CategoryStoriesContentState",
                ) { contentState ->
                    when (contentState) {
                        ScreenContentState.Loading -> CategoryStoriesLoading()
                        ScreenContentState.Error ->
                            CategoriesError(
                                onRetryClick = {
                                    onAction(CategoryStoriesContract.Action.RetryClicked)
                                    onPagingRetry()
                                },
                            )

                        ScreenContentState.Content ->
                            CategoryStoriesGrid(
                                parentCategoryId = state.parentCategoryId,
                                children = state.children,
                                selectedCategoryId = state.selectedCategoryId,
                                stories = stories,
                                onFilterSelected = { categoryId ->
                                    onAction(
                                        CategoryStoriesContract.Action.FilterSelected(categoryId),
                                    )
                                },
                                onPagingRetry = onPagingRetry,
                                onStoryClick = { storyId ->
                                    onAction(CategoryStoriesContract.Action.StoryClicked(storyId))
                                },
                            )
                    }
                }
            }
        }

    }
}

@Composable
private fun CategoryStoriesLoading() {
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
private fun CategoryStoriesGrid(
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
                CategoryStoryItem(
                    story = story,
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
                            leadingIcon = R.drawable.ic_retry,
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

@Composable
private fun CategoryStoryItem(
    story: CategoryStoryUiModel,
    onClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(10.dp)
    val imageShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
    val titleShape = RoundedCornerShape(8.dp)
    val isInspection = LocalInspectionMode.current

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clickable(onClick = onClick)
                .background(ParandeTheme.colors.borderDefault, cardShape),
    ) {
        SubcomposeAsyncImage(
            model = story.previewImageUrl,
            contentDescription = story.name,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(imageShape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, imageShape),
            contentScale = ContentScale.Crop,
        ) {
            val painterState by painter.state.collectAsState()
            val imageState =
                when (painterState) {
                    is AsyncImagePainter.State.Success -> StoryImageState.Success
                    is AsyncImagePainter.State.Error -> StoryImageState.Error
                    else -> StoryImageState.Loading
                }

            Crossfade(
                targetState = imageState,
                modifier = Modifier.fillMaxSize(),
                label = "CategoryStoryImageState",
            ) { state ->
                when (state) {
                    StoryImageState.Loading ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .condition(!isInspection) {
                                        shimmer()
                                    }
                                    .background(ParandeTheme.colors.surfaceDisable),
                        )

                    StoryImageState.Success ->
                        SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                    StoryImageState.Error ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .background(ParandeTheme.colors.surfaceDisable),
                        )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .align(Alignment.BottomCenter),
        ) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(bottom = 1.dp)
                        .offset(y = 1.dp)
                        .background(ParandeTheme.colors.borderDefault, titleShape),
            )
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(bottom = 1.dp)
                        .clip(titleShape)
                        .background(ParandeTheme.colors.surface)
                        .border(1.dp, ParandeTheme.colors.borderDefault, titleShape)
                        .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = story.name,
                    modifier = Modifier.basicMarquee(),
                    style =
                        ParandeTheme.typography.caption.copy(
                            color = ParandeTheme.colors.onSurface,
                            lineHeight = 15.sp,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )
            }
        }

        StoryRating(
            rate = story.rate,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(start = 8.dp, top = 8.dp),
        )
    }
}

@Composable
private fun StoryRating(
    rate: Float,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier =
                modifier
                    .height(21.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ParandeTheme.colors.surfaceDisable)
                    .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = formatRate(rate),
                style =
                    ParandeTheme.typography.labelTiny.copy(
                        color = ParandeTheme.colors.textBrand,
                    ),
                maxLines = 1,
            )
            androidx.compose.foundation.Image(
                painter = painterResource(starResource(rate)),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

private fun resolveScreenContentState(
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

@DrawableRes
private fun starResource(rate: Float): Int =
    when {
        rate >= 4.5f -> R.drawable.ic_category_story_star_100
        rate >= 3.5f -> R.drawable.ic_category_story_star_70
        rate >= 3f -> R.drawable.ic_category_story_star_50
        else -> R.drawable.ic_category_story_star_20
    }

private fun formatRate(rate: Float): String {
    val normalizedRate = rate.coerceIn(0f, 5f)
    return if (normalizedRate % 1f == 0f) {
        normalizedRate.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", normalizedRate)
    }
}

private enum class ScreenContentState {
    Loading,
    Error,
    Content,
}

private enum class StoryImageState {
    Loading,
    Success,
    Error,
}

private val previewStories =
    listOf(
        CategoryStoryUiModel(1L, "خاله پیرزن خسته", null, 3.1f),
        CategoryStoryUiModel(2L, "حسین قلی غصه خورک", null, 4f),
        CategoryStoryUiModel(3L, "خاله پیرزن خسته", null, 2.4f),
        CategoryStoryUiModel(4L, "خاله پیرزن خسته", null, 5f),
    )

@Preview(name = "داستان‌های دسته‌بندی", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun CategoryStoriesContentPreview() {
    val stories = flowOf(PagingData.from(previewStories)).collectAsLazyPagingItems()
    ProvideParandeTheme {
        CategoryStoriesScreen(
            state =
                CategoryStoriesContract.State(
                    parentCategoryId = 1L,
                    categoryName = "گویش‌ها",
                    children =
                        listOf(
                            CategoryFilterUiModel(2L, "گویش فلان"),
                            CategoryFilterUiModel(3L, "گویش فلان"),
                        ),
                    selectedCategoryId = 1L,
                    metadataLoadState = CategoryStoriesContract.MetadataLoadState.Success,
                ),
            stories = stories,
            screenContentState = ScreenContentState.Content,
            onAction = {},
            onPagingRetry = {},
        )
    }
}

@Preview(name = "داستان‌های دسته‌بندی - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun CategoryStoriesErrorPreview() {
    val stories = flowOf(PagingData.empty<CategoryStoryUiModel>()).collectAsLazyPagingItems()
    ProvideParandeTheme {
        CategoryStoriesScreen(
            state = CategoryStoriesContract.State(),
            stories = stories,
            screenContentState = ScreenContentState.Error,
            onAction = {},
            onPagingRetry = {},
        )
    }
}

@Preview(
    name = "داستان‌های دسته‌بندی - بارگذاری",
    showBackground = true,
    widthDp = 360,
    heightDp = 760
)
@Composable
private fun CategoryStoriesLoadingPreview() {
    val stories = flowOf(PagingData.empty<CategoryStoryUiModel>()).collectAsLazyPagingItems()
    ProvideParandeTheme {
        CategoryStoriesScreen(
            state = CategoryStoriesContract.State(),
            stories = stories,
            screenContentState = ScreenContentState.Loading,
            onAction = {},
            onPagingRetry = {},
        )
    }
}
