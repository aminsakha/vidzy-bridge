package ir.kidzyland.story.feature.categories

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.component.CategoriesGrid
import ir.kidzyland.story.feature.categories.model.CategoryUiModel

@Composable
fun AllCategoriesScreenRoot(
    onNavigateBack: () -> Unit,
    onNavigateToCategoryStories: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AllCategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            AllCategoriesContract.Effect.NavigateBack -> onNavigateBack()
            is AllCategoriesContract.Effect.NavigateToCategoryStories ->
                onNavigateToCategoryStories(effect.parentCategoryId)
        }
    }

    AllCategoriesScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun AllCategoriesScreen(
    state: AllCategoriesContract.State,
    onAction: (AllCategoriesContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(modifier = Modifier.fillMaxSize().widthIn(max = 360.dp)) {
                Crossfade(
                    targetState = state.isLoading to state.hasError,
                    modifier = Modifier.fillMaxSize(),
                    label = "AllCategoriesContentState",
                ) { (isLoading, hasError) ->
                    when {
                        isLoading ->
                            Box(
                                modifier =
                                    Modifier.fillMaxSize()
                                        .background(
                                            ParandeTheme.colors.surfaceCard.copy(alpha = 0.4f)
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                ParandeLoadingIndicator(
                                    modifier = Modifier.size(48.dp),
                                    showContainer = true,
                                )
                            }
                        hasError ->
                            ParandeFullScreenError(
                                onRetryClick = {
                                    onAction(AllCategoriesContract.Action.RetryClicked)
                                }
                            )

                        else ->
                            CategoriesGrid(
                                categories = state.categories,
                                onCategoryClick = { categoryId ->
                                    onAction(
                                        AllCategoriesContract.Action.CategoryClicked(categoryId)
                                    )
                                },
                            )
                    }
                }
                ParandeTopBar(
                    title = stringResource(R.string.categories_title),
                    actionOneIcon = R.drawable.ic_login_back,
                    onActionOneClick = { onAction(AllCategoriesContract.Action.BackClicked) },
                    modifier =
                        Modifier.padding(horizontal = 24.dp, vertical = 24.dp).condition(
                            state.isLoading
                        ) {
                            blur(3.dp)
                        },
                )
            }
        }
    }
}

@Preview(name = "دسته‌بندی‌ها", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AllCategoriesContentPreview() {
    ProvideParandeTheme {
        AllCategoriesScreen(
            state =
                AllCategoriesContract.State(
                    categories =
                        List(8) { index ->
                            CategoryUiModel(
                                id = index.toLong(),
                                name = "دسته‌بندی ${index + 1}",
                                imageUrl = null,
                            )
                        },
                    isLoading = false,
                ),
            onAction = {},
        )
    }
}

@Preview(name = "دسته‌بندی‌ها - خطا", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AllCategoriesErrorPreview() {
    ProvideParandeTheme {
        AllCategoriesScreen(
            state = AllCategoriesContract.State(isLoading = false, hasError = true),
            onAction = {},
        )
    }
}

@Preview(name = "دسته‌بندی‌ها - بارگذاری", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AllCategoriesLoadingPreview() {
    ProvideParandeTheme {
        AllCategoriesScreen(
            state = AllCategoriesContract.State(isLoading = true),
            onAction = {},
        )
    }
}
