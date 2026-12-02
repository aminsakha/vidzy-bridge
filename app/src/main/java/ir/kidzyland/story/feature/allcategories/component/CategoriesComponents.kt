package ir.kidzyland.story.feature.allcategories.component

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.button.rememberParandePressOffset
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.story.R
import kotlin.math.roundToInt

@Composable
internal fun CategoriesGrid(
    categories: List<Category>,
    onCategoryClick: (Long) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        itemsIndexed(
            categories,
            key = { index, category -> "${category.id}-$index" }) { _, category ->
            CategoryItem(category = category, onClick = { onCategoryClick(category.id) })
        }
    }
}

@Composable
private fun CategoryItem(
    category: Category,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val isInspection = LocalInspectionMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressOffset = rememberParandePressOffset(interactionSource, 1.dp)
    val clickAfterPress = rememberParandeClickAfterPress(onClick)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = clickAfterPress,
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(ParandeTheme.colors.borderDefault, shape),
        )
        SubcomposeAsyncImage(
            model = category.iconSquare,
            contentDescription = category.name,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 1.dp)
                    .offset { IntOffset(0, pressOffset.value.roundToInt()) }
                    .clip(shape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            contentScale = ContentScale.Fit,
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
                                Modifier
                                    .fillMaxSize()
                                    .condition(!isInspection) { shimmer() }
                                    .background(ParandeTheme.colors.primaryContainer),
                        )

                    CategoryImageState.Success ->
                        SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                    CategoryImageState.Error ->
                        CategoryImageFallback(name = category.name.orEmpty())
                }
            }
        }
    }
}

@Composable
private fun CategoryImageFallback(name: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .heightIn(min = 155.dp)
            .background(ParandeTheme.colors.surfaceBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 121.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(R.drawable.category_image_fallback),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(121f / 106f),
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
            )
            Text(
                text = name,
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(),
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
        Box(Modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.borderDefault, shape)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 1.dp)
                    .clip(shape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape),
            ) {
                CategoryImageFallback(name = "محبوب‌ترین‌ها")
            }
        }
    }
}

private enum class CategoryImageState {
    Loading,
    Success,
    Error,
}
