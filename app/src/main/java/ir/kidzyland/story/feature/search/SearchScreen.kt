package ir.kidzyland.story.feature.search

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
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
import ir.kidzyland.story.feature.search.component.SearchEmpty
import ir.kidzyland.story.feature.search.component.SearchInput
import ir.kidzyland.story.feature.search.component.SearchLoading
import ir.kidzyland.story.feature.search.component.SearchPromptIllustration
import ir.kidzyland.story.feature.search.component.SearchResults
import ir.kidzyland.story.feature.search.model.SearchStoryUiModel
import kotlinx.coroutines.flow.flowOf

@Composable
fun SearchScreenRoot(
    onStoryClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pagingRequest by viewModel.stories.collectAsStateWithLifecycle()
    val (requestId, storiesFlow) = pagingRequest
    val stories = storiesFlow.collectAsLazyPagingItems()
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
            hasActiveSearch = state.hasActiveSearch && requestId > 0,
            refreshLoadState = stories.loadState.refresh,
            itemCount = stories.itemCount,
            suggestionsLoadState = state.suggestionsLoadState,
        )

    LaunchedEffect(requestId, stories.loadState, stories.itemCount, state.hasActiveSearch) {
        if (
            requestId > 0 && state.hasActiveSearch &&
            stories.loadState.refresh is LoadState.NotLoading &&
            stories.loadState.append.endOfPaginationReached && stories.itemCount == 0
        ) {
            viewModel.onAction(SearchContract.Action.EmptySearchCompleted(requestId))
        }
    }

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

@OptIn(ExperimentalLayoutApi::class)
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
    var isSearchFocused by remember { mutableStateOf(false) }
    val showIllustration =
        (contentState == SearchContentState.Default || contentState == SearchContentState.Pending) &&
            !(isSearchFocused && WindowInsets.isImeVisible)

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
                        stories = state.suggestions,
                        onStoryClick = onStoryClick,
                    )

                SearchContentState.Error -> ParandeFullScreenError(onRetryClick = onPagingRetry)
            }
        }

        AnimatedVisibility(
            visible = showIllustration,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
            label = "SearchIllustrationVisibility",
        ) {
            SearchPromptIllustration()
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
            onFocusChanged = { isSearchFocused = it },
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp),
        )
    }
}

@Preview(name = "جستجو", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun SearchScreenPreview(
    @PreviewParameter(SearchPreviewProvider::class) scenario: SearchPreviewScenario,
) {
    val stories = remember(scenario) { flowOf(PagingData.from(scenario.stories)) }
        .collectAsLazyPagingItems()
    ProvideParandeTheme {
        SearchScreen(
            state = scenario.state,
            stories = stories,
            contentState = scenario.contentState,
            onAction = {},
            onVoiceClick = {},
            onSearchClick = {},
            onPagingRetry = {},
            onStoryClick = {},
        )
    }
}
