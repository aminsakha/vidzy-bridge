package ir.kidzyland.story.feature.home.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.error.ParandeSectionError
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.home.HomeContract
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun HomeRecommendation(
    state: HomeContract.State,
    onAction: (HomeContract.Action) -> Unit
) {
    if (!state.isRecommendationLoading && !state.hasRecommendationError && state.recommendedStory == null) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.heightIn(min = 34.dp), contentAlignment = Alignment.CenterStart) {
            Box(
                Modifier
                    .size(46.dp, 28.dp)
                    .rotate(-8f)
                    .background(ParandeTheme.colors.surfaceCard, RoundedCornerShape(10.dp)),
            )
            Text(
                text = stringResource(R.string.home_recommendation_title),
                color = ParandeTheme.colors.textOnSurface,
                style = ParandeTheme.typography.titleMedium,
            )
        }
        when {
            state.isRecommendationLoading -> Box(
                Modifier
                    .fillMaxWidth()
                    .height(87.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .shimmer()
                    .background(ParandeTheme.colors.surfaceContainer),
            )

            state.hasRecommendationError -> ParandeSectionError(
                onRetryClick = { onAction(HomeContract.Action.RecommendationRetryClicked) },
            )

            else -> state.recommendedStory?.let {
                RecommendationCard(it) {
                    onAction(HomeContract.Action.RecommendationClicked)
                }
            }
        }
    }
}

@Composable
private fun RecommendationCard(story: Story, onListen: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val border = ParandeTheme.colors.borderDefault
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(border, shape)
            .clickable { onListen() }
            .padding(bottom = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .recommendationGradient()
                .border(1.dp, border, shape)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val thumbnailModifier = Modifier
                .size(69.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(ParandeTheme.colors.surface)
            if (LocalInspectionMode.current) {
                Image(
                    painter = painterResource(R.drawable.category_image_fallback),
                    contentDescription = null,
                    modifier = thumbnailModifier,
                    contentScale = ContentScale.Crop,
                )
            } else {
                AsyncImage(
                    ImageRequest.Builder(LocalPlatformContext.current)
                        .data(story.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = thumbnailModifier,
                    contentScale = ContentScale.Crop,
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 69.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = story.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .basicMarquee(),
                        color = ParandeTheme.colors.textOnSurface,
                        style = ParandeTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        maxLines = 1,
                    )
                    story.episode?.takeIf(String::isNotBlank)?.let { episode ->
                        Text(
                            text = episode,
                            color = ParandeTheme.colors.textOnSurface,
                            style = ParandeTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        )
                    }
                }
                ParandeButton(
                    text = stringResource(R.string.home_recommendation_listen),
                    onClick = onListen,
                    modifier = Modifier
                        .align(Alignment.End)
                        .width(100.dp),
                    size = ParandeButtonSize.Small,
                )
            }
        }
    }
}

@Composable
private fun Modifier.recommendationGradient(): Modifier {
    val colors = ParandeTheme.colors
    val phase = rememberInfiniteTransition(label = "Recommendation gradient").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3_000, easing = LinearEasing)),
        label = "Gradient phase",
    )
    return drawWithCache {
        val radius = size.width * 0.7f
        val lavenderColor = lerp(colors.primaryContainer, colors.borderVariant, 0.25f)
        val blueColor = lerp(colors.tertiaryContainer, colors.surfaceCard, 0.15f)
        val lavender = Brush.radialGradient(
            listOf(lavenderColor, lavenderColor.copy(alpha = 0f)),
            center = Offset.Zero,
            radius = radius,
        )
        val blue = Brush.radialGradient(
            listOf(blueColor, blueColor.copy(alpha = 0f)),
            center = Offset.Zero,
            radius = radius,
        )
        onDrawBehind {
            val angle = phase.value
            drawRect(colors.surfaceCard)
            translate(
                size.width * (0.30f + 0.30f * cos(angle)),
                size.height * (0.4f + 0.55f * sin(angle))
            ) {
                drawCircle(lavender, radius, center = Offset.Zero)
            }
            translate(
                size.width * (0.70f + 0.30f * sin(angle)),
                size.height * (0.6f + 0.55f * cos(angle))
            ) {
                drawCircle(blue, radius, center = Offset.Zero)
            }
        }
    }
}
