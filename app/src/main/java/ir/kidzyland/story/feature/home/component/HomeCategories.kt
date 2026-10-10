package ir.kidzyland.story.feature.home.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.model.CategoryUiModel
import ir.kidzyland.story.feature.home.HomeContract

@Composable
internal fun HomeCategories(state: HomeContract.State, onAction: (HomeContract.Action) -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(shape)
            .background(ParandeTheme.colors.primaryContainer)
            .border(1.dp, ParandeTheme.colors.borderVariant, shape)
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier
            .fillMaxWidth()
            .height(34.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .size(46.dp, 28.dp)
                        .rotate(-8f)
                        .background(ParandeTheme.colors.surfaceCard, shape),
                )
                Text(
                    stringResource(R.string.categories_title),
                    modifier = Modifier.basicMarquee(),
                    style = ParandeTheme.typography.titleMedium,
                    color = ParandeTheme.colors.textOnSurface,
                    maxLines = 1,
                )
            }
            val moreDescription = stringResource(R.string.home_categories_more)
            ParandeIconButton(
                icon = R.drawable.ic_login_back,
                onClick = { onAction(HomeContract.Action.CategoriesMoreClicked) },
                modifier = Modifier.semantics { contentDescription = moreDescription }.padding(horizontal = 16.dp),
                style = ParandeButtonStyle.Outline,
                size = ParandeButtonSize.Tiny,
            )
        }
        Crossfade(
            targetState = when {
                state.isCategoriesLoading -> HomeSectionState.Loading
                state.hasCategoriesError -> HomeSectionState.Error
                else -> HomeSectionState.Content
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(137.dp),
            label = "HomeCategories",
        ) { sectionState ->
            when (sectionState) {
                HomeSectionState.Loading -> LazyRow(contentPadding = PaddingValues(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(7, key = { it }) { HomeCategoryCard(isLoading = true) }
                }

                HomeSectionState.Error -> HomeSectionError {
                    onAction(HomeContract.Action.CategoriesRetryClicked)
                }

                HomeSectionState.Content -> LazyRow(contentPadding = PaddingValues(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.categories, key = CategoryUiModel::id) { category ->
                        HomeCategoryCard(
                            category,
                            onClick = { onAction(HomeContract.Action.CategoryClicked(category.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryCard(
    category: CategoryUiModel? = null,
    isLoading: Boolean = false,
    onClick: () -> Unit = {}
) {
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.size(114.dp, 137.dp), contentAlignment = Alignment.Center) {
        Box(Modifier
            .size(105.dp, 130.dp)
            .rotate(4f)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .clickable(enabled = category != null, role = Role.Button, onClick = onClick)
                    .background(ParandeTheme.colors.borderDefault, shape),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = 1.dp)
                        .clip(shape)
                        .border(1.dp, ParandeTheme.colors.borderDefault, shape),
                ) {
                    if (isLoading) {
                        HomeCardShimmer()
                    } else {
                        SubcomposeAsyncImage(
                            category?.imageUrl,
                            category?.name,
                            Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        ) {
                            val painterState by painter.state.collectAsState()
                            Crossfade(
                                targetState = when (painterState) {
                                    is AsyncImagePainter.State.Success -> HomeSectionState.Content
                                    is AsyncImagePainter.State.Error -> HomeSectionState.Error
                                    else -> HomeSectionState.Loading
                                },
                                label = "HomeImage",
                            ) { imageState ->
                                when (imageState) {
                                    HomeSectionState.Loading -> HomeCardShimmer()
                                    HomeSectionState.Content -> SubcomposeAsyncImageContent(Modifier.fillMaxSize())
                                    HomeSectionState.Error -> Box(
                                        Modifier
                                            .fillMaxSize()
                                            .background(ParandeTheme.colors.surfaceDisable),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HomeCardShimmer() {
    val isInspection = LocalInspectionMode.current
    Box(Modifier
        .fillMaxSize()
        .condition(!isInspection) { shimmer() }
        .background(ParandeTheme.colors.surfaceDisable))
}

@Composable
internal fun HomeSectionError(message: UiText? = null, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            message?.asString() ?: stringResource(R.string.error_server_unknown),
            style = ParandeTheme.typography.bodyMedium,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
        )
        ParandeButton(
            stringResource(R.string.categories_retry),
            onRetry,
            size = ParandeButtonSize.Small
        )
    }
}

internal enum class HomeSectionState { Loading, Content, Error }
