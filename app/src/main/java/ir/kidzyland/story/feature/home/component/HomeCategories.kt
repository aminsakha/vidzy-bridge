package ir.kidzyland.story.feature.home.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.transitionFactory
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.error.ParandeSectionError
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.Category
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.home.HomeContract
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun HomeCategories( state: HomeContract.State, onAction: (HomeContract.Action) -> Unit) {
    Crossfade(
        targetState = !state.isCategoriesLoading && state.hasCategoriesError,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        label = "HomeCategoriesError",
    ) { hasError ->
        if (hasError) {
            ParandeSectionError(
                onRetryClick = { onAction(HomeContract.Action.CategoriesRetryClicked) },
            )
        } else {
            HomeCategoriesCard(state, onAction)
        }
    }
}

@Composable
private fun HomeCategoriesCard(state: HomeContract.State, onAction: (HomeContract.Action) -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ParandeTheme.colors.primaryContainer)
            .border(1.dp, ParandeTheme.colors.borderVariant, shape)
            .padding(vertical = 17.dp),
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
                onClick = rememberParandeClickAfterPress({ onAction(HomeContract.Action.CategoriesMoreClicked) }),
                modifier = Modifier.semantics { contentDescription = moreDescription }.padding(horizontal = 16.dp),
                style = ParandeButtonStyle.Outline,
                size = ParandeButtonSize.Tiny,
            )
        }
        var hasShownScrollHint by rememberSaveable { mutableStateOf(false) }
        Crossfade(
            targetState = state.isCategoriesLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(137.dp),
            label = "HomeCategories",
        ) { isLoading ->
            if (isLoading) {
                LazyRow(contentPadding = PaddingValues(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(7, key = { it }) { index ->
                        HomeCategoryCard(isLoading = true, hasShadow = index == 0)
                    }
                }
            } else {
                val listState = rememberLazyListState()
                val hintDistancePx = with(LocalDensity.current) { 32.dp.toPx() }
                LaunchedEffect(listState, state.categories.isNotEmpty()) {
                    if (hasShownScrollHint || state.categories.isEmpty()) return@LaunchedEffect
                    if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
                    delay(400L.milliseconds)
                    hasShownScrollHint = true
                    if (!listState.canScrollForward || listState.isScrollInProgress) return@LaunchedEffect
                    val spec = tween<Float>(durationMillis = 420, easing = FastOutSlowInEasing)
                    val scrolled = listState.animateScrollBy(hintDistancePx, spec)
                    if (scrolled > 0f) {
                        delay(120L.milliseconds)
                        listState.animateScrollBy(-scrolled, spec)
                    }
                }
                LazyRow(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(
                        state.categories,
                        key = { index, category -> "${category.id}-$index" },
                    ) { index, category ->
                        HomeCategoryCard(
                            category,
                            hasShadow = index == 0,
                            onClick = { onAction(HomeContract.Action.CategoryClicked(category.id)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryCard(
    category: Category? = null,
    isLoading: Boolean = false,
    hasShadow: Boolean = false,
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
                    .condition(hasShadow) {
                        dropShadow(
                            shape = shape,
                            shadow = Shadow(
                                radius = 4.dp,
                                spread = 0.dp,
                                color = Color.Black.copy(alpha = 0.25f),
                                offset = DpOffset(0.dp, 4.dp),
                            ),
                        )
                    }
                    .clip(shape)
                    .clickable(enabled = category != null, role = Role.Button, onClick = onClick)
                    .background(ParandeTheme.colors.borderDefault, shape),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = 1.dp)
                        .clip(shape)
                        .background(ParandeTheme.colors.surfaceDisable)
                        .border(1.dp, ParandeTheme.colors.borderDefault, shape),
                ) {
                    if (isLoading) {
                        HomeCardShimmer()
                    } else {
                        val context = LocalContext.current
                        val imageUrl = category?.image
                        val request = remember(context, imageUrl) {
                            ImageRequest.Builder(context)
                                .data(imageUrl)
                                .transitionFactory(HomeArtworkTransition)
                                .build()
                        }
                        AsyncImage(
                            model = request,
                            contentDescription = category?.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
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
