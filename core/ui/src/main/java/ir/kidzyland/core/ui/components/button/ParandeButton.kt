package ir.kidzyland.core.ui.components.button

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.colors
import kotlin.math.roundToInt

@Composable
fun ParandeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ParandeButtonStyle = ParandeButtonStyle.Filled,
    color: ParandeButtonColor = ParandeButtonColor.Primary,
    size: ParandeButtonSize = ParandeButtonSize.Medium,
    enabled: Boolean = true,
    loading: Boolean = false,
    @DrawableRes leadingIcon: Int? = null,
    @DrawableRes trailingIcon: Int? = null,
    animateColors: Boolean = false,
    iconSize: Dp = size.iconGlyphSize,
) {
    val targetColors = colors(style = style, color = color, enabled = enabled)
    val buttonColors = if (animateColors) {
        ResolvedParandeButtonColors(
            container = animateColorAsState(targetColors.container, tween(200), label = "ButtonContainer").value,
            content = animateColorAsState(targetColors.content, tween(200), label = "ButtonContent").value,
            border = animateColorAsState(targetColors.border, tween(200), label = "ButtonBorder").value,
        )
    } else targetColors

    val pressDepth = if (style == ParandeButtonStyle.Text) 0.dp else 1.dp
    val verticalPadding = (size.height - pressDepth - size.iconSize) / 2
    ParandeButtonSurface(
        modifier = modifier,
        style = style,
        size = size,
        colors = buttonColors,
        enabled = enabled,
        loading = loading,
        contentPadding = PaddingValues(
            horizontal = size.horizontalPadding,
            vertical = verticalPadding,
        ),
        onClick = onClick,
    ) {
        Crossfade(
            targetState = loading,
            label = "ParandeButtonLoading",
        ) { isLoading ->
            Box(modifier = Modifier.heightIn(min = size.iconSize), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    ParandeButtonLoadingIndicator(size = size, color = buttonColors.content)
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(size.contentSpacing),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        leadingIcon?.let { icon ->
                            ParandeButtonIcon(icon = icon, size = size, tint = buttonColors.content, iconSize = iconSize)
                        }

                        BasicText(
                            text = text,
                            modifier = Modifier.weight(1f, fill = false),
                            style = size.textStyle.copy(
                                color = buttonColors.content,
                                textAlign = TextAlign.Center,
                            ),
                        )

                        trailingIcon?.let { icon ->
                            ParandeButtonIcon(icon = icon, size = size, tint = buttonColors.content, iconSize = iconSize)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ParandeButtonSurface(
    style: ParandeButtonStyle,
    size: ParandeButtonSize,
    colors: ResolvedParandeButtonColors,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hasBorder = style != ParandeButtonStyle.Text
    val pressDepth = if (hasBorder) 1.dp else 0.dp
    val frontOffset = rememberParandePressOffset(interactionSource, pressDepth)
    val shape = RoundedCornerShape(size.cornerRadius)

    Box(
        modifier =
            modifier.heightIn(min = size.height).clickable(
                enabled = enabled && !loading,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        ParandeButtonContainer(
            modifier = Modifier.matchParentSize(),
            shape = shape,
            colors = colors,
            hasBorder = hasBorder,
            frontOffset = { IntOffset(x = 0, y = frontOffset.value.roundToInt()) },
        )

        Box(
            modifier =
                Modifier.padding(bottom = pressDepth)
                    .offset { IntOffset(x = 0, y = frontOffset.value.roundToInt()) }
                    .heightIn(min = size.height - pressDepth)
                    .clip(shape)
                    .padding(contentPadding),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
internal fun ParandeButtonContainer(
    shape: RoundedCornerShape,
    colors: ResolvedParandeButtonColors,
    hasBorder: Boolean,
    modifier: Modifier = Modifier,
    frontOffset: () -> IntOffset = { IntOffset.Zero },
) {
    val borderDepth = if (hasBorder) 1.dp else 0.dp

    Box(modifier = modifier) {
        if (hasBorder) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(bottom = borderDepth)
                        .offset { IntOffset(x = 0, y = borderDepth.roundToPx()) }
                        .background(color = colors.border, shape = shape),
            )
        }

        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .padding(bottom = borderDepth)
                    .offset { frontOffset() }
                    .then(
                        if (hasBorder) {
                            Modifier.border(BorderStroke(1.dp, colors.border), shape)
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(color = colors.container),
        )
    }
}

@Composable
internal fun ParandeButtonLoadingIndicator(
    size: ParandeButtonSize,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "ParandeButtonLoading")
    val rotation =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(animation = tween(900, easing = LinearEasing)),
            label = "ParandeButtonLoadingRotation",
        )

    Canvas(modifier = modifier.size(size.iconSize).progressSemantics()) {
        val inset = this.size.minDimension * LOADING_INDICATOR_INSET_FRACTION
        drawArc(
            color = color,
            startAngle = rotation.value,
            sweepAngle = LOADING_INDICATOR_SWEEP,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(
                width = this.size.width - (inset * 2),
                height = this.size.height - (inset * 2),
            ),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
internal fun ParandeButtonIcon(
    @DrawableRes icon: Int,
    size: ParandeButtonSize,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = size.iconGlyphSize,
) {
    Box(
        modifier = modifier.size(size.iconSize),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            colorFilter = ColorFilter.tint(tint),
        )
    }
}

private const val LOADING_INDICATOR_INSET_FRACTION = 0.2083f
private const val LOADING_INDICATOR_SWEEP = 270f
