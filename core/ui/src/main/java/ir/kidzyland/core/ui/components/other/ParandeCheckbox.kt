package ir.kidzyland.core.ui.components.other

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeCheckboxState {
    Default,
    Error,
    Success,
    Disabled,
}

@Composable
fun ParandeCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    state: ParandeCheckboxState = ParandeCheckboxState.Default,
    onClick: (() -> Unit)? = null,
) {
    val targetColor = state.checkboxColor()
    val backgroundColor by
        animateColorAsState(
            targetValue = if (checked) targetColor else Color.Transparent,
            label = "parandeCheckboxBackground",
        )
    val borderColor by
        animateColorAsState(targetValue = targetColor, label = "parandeCheckboxBorder")
    val tickProgress by
        animateFloatAsState(targetValue = if (checked) 1f else 0f, label = "parandeCheckboxTick")
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier =
            modifier.size(24.dp).clickable(
                enabled = onClick != null && state != ParandeCheckboxState.Disabled,
                interactionSource = interactionSource,
                indication = null,
            ) {
                onClick?.invoke()
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier.size(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(backgroundColor)
                    .border(1.dp, borderColor, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (tickProgress > 0f) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val firstStart = Offset(size.width * 0.18f, size.height * 0.52f)
                    val middle = Offset(size.width * 0.42f, size.height * 0.74f)
                    val secondEnd = Offset(size.width * 0.84f, size.height * 0.26f)
                    val firstProgress = tickProgress.coerceIn(0f, 0.5f) / 0.5f
                    val secondProgress = ((tickProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)

                    drawLine(
                        color = Color.White,
                        start = firstStart,
                        end = firstStart.lerp(middle, firstProgress),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    if (secondProgress > 0f) {
                        drawLine(
                            color = Color.White,
                            start = middle,
                            end = middle.lerp(secondEnd, secondProgress),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ParandeCheckboxState.checkboxColor(): Color =
    when (this) {
        ParandeCheckboxState.Default -> ParandeTheme.colors.brandPrimary
        ParandeCheckboxState.Error -> ParandeTheme.colors.error
        ParandeCheckboxState.Success -> ParandeTheme.colors.success
        ParandeCheckboxState.Disabled -> ParandeTheme.colors.textDisable
    }

private fun Offset.lerp(end: Offset, fraction: Float): Offset =
    Offset(x = x + (end.x - x) * fraction, y = y + (end.y - y) * fraction)

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 220, heightDp = 360)
@Composable
private fun ParandeCheckboxInteractivePreview() {
    ProvideParandeTheme(darkTheme = false) {
        val unchecked = remember { mutableStateOf(false) }
        val checked = remember { mutableStateOf(true) }

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            listOf(
                    ParandeCheckboxState.Default,
                    ParandeCheckboxState.Error,
                    ParandeCheckboxState.Success,
                    ParandeCheckboxState.Disabled,
                )
                .forEach { state ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ParandeCheckbox(
                            checked = unchecked.value,
                            state = state,
                            onClick =
                                if (state == ParandeCheckboxState.Disabled) null
                                else {
                                    { unchecked.value = !unchecked.value }
                                },
                        )
                        ParandeCheckbox(
                            checked = checked.value,
                            state = state,
                            onClick =
                                if (state == ParandeCheckboxState.Disabled) null
                                else {
                                    { checked.value = !checked.value }
                                },
                        )
                    }
                }
        }
    }
}
