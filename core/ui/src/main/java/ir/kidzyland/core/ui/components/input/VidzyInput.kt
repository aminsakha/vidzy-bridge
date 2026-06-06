package ir.kidzyland.core.ui.components.input

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyInputSize(val width: Dp, val height: Dp, val horizontalPadding: Dp) {
    Medium(width = 248.dp, height = 48.dp, horizontalPadding = 36.dp),
    Large(width = 326.dp, height = 56.dp, horizontalPadding = 36.dp);

    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Medium -> VidzyTheme.typography.labelMedium
                Large -> VidzyTheme.typography.labelLarge
            }
}

enum class VidzyInputState {
    Default,
    Error,
    Success,
    Disabled,
    Active,
    Code;

    val containerColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Disabled -> VidzyTheme.colors.surfaceDisable
                Default,
                Error,
                Success,
                Active,
                Code -> VidzyTheme.colors.secondaryContainer
            }

    val borderColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Error -> VidzyTheme.colors.error
                Success -> VidzyTheme.colors.success
                Disabled -> VidzyTheme.colors.borderDisable
                Default,
                Active,
                Code -> VidzyTheme.colors.borderVariant
            }

    val inputTextColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Active,
                Code -> VidzyTheme.colors.textBrand

                Disabled -> VidzyTheme.colors.onSurfaceDisable
                Default,
                Error,
                Success -> VidzyTheme.colors.textVariant
            }

    val labelColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Error -> VidzyTheme.colors.error
                Success -> VidzyTheme.colors.success
                Disabled -> VidzyTheme.colors.textDisable
                Default,
                Active,
                Code -> VidzyTheme.colors.textVariant
            }

    val enabled: Boolean
        get() = this != Disabled
}

@Composable
fun VidzyInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: VidzyInputSize = VidzyInputSize.Medium,
    state: VidzyInputState = VidzyInputState.Default,
    showLabel: Boolean = true,
    labelText: String = "",
    prefixText: String = "",
    codeLength: Int = 5,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val shape = RoundedCornerShape(6.dp)
    val enabled = state.enabled
    val textColor = state.inputTextColor

    Column(
        modifier = modifier.width(size.width),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .height(size.height)
                    .clip(shape)
                    .background(state.containerColor, shape)
                    .border(1.dp, state.borderColor, shape)
                    .padding(horizontal = size.horizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                VidzyInputState.Code ->
                    VidzyInputCodeField(
                        value = value,
                        onValueChange = onValueChange,
                        codeLength = codeLength,
                        enabled = enabled,
                        textStyle =
                            size.textStyle.copy(
                                color = Color.Transparent,
                                textAlign = TextAlign.Center,
                            ),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                    )

                VidzyInputState.Default,
                VidzyInputState.Error,
                VidzyInputState.Success,
                VidzyInputState.Disabled,
                VidzyInputState.Active ->
                    VidzyInputTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        textStyle =
                            size.textStyle.copy(color = textColor, textAlign = TextAlign.Center),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        decoration = {
                            VidzyInputPlaceholder(
                                prefixText = prefixText,
                                textStyle =
                                    size.textStyle.copy(
                                        color = textColor,
                                        textAlign = TextAlign.Right,
                                    ),
                            )
                        },
                    )
            }
        }

        if (showLabel) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = labelText,
                style =
                    VidzyTheme.typography.caption.copy(
                        color = state.labelColor,
                        textAlign = TextAlign.End,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun VidzyInputTextField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    textStyle: TextStyle,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    decoration: (@Composable () -> Unit)? = null,
) {
    BasicTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(textStyle.color),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (value.isEmpty()) {
                    decoration?.invoke()
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun VidzyInputPlaceholder(prefixText: String, textStyle: TextStyle) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        VidzyInputDottedLine(modifier = Modifier.width(142.dp), color = VidzyTheme.colors.onPrimary)
        Text(text = prefixText, style = textStyle, maxLines = 1)
    }
}

@Composable
private fun VidzyInputCodeField(
    value: String,
    onValueChange: (String) -> Unit,
    codeLength: Int,
    enabled: Boolean,
    textStyle: TextStyle,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    val safeCodeLength = codeLength.coerceAtLeast(1)

    BasicTextField(
        modifier = Modifier.width(131.dp),
        value = value.take(safeCodeLength),
        onValueChange = { onValueChange(it.take(safeCodeLength)) },
        enabled = enabled,
        singleLine = true,
        textStyle = textStyle,
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                VidzyInputCodeSlots(codeLength = safeCodeLength)
                innerTextField()
            }
        },
    )
}

@Composable
private fun VidzyInputDottedLine(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())),
        )
    }
}

@Composable
private fun VidzyInputCodeSlots(codeLength: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.height(10.dp)) {
        val safeLength = codeLength.coerceAtLeast(1)
        val gap = 8.dp.toPx()
        val slotWidth = (size.width - gap * (safeLength - 1)) / safeLength
        val y = size.height / 2f

        repeat(safeLength) { index ->
            val startX = index * (slotWidth + gap)
            drawLine(
                color = Color.White,
                start = Offset(startX, y),
                end = Offset(startX + slotWidth, y),
                strokeWidth = 1.dp.toPx(),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 760, heightDp = 660)
@Composable
private fun VidzyInputLightPreview() {
    ProvideVidzyTheme {
        val mediumValues = remember { mutableStateMapOf<VidzyInputState, String>() }
        val largeValues = remember { mutableStateMapOf<VidzyInputState, String>() }

        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(80.dp),
            verticalAlignment = Alignment.Top,
        ) {
            listOf(VidzyInputSize.Medium to mediumValues, VidzyInputSize.Large to largeValues)
                .forEach { (size, values) ->
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        VidzyInputState.entries.forEach { state ->
                            val initialValue =
                                when (state) {
                                    VidzyInputState.Active -> "09377395180"
                                    VidzyInputState.Code -> ""
                                    else -> ""
                                }
                            val value = values.getOrPut(state) { initialValue }

                            VidzyInput(
                                value = value,
                                onValueChange = { values[state] = it },
                                size = size,
                                state = state,
                                labelText = "لیبل کمکی",
                                prefixText = "09",
                            )
                        }
                    }
                }
        }
    }
}
