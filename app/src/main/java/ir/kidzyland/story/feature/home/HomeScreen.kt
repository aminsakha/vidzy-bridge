package ir.kidzyland.story.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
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
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            HomeContract.Effect.NavigateToAllCategories -> onNavigateToAllCategories()
            HomeContract.Effect.NavigateToSearch -> onNavigateToSearch()
            HomeContract.Effect.NavigateToInteractiveStories -> onNavigateToInteractiveStories()
            is HomeContract.Effect.NavigateToCategoryStories -> onNavigateToCategoryStories(effect.categoryId)
            is HomeContract.Effect.NavigateToCharacterStories ->
                onNavigateToCharacterStories(effect.characterId, effect.characterName)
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
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column {
                    HomeHeader(
                        onSearchClick = { onAction(HomeContract.Action.SearchClicked) },
                        onInteractiveStoriesClick = { onAction(HomeContract.Action.InteractiveStoriesClicked) },
                    )
                }
                HomeCategories(state, onAction)
                HomeCharacters(state, onAction)
            }
        }
    }
}

@Preview(name = "خانه ـ بارگذاری", widthDp = 360, heightDp = 680, locale = "fa")
@Preview(name = "خانه ـ صفحه بلند", widthDp = 412, heightDp = 900, locale = "fa")
@Composable
private fun HomeScreenPreview() {
    ProvideParandeTheme {
        HomeScreen(
            state = HomeContract.State(isCategoriesLoading = true, isCharactersLoading = true),
            onAction = {},
        )
    }
}

@Preview(name = "خانه ـ خطای هر دو بخش", widthDp = 360, heightDp = 680, locale = "fa")
@Composable
private fun HomeScreenErrorPreview() {
    ProvideParandeTheme {
        HomeScreen(
            state = HomeContract.State(
                hasCategoriesError = true,
                charactersError = UiText.StringResource(R.string.error_server_unknown),
            ),
            onAction = {},
        )
    }
}
