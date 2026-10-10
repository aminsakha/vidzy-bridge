package ir.kidzyland.story.feature.categories.stories

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.component.CategoriesError
import ir.kidzyland.story.feature.categories.stories.component.CategoryStoriesGrid
import ir.kidzyland.story.feature.categories.stories.component.CategoryStoriesLoading
import ir.kidzyland.story.feature.categories.stories.component.ScreenContentState
import ir.kidzyland.story.feature.categories.stories.component.previewStories
import ir.kidzyland.story.feature.categories.stories.component.resolveScreenContentState
import ir.kidzyland.story.feature.categories.stories.model.CategoryFilterUiModel
import ir.kidzyland.story.feature.categories.stories.model.CategoryStoryUiModel
import kotlinx.coroutines.flow.flowOf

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

    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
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
