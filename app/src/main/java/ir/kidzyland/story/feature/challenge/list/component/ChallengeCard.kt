package ir.kidzyland.story.feature.challenge.list.component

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.button.rememberParandePressOffset
import ir.kidzyland.core.ui.components.chip.ParandeChip
import ir.kidzyland.core.ui.components.chip.ParandeChipSize
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.challenge.Challenge
import ir.kidzyland.story.R

@Composable
internal fun ChallengeCard(challenge: Challenge, onClick: () -> Unit) {
    val shape = RoundedCornerShape(if (challenge.expired) 10.dp else 12.dp)
    val isInspection = LocalInspectionMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressOffset = rememberParandePressOffset(interactionSource, 1.dp)
    Box(
        Modifier.fillMaxWidth().height(if (challenge.expired) 148.dp else 142.dp)
            .graphicsLayer { translationY = pressOffset.value }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = rememberParandeClickAfterPress(onClick),
            )
            .background(ParandeTheme.colors.borderDefault, shape),
    ) {
        SubcomposeAsyncImage(
            model = if (challenge.expired) challenge.backgroundImage
            else challenge.backgroundImageRectangular ?: challenge.backgroundImage,
            contentDescription = challenge.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().padding(bottom = if (challenge.expired) 0.dp else 1.dp)
                .clip(shape).border(1.dp, ParandeTheme.colors.borderDefault, shape),
        ) {
            val painterState by painter.state.collectAsState()
            val imageState = when (painterState) {
                is AsyncImagePainter.State.Success -> ChallengeImageState.Success
                is AsyncImagePainter.State.Error -> ChallengeImageState.Error
                else -> ChallengeImageState.Loading
            }
            Crossfade(imageState, modifier = Modifier.fillMaxSize(), label = "ChallengeImage") { state ->
                when (state) {
                    ChallengeImageState.Loading -> Box(
                        Modifier.fillMaxSize().condition(!isInspection) { shimmer() }
                            .background(ParandeTheme.colors.surface),
                    )
                    ChallengeImageState.Success -> SubcomposeAsyncImageContent(Modifier.fillMaxSize())
                    ChallengeImageState.Error -> ChallengeImageFallback(challenge.name.orEmpty())
                }
            }
        }
        if (challenge.expired) {
            ParandeChip(
                text = stringResource(R.string.challenge_list_expired),
                size = ParandeChipSize.Small,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).width(57.dp),
            )
        }
    }
}

@Composable
private fun ChallengeImageFallback(title: String) {
    Column(
        modifier = Modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Image(
            painter = painterResource(R.drawable.category_image_fallback),
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            contentScale = ContentScale.Fit,
        )
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth().basicMarquee(),
            style = ParandeTheme.typography.overlineMedium,
            color = ParandeTheme.colors.textOnSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

private enum class ChallengeImageState { Loading, Success, Error }
