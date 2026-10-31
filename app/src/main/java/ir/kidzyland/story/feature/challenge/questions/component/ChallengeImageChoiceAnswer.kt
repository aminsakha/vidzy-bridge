package ir.kidzyland.story.feature.challenge.questions.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.valentinilk.shimmer.shimmer
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.domain.models.challenge.QuestionOption
import ir.kidzyland.story.R

@Composable
internal fun ChallengeImageChoiceAnswer(
    options: List<QuestionOption>,
    selectedIds: Set<Long>,
    error: UiText?,
    onOptionClick: (Long) -> Unit,
) {
    val colors = ParandeTheme.colors
    Column(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            options.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    row.forEach { option ->
                        key(option.id) {
                            ImageChoiceOption(
                                option,
                                option.id in selectedIds,
                                { onOptionClick(option.id) },
                                Modifier.weight(1f),
                            )
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        AnimatedContent(
            targetState = error,
            transitionSpec = {
                (fadeIn(tween(200)) togetherWith fadeOut(tween(200))) using
                    SizeTransform(clip = false, sizeAnimationSpec = { _, _ -> tween(200) })
            },
            label = "ImageChoiceError",
        ) { message ->
            message?.let {
                Text(
                    it.asString(),
                    modifier = Modifier.padding(top = 16.dp),
                    color = colors.error,
                    style = ParandeTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ImageChoiceOption(
    option: QuestionOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = ParandeTheme.colors
    val borderColor by animateColorAsState(
        targetValue = if (selected) colors.tertiary else colors.borderDivider,
        animationSpec = tween(250),
        label = "ImageChoiceBorder",
    )
    val shape = RoundedCornerShape(6.dp)
    val isInspection = LocalInspectionMode.current
    val scale = remember { Animatable(1f) }
    var tapCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect
        scale.animateTo(0.95f, tween(70))
        scale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 500f))
    }
    Box(
        modifier
            .aspectRatio(2f)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .clip(shape)
            .border(5.dp, borderColor, shape)
            .clickable(interactionSource = null, indication = null) {
                tapCount++
                onClick()
            }
    ) {
        SubcomposeAsyncImage(
            model = option.imageUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        ) {
            val imagePainter = painter
            val state by imagePainter.state.collectAsState()
            when (state) {
                is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
                is AsyncImagePainter.State.Error ->
                    Box(
                        Modifier.fillMaxSize().background(colors.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        ParandeIconButton(
                            icon = R.drawable.ic_parande_retry,
                            size = ParandeButtonSize.Tiny,
                            onClick = imagePainter::restart,
                        )
                    }
                else ->
                    Box(
                        Modifier.fillMaxSize()
                            .condition(!isInspection) { shimmer() }
                            .background(colors.primaryContainer)
                    )
            }
        }
    }
}
