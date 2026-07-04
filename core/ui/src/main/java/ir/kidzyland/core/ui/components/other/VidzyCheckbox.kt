package ir.kidzyland.core.ui.components.other

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyCheckboxSize(
    val clickableSize: Dp,
    val checkboxSize: Dp,
    val checkboxRadius: Dp,
    val checkmarkWidth: Dp,
    val checkmarkHeight: Dp,
    val checkmarkStrokeWidth: Dp,
) {
    Tiny(
        clickableSize = 24.dp,
        checkboxSize = 20.dp,
        checkboxRadius = 4.dp,
        checkmarkWidth = 10.152f.dp,
        checkmarkHeight = 7.5.dp,
        checkmarkStrokeWidth = 2.dp,
    ),
    Small(
        clickableSize = 32.dp,
        checkboxSize = 26.667f.dp,
        checkboxRadius = 5.333f.dp,
        checkmarkWidth = 13.536f.dp,
        checkmarkHeight = 10.dp,
        checkmarkStrokeWidth = 2.667f.dp,
    ),
}

enum class VidzyCheckboxState {
    Default,
    Error,
    Success,
    Disabled,
}

@Composable
fun VidzyCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    state: VidzyCheckboxState = VidzyCheckboxState.Default,
    size: VidzyCheckboxSize = VidzyCheckboxSize.Tiny,
    onClick: (() -> Unit)? = null,
) {
    val checkboxSize = size
    val shape = RoundedCornerShape(checkboxSize.checkboxRadius)
    val fillColor = state.checkedFillColor()
    val borderColor = state.uncheckedBorderColor()
    val animatedFillColor by
    animateColorAsState(
        targetValue = if (checked) fillColor else Color.Transparent,
        animationSpec = tween(durationMillis = 300),
        label = "VidzyCheckboxFill",
    )
    val animatedBorderColor by
    animateColorAsState(
        targetValue = if (checked) fillColor else borderColor,
        animationSpec = tween(durationMillis = 160),
        label = "VidzyCheckboxBorder",
    )
    val checkmarkProgress by
    animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "VidzyCheckboxCheckmark",
    )

    Box(
        modifier =
            modifier
                .size(checkboxSize.clickableSize)
                .clickable(
                    enabled = onClick != null && state != VidzyCheckboxState.Disabled,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    onClick?.invoke()
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(checkboxSize.checkboxSize)
                    .clip(shape)
                    .background(animatedFillColor, shape)
                    .border(1.dp, animatedBorderColor, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (checkmarkProgress > 0f) {
                Canvas(
                    modifier =
                        Modifier
                            .width(checkboxSize.checkmarkWidth)
                            .height(checkboxSize.checkmarkHeight)
                ) {
                    val checkmarkSize = drawContext.size
                    val firstStart =
                        Offset(checkmarkSize.width * 0.18f, checkmarkSize.height * 0.52f)
                    val firstEnd = Offset(checkmarkSize.width * 0.42f, checkmarkSize.height * 0.74f)
                    val secondEnd =
                        Offset(checkmarkSize.width * 0.84f, checkmarkSize.height * 0.26f)
                    val firstProgress = (checkmarkProgress * 2f).coerceIn(0f, 1f)
                    val secondProgress = ((checkmarkProgress - 0.5f) * 2f).coerceIn(0f, 1f)

                    drawLine(
                        color = Color.White,
                        start = firstStart,
                        end = firstStart.lerp(firstEnd, firstProgress),
                        strokeWidth = checkboxSize.checkmarkStrokeWidth.toPx(),
                        cap = StrokeCap.Round,
                    )
                    if (secondProgress > 0f) {
                        drawLine(
                            color = Color.White,
                            start = firstEnd,
                            end = firstEnd.lerp(secondEnd, secondProgress),
                            strokeWidth = checkboxSize.checkmarkStrokeWidth.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VidzyCheckboxState.checkedFillColor(): Color =
    when (this) {
        VidzyCheckboxState.Default -> VidzyTheme.colors.brandPrimary
        VidzyCheckboxState.Error -> VidzyTheme.colors.error
        VidzyCheckboxState.Success -> VidzyTheme.colors.success
        VidzyCheckboxState.Disabled -> VidzyTheme.colors.surfaceDisable
    }

@Composable
private fun VidzyCheckboxState.uncheckedBorderColor(): Color =
    when (this) {
        VidzyCheckboxState.Default -> VidzyTheme.colors.borderDefault
        VidzyCheckboxState.Error -> VidzyTheme.colors.error
        VidzyCheckboxState.Success -> VidzyTheme.colors.success
        VidzyCheckboxState.Disabled -> VidzyTheme.colors.textDisable
    }

private fun Offset.lerp(end: Offset, fraction: Float): Offset =
    Offset(x = x + (end.x - x) * fraction, y = y + (end.y - y) * fraction)

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 220, heightDp = 220)
@Composable
private fun VidzyCheckboxInteractivePreview() {
    val states =
        listOf(
            VidzyCheckboxState.Default,
            VidzyCheckboxState.Error,
            VidzyCheckboxState.Success,
            VidzyCheckboxState.Disabled,
        )
    val sizes = listOf(VidzyCheckboxSize.Tiny, VidzyCheckboxSize.Small)

    ProvideVidzyTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            sizes.forEach { checkboxSize ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    states.forEach { checkboxState ->
                        var unchecked by
                        remember(checkboxSize, checkboxState) { mutableStateOf(false) }
                        var checked by
                        remember(checkboxSize, checkboxState) { mutableStateOf(true) }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            VidzyCheckbox(
                                checked = unchecked,
                                size = checkboxSize,
                                state = checkboxState,
                                onClick = { unchecked = !unchecked },
                            )
                            VidzyCheckbox(
                                checked = checked,
                                size = checkboxSize,
                                state = checkboxState,
                                onClick = { checked = !checked },
                            )
                        }
                    }
                }
            }
        }
    }
}
