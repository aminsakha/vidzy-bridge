package ir.kidzyland.story.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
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
    Column(
        modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        HomeHeader(onSearchClick = { onAction(HomeContract.Action.SearchClicked) })
        Spacer(Modifier.height(24.dp))
        HomeCategories(state, onAction)
        Spacer(Modifier.height(24.dp))
        HomeCharacters(state, onAction)
        Spacer(Modifier.height(24.dp))
    }
}

@Preview(name = "خانه ـ بارگذاری", widthDp = 360, heightDp = 680, locale = "fa")
@Composable
private fun HomeScreenPreview() {
    ProvideParandeTheme {
        HomeScreen(
            state = HomeContract.State(isCategoriesLoading = true, isCharactersLoading = true),
            onAction = {},
        )
    }
}
