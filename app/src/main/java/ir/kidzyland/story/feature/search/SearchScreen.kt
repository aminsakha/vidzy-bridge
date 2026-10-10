package ir.kidzyland.story.feature.search

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.search.component.SearchContentState
import ir.kidzyland.story.feature.search.component.SearchEmpty
import ir.kidzyland.story.feature.search.component.SearchInput
import ir.kidzyland.story.feature.search.component.SearchLoading
import ir.kidzyland.story.feature.search.component.SearchResults
import ir.kidzyland.story.feature.search.component.resolveSearchContentState
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import ir.kidzyland.story.feature.search.model.previewSearchResults
import ir.kidzyland.story.feature.search.model.previewSuggestedStories
import kotlinx.coroutines.flow.flowOf

@Composable
fun SearchScreenRoot(
    onStoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stories = viewModel.stories.collectAsLazyPagingItems()
    val toastHost = LocalParandeToastHost.current
    val voicePrompt = stringResource(R.string.search_voice_prompt)
    val voiceSearchLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data
                    ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    ?.firstOrNull()
                    ?.let { query ->
                        viewModel.onAction(SearchContract.Action.VoiceQueryReceived(query))
                    }
            }
        }
    val voiceSearchIntent =
        remember(voicePrompt) {
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
        }
    val contentState =
        resolveSearchContentState(
            query = state.query,
            hasActiveSearch = state.hasActiveSearch,
            refreshLoadState = stories.loadState.refresh,
            itemCount = stories.itemCount,
            firstItemIsSearchResult =
                if (stories.itemCount > 0) stories.peek(0)?.isSearchResult else null,
        )

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            is SearchContract.Effect.ShowMessage -> {
                toastHost.show(effect.message, ParandeTopToastType.Error)
            }
        }
    }

    SearchScreen(
        state = state,
        stories = stories,
        contentState = contentState,
        onAction = viewModel::onAction,
        onVoiceClick = {
            try {
                voiceSearchLauncher.launch(voiceSearchIntent)
            } catch (_: ActivityNotFoundException) {
                viewModel.onAction(SearchContract.Action.VoiceSearchUnavailable)
            }
        },
        onSearchClick = {
            keyboardController?.hide()
        },
        onPagingRetry = stories::retry,
        onStoryClick = onStoryClick,
        modifier = modifier,
    )
}

@Composable
private fun SearchScreen(
    state: SearchContract.State,
    stories: LazyPagingItems<SearchStoryUiModel>,
    contentState: SearchContentState,
    onAction: (SearchContract.Action) -> Unit,
    onVoiceClick: () -> Unit,
    onSearchClick: () -> Unit,
    onPagingRetry: () -> Unit,
    onStoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(ParandeTheme.colors.surfaceBackground),
        ) {
            Crossfade(
                targetState = contentState,
                modifier = Modifier.fillMaxSize(),
                label = "SearchContentState",
            ) { currentState ->
                when (currentState) {
                    SearchContentState.Default,
                    SearchContentState.Pending,
                    -> Unit

                    SearchContentState.Loading -> SearchLoading()
                    SearchContentState.Content ->
                        SearchResults(
                            stories = stories,
                            onRetryClick = onPagingRetry,
                            onStoryClick = onStoryClick,
                        )

                    SearchContentState.Empty ->
                        SearchEmpty(
                            stories = stories,
                            onStoryClick = onStoryClick,
                        )

                    SearchContentState.Error -> ParandeFullScreenError(onRetryClick = onPagingRetry)
                }
            }

            SearchInput(
                query = state.query,
                showClear =
                    contentState != SearchContentState.Default &&
                        contentState != SearchContentState.Pending,
                onQueryChanged = { query ->
                    onAction(SearchContract.Action.QueryChanged(query))
                },
                onClearClick = { onAction(SearchContract.Action.ClearClicked) },
                onSearchClick = onSearchClick,
                onVoiceClick = onVoiceClick,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 24.dp, end = 24.dp),
            )
        }
    }
}

@Preview(name = "جستجو - پیش‌فرض", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchDefaultPreview() {
    val stories = flowOf(PagingData.empty<SearchStoryUiModel>()).collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = SearchContract.State(),
            stories = stories,
            contentState = SearchContentState.Default,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}

@Preview(name = "جستجو - بارگذاری", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchLoadingPreview() {
    val stories = flowOf(PagingData.empty<SearchStoryUiModel>()).collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = SearchContract.State(query = "قصه", hasActiveSearch = true),
            stories = stories,
            contentState = SearchContentState.Loading,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}

@Preview(name = "جستجو - نتیجه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchContentPreview() {
    val stories = flowOf(PagingData.from(previewSearchResults)).collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = SearchContract.State(query = "قصه", hasActiveSearch = true),
            stories = stories,
            contentState = SearchContentState.Content,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}

@Preview(name = "جستجو - بدون نتیجه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchEmptyPreview() {
    val stories = flowOf(PagingData.from(previewSuggestedStories)).collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = SearchContract.State(query = "قصه ناشناخته", hasActiveSearch = true),
            stories = stories,
            contentState = SearchContentState.Empty,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}

@Preview(name = "جستجو - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchErrorPreview() {
    val stories = flowOf(PagingData.empty<SearchStoryUiModel>()).collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = SearchContract.State(query = "قصه", hasActiveSearch = true),
            stories = stories,
            contentState = SearchContentState.Error,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}
