package ir.kidzyland.story.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.BuildConfig
import ir.kidzyland.story.feature.crashrecovery.CrashReportContext
import ir.kidzyland.story.feature.home.component.HomeCategories
import ir.kidzyland.story.feature.home.component.HomeCharacters
import ir.kidzyland.story.feature.home.component.HomeHeader

@Composable
fun HomeScreenRoot(
    onNavigateToAllCategories: () -> Unit,
    onNavigateToCategoryStories: (Long) -> Unit,
    onNavigateToCharacterStories: (Long, String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToInteractiveStories: () -> Unit,
    onNavigateToChallengeList: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            HomeContract.Effect.NavigateToAllCategories -> onNavigateToAllCategories()
            HomeContract.Effect.NavigateToSearch -> onNavigateToSearch()
            HomeContract.Effect.NavigateToInteractiveStories -> onNavigateToInteractiveStories()
            HomeContract.Effect.NavigateToChallengeList -> onNavigateToChallengeList()
            is HomeContract.Effect.NavigateToCategoryStories -> onNavigateToCategoryStories(effect.categoryId)
            is HomeContract.Effect.NavigateToCharacterStories ->
                onNavigateToCharacterStories(effect.characterId, effect.characterName)
            is HomeContract.Effect.OpenBannerLink ->
                runCatching { uriHandler.openUri(effect.link) }
        }
    }

    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun HomeScreen(
    state: HomeContract.State,
    onAction: (HomeContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasFullScreenError = !state.isCategoriesLoading && !state.isCharactersLoading &&
            state.hasCategoriesError && state.charactersError != null
    Crossfade(
        targetState = hasFullScreenError,
        modifier = modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground),
        label = "HomeContentState",
    ) { showFullScreenError ->
        if (showFullScreenError) {
            ParandeFullScreenError(
                onRetryClick = { onAction(HomeContract.Action.RetryClicked) },
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    HomeHeader(
                        banners = state.banners,
                        onBannerLinkClick = { onAction(HomeContract.Action.BannerClicked(it)) },
                        onSearchClick = {
                            CrashReportContext.recordAction("home_search_clicked")
                            if (BuildConfig.DEBUG) error("Crash recovery test from Home search")
                            onAction(HomeContract.Action.SearchClicked)
                        },
                        onInteractiveStoriesClick = { onAction(HomeContract.Action.InteractiveStoriesClicked) },
                        onChallengeListClick = { onAction(HomeContract.Action.ChallengeListClicked) },
                    )
                }
                Box(Modifier.padding(top = 16.dp)) {
                    HomeCategories(state, onAction)
                }
                Box(Modifier.padding(top = 16.dp)) {
                    HomeCharacters(state, onAction)
                }
            }
        }
    }
}

@Preview(name = "خانه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun HomeScreenPreview(
    @PreviewParameter(HomePreviewProvider::class) scenario: HomePreviewScenario,
) {
    ProvideParandeTheme {
        HomeScreen(
            state = scenario.state,
            onAction = {},
        )
    }
}
