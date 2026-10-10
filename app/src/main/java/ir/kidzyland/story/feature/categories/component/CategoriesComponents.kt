package ir.kidzyland.story.feature.categories.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.*
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categories.model.CategoryUiModel

@Composable
internal fun CategoriesGrid(
    categories: List<CategoryUiModel>,
    onCategoryClick: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().padding(top = 96.dp),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(items = categories, key = CategoryUiModel::id) { category ->
            CategoryItem(category = category, onClick = { onCategoryClick(category.id) })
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
                Modifier.fillMaxSize().background(ParandeTheme.colors.borderDefault, shape),
        )
        SubcomposeAsyncImage(
            model = category.imageUrl,
            contentDescription = category.name,
            modifier =
                Modifier.fillMaxSize().padding(bottom = 1.dp).clip(shape)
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
                                Modifier.fillMaxSize().condition(!isInspection) { shimmer() }
                                    .background(ParandeTheme.colors.primaryContainer),
                        )

                    CategoryImageState.Success ->
                        SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                    CategoryImageState.Error ->
                        CategoryImageFallback(name = category.name)
                }
            }
        }
    }
}

@Composable
private fun CategoryImageFallback(name: String) {
    Box(
        modifier = Modifier.fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 121.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.category_image_fallback),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().aspectRatio(121f / 106f),
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
            )
            Text(
                text = name,
                modifier = Modifier.fillMaxWidth().basicMarquee(),
                style = ParandeTheme.typography.overlineMedium,
                color = ParandeTheme.colors.textOnSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Preview(name = "کارت دسته‌بندی بدون تصویر", widthDp = 156, heightDp = 155)
@Composable
private fun CategoryImageFallbackPreview() {
    ProvideParandeTheme {
        val shape = RoundedCornerShape(10.dp)
        Box(Modifier.fillMaxSize().background(ParandeTheme.colors.borderDefault, shape)) {
            Box(
                Modifier.fillMaxSize().padding(bottom = 1.dp).clip(shape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            ) {
                CategoryImageFallback(name = "محبوب‌ترین‌ها")
            }
        }
    }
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

private enum class CategoryImageState {
    Loading,
    Success,
    Error,
}
