package ir.kidzyland.story.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            HomeContract.Effect.NavigateToAllCategories -> onNavigateToAllCategories()
            HomeContract.Effect.NavigateToSearch -> onNavigateToSearch()
            is HomeContract.Effect.NavigateToCategoryStories -> onNavigateToCategoryStories(effect.categoryId)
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
    val scrollState = rememberScrollState()
    val hasFullScreenError = !state.isCategoriesLoading && !state.isCharactersLoading &&
        state.hasCategoriesError && state.charactersError != null
    BoxWithConstraints(
        modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
    ) {
        Crossfade(
            targetState = hasFullScreenError,
            modifier = Modifier.fillMaxSize(),
            label = "HomeContentState",
        ) { showFullScreenError ->
            if (showFullScreenError) {
                ParandeFullScreenError(
                    onRetryClick = { onAction(HomeContract.Action.RetryClicked) },
                )
            } else {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(scrollState)
                        .heightIn(min = maxHeight).padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        HomeHeader(onSearchClick = { onAction(HomeContract.Action.SearchClicked) })
                        Spacer(Modifier.height(24.dp))
                        HomeCategories(state, onAction)
                        Spacer(Modifier.height(24.dp))
                    }
                    HomeCharacters(state, onAction)
                }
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
