package ir.kidzyland.core.ui.components.story

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.button.rememberParandePressOffset
import ir.kidzyland.core.ui.components.rating.ParandeRatingStar
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StoryGridCard(
    title: String,
    imageUrl: String?,
    rate: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(10.dp)
    val imageShape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
    val titleShape = RoundedCornerShape(8.dp)
    val isInspection = LocalInspectionMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressOffset = rememberParandePressOffset(interactionSource, 1.dp)
    val clickAfterPress = rememberParandeClickAfterPress(onClick)
    val pressOffsetModifier = Modifier.offset { IntOffset(0, pressOffset.value.roundToInt()) }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(148.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = clickAfterPress,
                )
                .background(ParandeTheme.colors.borderDefault, cardShape),
    ) {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = title,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .then(pressOffsetModifier)
                    .clip(imageShape)
                    .border(1.dp, ParandeTheme.colors.borderDefault, imageShape),
            contentScale = ContentScale.Crop,
        ) {
            val painterState by painter.state.collectAsState()
            val imageState =
                when (painterState) {
                    is AsyncImagePainter.State.Success -> StoryImageState.Success
                    is AsyncImagePainter.State.Error -> StoryImageState.Error
                    else -> StoryImageState.Loading
                }

            Crossfade(
                targetState = imageState,
                modifier = Modifier.fillMaxSize(),
                label = "StoryGridImageState",
            ) { state ->
                when (state) {
                    StoryImageState.Loading ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .condition(!isInspection) { shimmer() }
                                    .background(ParandeTheme.colors.surfaceDisable),
                        )

                    StoryImageState.Success ->
                        SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())

                    StoryImageState.Error ->
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .background(ParandeTheme.colors.surfaceDisable),
                        )
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(40.dp).align(Alignment.BottomCenter),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = 1.dp)
                        .offset(y = 1.dp)
                        .background(ParandeTheme.colors.borderDefault, titleShape),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = 1.dp)
                        .then(pressOffsetModifier)
                        .clip(titleShape)
                        .background(ParandeTheme.colors.surface)
                        .border(1.dp, ParandeTheme.colors.borderDefault, titleShape)
                        .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = title,
                    modifier = Modifier.basicMarquee(),
                    style =
                        ParandeTheme.typography.caption.copy(
                            color = ParandeTheme.colors.onSurface,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )
            }
        }

        StoryRating(
            rate = rate,
            modifier = Modifier.align(Alignment.TopEnd).then(pressOffsetModifier).padding(start = 8.dp, top = 8.dp),
        )
    }
}

@Composable
private fun StoryRating(
    rate: Float,
    modifier: Modifier = Modifier,
) {
    if (!rate.isFinite() || rate <= 0f) return

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier =
                modifier
                    .height(21.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(ParandeTheme.colors.surfaceDisable)
                    .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = formatRate(rate),
                style =
                    ParandeTheme.typography.labelTiny.copy(
                        color = ParandeTheme.colors.textBrand,
                    ),
                maxLines = 1,
            )
            ParandeRatingStar(rating = rate)
        }
    }
}

private fun formatRate(rate: Float): String {
    val normalizedRate = rate.coerceIn(0f, 5f)
    return if (normalizedRate % 1f == 0f) {
        normalizedRate.roundToInt().toString()
    } else {
        String.format(Locale.US, "%.1f", normalizedRate)
    }
}

private enum class StoryImageState {
    Loading,
    Success,
    Error,
}
