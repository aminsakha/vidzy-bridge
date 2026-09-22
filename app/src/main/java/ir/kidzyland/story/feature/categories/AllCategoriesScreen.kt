package ir.kidzyland.story.feature.categories

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.*
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.loading.ParandeLoadingIndicator
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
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
            Box(
                modifier = Modifier.fillMaxSize().widthIn(max = 360.dp),
            ) {
                ParandeTopBar(
                    title = stringResource(R.string.categories_title),
                    actionOneIcon = R.drawable.ic_login_back,
                    onActionOneClick = { onAction(AllCategoriesContract.Action.BackClicked) },
                    modifier =
                        Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
                            .condition(state.isLoading) {
                                blur(3.dp)
                            },
                )

                when {
                    state.hasError ->
                        CategoriesError(
                            onRetryClick = {
                                onAction(AllCategoriesContract.Action.RetryClicked)
                            },
                        )

                    !state.isLoading ->
                        CategoriesGrid(
                            categories = state.categories,
                            onCategoryClick = { categoryId ->
                                onAction(AllCategoriesContract.Action.CategoryClicked(categoryId))
                            },
                        )
                }

                if (state.isLoading) {
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .background(ParandeTheme.colors.surfaceCard.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeLoadingIndicator(
                            modifier = Modifier.size(48.dp),
                            showContainer = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoriesGrid(
    categories: List<CategoryUiModel>,
    onCategoryClick: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(top = 96.dp),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            bottom = 24.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(items = categories, key = CategoryUiModel::id) { category ->
            CategoryItem(
                category = category,
                onClick = { onCategoryClick(category.id) },
            )
        }
    }
}

@Composable
private fun CategoryItem(
    category: CategoryUiModel,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val isInspection = LocalInspectionMode.current

    Box(
        modifier =
            Modifier.fillMaxWidth().height(155.dp).clickable(
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .background(ParandeTheme.colors.borderDefault, shape),
        )
        SubcomposeAsyncImage(
            model = category.imageUrl,
            contentDescription = category.name,
            modifier =
                Modifier.fillMaxSize()
                    .padding(bottom = 1.dp)
                    .clip(shape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            contentScale = ContentScale.Crop,
        ) {
            val painterState by painter.state.collectAsState()
            val imageState =
                when (painterState) {
                    is AsyncImagePainter.State.Success -> CategoryImageState.Success
                    is AsyncImagePainter.State.Error -> CategoryImageState.Error
                    else -> CategoryImageState.Loading
                }

            Crossfade(
                targetState = imageState,
                modifier = Modifier.fillMaxSize(),
                label = "CategoryImageState",
            ) { state ->
                when (state) {
                    CategoryImageState.Loading ->
                        Box(
                            modifier =
                                Modifier.fillMaxSize()
                                    .condition(!isInspection) {
                                        shimmer()
                                    }
                                    .background(ParandeTheme.colors.primaryContainer),
                        )

                    CategoryImageState.Success ->
                        SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                    CategoryImageState.Error ->
                        Box(
                            modifier =
                                Modifier.fillMaxSize()
                                    .background(ParandeTheme.colors.primaryContainer),
                        )
                }
            }
        }
    }
}

private enum class CategoryImageState {
    Loading,
    Success,
    Error,
}

@Composable
internal fun CategoriesError(onRetryClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, top = 104.dp, end = 24.dp),
    ) {
        Box(
            modifier =
                Modifier.fillMaxWidth().height(199.dp)
                    .background(ParandeTheme.colors.borderDefault, shape),
        )
        Column(
            modifier =
                Modifier.fillMaxWidth().height(198.dp).clip(shape)
                    .background(ParandeTheme.colors.surface)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape)
                    .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Text(
                    text = stringResource(R.string.categories_error_title),
                    style = ParandeTheme.typography.labelSmall,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.categories_error_description),
                    style = ParandeTheme.typography.labelSmall,
                    color = ParandeTheme.colors.textBrand,
                    textAlign = TextAlign.Center,
                )
            }
            ParandeButton(
                text = stringResource(R.string.categories_retry),
                onClick = onRetryClick,
                modifier = Modifier.padding(top = 32.dp).width(163.dp),
                size = ParandeButtonSize.Medium,
                leadingIcon = R.drawable.ic_retry,
            )
        }
    }
}

private val previewCategories =
    List(8) { index ->
        CategoryUiModel(
            id = index.toLong(),
            name = "دسته‌بندی ${index + 1}",
            imageUrl = null,
        )
    }

@Preview(name = "دسته‌بندی‌ها", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun AllCategoriesContentPreview() {
    ProvideParandeTheme {
        AllCategoriesScreen(
            state = AllCategoriesContract.State(categories = previewCategories, isLoading = false),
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
