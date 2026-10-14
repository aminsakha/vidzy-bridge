package ir.kidzyland.story.feature.player.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButton
import ir.kidzyland.core.ui.components.dialog.ParandeDialog
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun PlayerRatingDialog(onSubmit: (Int) -> Unit, onDismissRequest: () -> Unit) {
    var rating by rememberSaveable { mutableIntStateOf(0) }
    var displayedRating by remember { mutableIntStateOf(rating) }
    LaunchedEffect(rating) {
        while (displayedRating != rating) {
            val motionScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
            if (motionScale == 0f) {
                displayedRating = rating
                break
            }
            displayedRating += if (rating > displayedRating) 1 else -1
            if (displayedRating != rating) delay((55L * motionScale).toLong().milliseconds)
        }
    }
    ParandeDialog(onDismissRequest = onDismissRequest, modifier = Modifier.heightIn(min = 228.dp)) {
        Column(
            Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(
                text = stringResource(R.string.player_rating_question),
                style = ParandeTheme.typography.titleMedium,
                color = ParandeTheme.colors.textBrand,
                textAlign = TextAlign.Center,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (star in 1..5) {
                        val description = stringResource(R.string.player_rating_star, star)
                        Box(
                            Modifier.size(40.dp)
                                .semantics { contentDescription = description }
                                .selectable(
                                    selected = rating == star,
                                    onClick = { rating = star },
                                    role = Role.RadioButton,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            RatingStar(filled = star <= displayedRating)
                        }
                    }
                }
            }
            ParandeButton(
                text = stringResource(R.string.player_rating_submit),
                onClick = { onSubmit(rating) },
                enabled = rating > 0,
                modifier = Modifier.width(170.dp),
            )
        }
    }
}

@Composable
private fun RatingStar(filled: Boolean) {
    val colors = ParandeTheme.colors
    val fill by animateColorAsState(
        targetValue = if (filled) colors.yellow else Color.Transparent,
        animationSpec = tween(160),
        label = "RatingStarFill",
    )
    val scale = remember { Animatable(1f) }
    var previousFilled by remember { mutableStateOf(filled) }
    LaunchedEffect(filled) {
        if (previousFilled == filled) return@LaunchedEffect
        previousFilled = filled
        scale.animateTo(if (filled) 1.16f else 0.9f, tween(70))
        scale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 500f))
    }
    val star = ImageVector.vectorResource(R.drawable.ic_player_rating_star)
    val vectorPath = star.root[0] as VectorPath
    val path = remember(star) { PathParser().addPathNodes(vectorPath.pathData).toPath() }
    Canvas(
        modifier = Modifier.size(38.dp).graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
    ) {
        withTransform({ scale(size.width / star.viewportWidth, size.height / star.viewportHeight, Offset.Zero) }) {
            drawPath(path, fill)
            drawPath(
                path,
                colors.borderDefault,
                style = Stroke(vectorPath.strokeLineWidth, cap = vectorPath.strokeLineCap, join = vectorPath.strokeLineJoin),
            )
        }
    }
}

@Preview(name = "امتیاز به قصه",  widthDp = 360, heightDp = 280)
@Composable
private fun PlayerRatingDialogPreview() {
    var previewKey by remember { mutableIntStateOf(0) }
    ProvideParandeTheme {
        key(previewKey) {
            PlayerRatingDialog(onSubmit = { previewKey++ }, onDismissRequest = { previewKey++ })
        }
    }
}
