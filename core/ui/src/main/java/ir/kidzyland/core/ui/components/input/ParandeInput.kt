package ir.kidzyland.core.ui.components.input

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeInputSize(val fieldHeight: Dp) {
    Small(40.dp),
    Medium(48.dp),
}

enum class ParandeInputState {
    Default,
    Active,
    Disabled,
    Error,
    Code,
}

@Composable
fun ParandeInput(
    text: String,
    helperLabel: String,
    modifier: Modifier = Modifier,
    showHelperLabel: Boolean = true,
    size: ParandeInputSize = ParandeInputSize.Small,
    state: ParandeInputState = ParandeInputState.Default,
    onClick: (() -> Unit)? = null,
) {
    val colors = ParandeTheme.colors
    val shape = RoundedCornerShape(32.dp)
    val contentColor = state.contentColor()
    val borderColor = state.borderColor()

    Column(
        modifier = modifier.width(246.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .width(246.dp)
                    .height(size.fieldHeight)
                    .clip(shape)
                    .border(2.dp, borderColor, shape)
                    .conditional(onClick != null && state != ParandeInputState.Disabled) {
                        clickable { onClick?.invoke() }
                    }
                    .padding(horizontal = 32.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                ParandeInputState.Active ->
                    Text(
                        text = text,
                        style =
                            ParandeTheme.typography.labelLarge.copy(
                                color = contentColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 16.sp,
                                textAlign = TextAlign.Center,
                            ),
                        maxLines = 1,
                    )

                ParandeInputState.Code ->
                    CodeMask(
                        modifier = Modifier.width(176.dp),
                        color = colors.textOnPrimary,
                    )

                ParandeInputState.Default,
                ParandeInputState.Disabled,
                ParandeInputState.Error ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = text,
                            modifier = Modifier.width(23.dp),
                            style =
                                ParandeTheme.typography.labelMedium.copy(
                                    color = contentColor,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 16.sp,
                                    textAlign = TextAlign.Center,
                                ),
                            maxLines = 1,
                        )
                        InputMask(
                            modifier = Modifier.width(102.dp),
                            color = contentColor,
                        )
                    }
            }
        }

        if (showHelperLabel) {
            Text(
                text = helperLabel,
                modifier = Modifier.width(246.dp),
                style =
                    ParandeTheme.typography.labelSmall.copy(
                        color = state.helperLabelColor(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Right,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun InputMask(
    modifier: Modifier,
    color: Color,
) {
    Canvas(modifier = modifier.height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Butt,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())),
        )
    }
}

@Composable
private fun CodeMask(
    modifier: Modifier,
    color: Color,
) {
    Canvas(modifier = modifier.height(1.dp)) {
        val segmentWidth = 24.dp.toPx()
        val gap = (size.width - segmentWidth * 6f) / 5f
        repeat(6) { index ->
            val startX = index * (segmentWidth + gap)
            drawLine(
                color = color,
                start = Offset(startX, size.height / 2f),
                end = Offset(startX + segmentWidth, size.height / 2f),
                strokeWidth = 1.dp.toPx(),
                cap = StrokeCap.Butt,
            )
        }
    }
}

@Composable
private fun ParandeInputState.borderColor(): Color =
    when (this) {
        ParandeInputState.Error -> ParandeTheme.colors.error
        ParandeInputState.Disabled -> ParandeTheme.colors.surfaceDisable
        ParandeInputState.Default,
        ParandeInputState.Active,
        ParandeInputState.Code -> ParandeTheme.colors.borderDivider
    }

@Composable
private fun ParandeInputState.contentColor(): Color =
    when (this) {
        ParandeInputState.Disabled -> ParandeTheme.colors.textDisable
        else -> ParandeTheme.colors.textOnPrimary
    }

@Composable
private fun ParandeInputState.helperLabelColor(): Color =
    when (this) {
        ParandeInputState.Error -> ParandeTheme.colors.error
        ParandeInputState.Disabled -> ParandeTheme.colors.textDisable
        else -> ParandeTheme.colors.textOnPrimary
    }

@Preview(showBackground = true, backgroundColor = 0xFF9E9E9E, widthDp = 560, heightDp = 510)
@Composable
private fun ParandeInputLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(ParandeInputSize.Medium, ParandeInputSize.Small).forEach { size ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ParandeInput(text = "", helperLabel = "لیبل کمکی", size = size)
                    ParandeInput(
                        text = "۰۹۳۷۷۳۹۵۱۸۰",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Active,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Disabled,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Error,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Code,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 560, heightDp = 510)
@Composable
private fun ParandeInputDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(36.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(ParandeInputSize.Medium, ParandeInputSize.Small).forEach { size ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ParandeInput(text = "", helperLabel = "لیبل کمکی", size = size)
                    ParandeInput(
                        text = "۰۹۳۷۷۳۹۵۱۸۰",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Active,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Disabled,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Error,
                    )
                    ParandeInput(
                        text = "",
                        helperLabel = "لیبل کمکی",
                        size = size,
                        state = ParandeInputState.Code,
                    )
                }
            }
        }
    }
}
