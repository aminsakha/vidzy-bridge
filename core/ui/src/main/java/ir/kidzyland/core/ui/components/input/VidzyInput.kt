package ir.kidzyland.core.ui.components.input

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme
import kotlinx.coroutines.launch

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
    Code,
    Plain;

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
                Plain,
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
                Plain,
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
                Plain,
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
                Plain,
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
                Modifier
                    .fillMaxWidth()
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
                                color = textColor,
                                textAlign = TextAlign.Center,
                                letterSpacing = 8.sp,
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

                VidzyInputState.Plain ->
                    VidzyInputTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        textStyle =
                            size.textStyle.copy(color = textColor, textAlign = TextAlign.Center),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        decoration = {
                            VidzyInputPlaceholderWithOutDottedLine(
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
                        textAlign = TextAlign.Start,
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
private fun VidzyInputPlaceholderWithOutDottedLine(prefixText: String, textStyle: TextStyle) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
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
    val hapticFeedback = LocalHapticFeedback.current
    var digitEntryPulse by remember { mutableIntStateOf(0) }
    var digitExitPulse by remember { mutableIntStateOf(0) }
    var animatedSlotStart by remember { mutableIntStateOf(-1) }
    var animatedSlotEnd by remember { mutableIntStateOf(-1) }
    var isCodeFieldFocused by remember { mutableStateOf(false) }
    val exitingDigits = remember { mutableStateMapOf<Int, Char>() }

    BasicTextField(
        modifier =
            Modifier
                .width(CODE_FIELD_WIDTH)
                .onFocusChanged { focusState ->
                    isCodeFieldFocused = focusState.isFocused
                },
        value = value.take(safeCodeLength),
        onValueChange = { newValue ->
            val currentCode = value.take(safeCodeLength)
            val updatedCode = newValue.take(safeCodeLength)
            val removedDigitIndexes =
                if (updatedCode.length < currentCode.length) {
                    (updatedCode.length until currentCode.length).toList()
                } else {
                    emptyList()
                }
            val changedNewDigitIndexes =
                updatedCode.indices.filter { index ->
                    updatedCode[index].isDigit() &&
                            (index >= currentCode.length ||
                                    currentCode.getOrNull(index) != updatedCode[index])
                }
            val hasNewDigit =
                updatedCode.length > currentCode.length && changedNewDigitIndexes.isNotEmpty()

            if (hasNewDigit) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                exitingDigits.clear()
                animatedSlotStart = changedNewDigitIndexes.first()
                animatedSlotEnd = changedNewDigitIndexes.last()
                digitEntryPulse += 1
            }

            if (removedDigitIndexes.isNotEmpty()) {
                exitingDigits.clear()
                removedDigitIndexes.firstOrNull()?.let { index ->
                    currentCode.getOrNull(index)?.let { exitingDigits[index] = it }
                }
                digitExitPulse += 1
            }

            onValueChange(updatedCode)
        },
        enabled = enabled,
        singleLine = true,
        textStyle = textStyle.copy(color = Color.Transparent),
        cursorBrush = SolidColor(Color.Transparent),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                VidzyInputCodeSlots(
                    code = value.take(safeCodeLength),
                    codeLength = safeCodeLength,
                    textStyle = textStyle,
                    animatedSlotStart = animatedSlotStart,
                    animatedSlotEnd = animatedSlotEnd,
                    animationTrigger = digitEntryPulse,
                    exitingDigits = exitingDigits,
                    exitAnimationTrigger = digitExitPulse,
                    focusedCodeIndex =
                        value.take(safeCodeLength).length.takeIf {
                            enabled && isCodeFieldFocused && it < safeCodeLength
                        },
                    onExitAnimationFinished = { index -> exitingDigits.remove(index) },
                )
                Box(modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = 0f }) {
                    innerTextField()
                }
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
private fun VidzyInputCodeSlots(
    code: String,
    codeLength: Int,
    textStyle: TextStyle,
    animatedSlotStart: Int,
    animatedSlotEnd: Int,
    animationTrigger: Int,
    exitingDigits: Map<Int, Char>,
    exitAnimationTrigger: Int,
    focusedCodeIndex: Int?,
    onExitAnimationFinished: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val safeLength = codeLength.coerceAtLeast(1)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        repeat(safeLength) { visualIndex ->
            val codeIndex = safeLength - visualIndex - 1
            VidzyInputCodeSlot(
                codeIndex = codeIndex,
                digit = code.getOrNull(codeIndex),
                exitingDigit = exitingDigits[codeIndex],
                textStyle = textStyle,
                shouldAnimate = codeIndex in animatedSlotStart..animatedSlotEnd,
                animationTrigger = animationTrigger,
                exitAnimationTrigger = exitAnimationTrigger,
                showCursor = focusedCodeIndex == codeIndex,
                onExitAnimationFinished = onExitAnimationFinished,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun VidzyInputCodeSlot(
    codeIndex: Int,
    digit: Char?,
    exitingDigit: Char?,
    textStyle: TextStyle,
    shouldAnimate: Boolean,
    animationTrigger: Int,
    exitAnimationTrigger: Int,
    showCursor: Boolean,
    onExitAnimationFinished: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    val translationY = remember { Animatable(0f) }
    val cursorAlpha = remember { Animatable(1f) }
    val startOffset = with(LocalDensity.current) { 4.dp.toPx() }
    val visibleDigit = digit ?: exitingDigit

    LaunchedEffect(animationTrigger, digit, shouldAnimate) {
        if (!shouldAnimate || digit == null || animationTrigger == 0) {
            if (digit != null && exitingDigit == null) {
                scale.snapTo(1f)
                alpha.snapTo(1f)
                translationY.snapTo(0f)
            }
            return@LaunchedEffect
        }

        scale.snapTo(0.62f)
        alpha.snapTo(0f)
        translationY.snapTo(startOffset)
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 90, easing = LinearOutSlowInEasing),
            )
        }
        translationY.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
        )
    }

    LaunchedEffect(exitAnimationTrigger, exitingDigit, digit) {
        if (exitingDigit == null || digit != null || exitAnimationTrigger == 0)
            return@LaunchedEffect

        scale.snapTo(1f)
        alpha.snapTo(1f)
        translationY.snapTo(0f)
        launch {
            scale.animateTo(
                targetValue = 0.62f,
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 100, easing = LinearOutSlowInEasing),
            )
        }
        translationY.animateTo(
            targetValue = startOffset,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        )
        onExitAnimationFinished(codeIndex)
    }

    LaunchedEffect(showCursor) {
        if (!showCursor) {
            cursorAlpha.snapTo(1f)
            return@LaunchedEffect
        }

        while (true) {
            cursorAlpha.animateTo(
                targetValue = 0.18f,
                animationSpec = tween(durationMillis = 450, easing = LinearOutSlowInEasing),
            )
            cursorAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 450, easing = LinearOutSlowInEasing),
            )
        }
    }

    Box(modifier = modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White)
        )

        if (visibleDigit != null) {
            Text(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                            this.alpha = alpha.value
                            this.translationY = translationY.value
                        },
                text = visibleDigit.toString(),
                style = textStyle.copy(textAlign = TextAlign.Center, letterSpacing = 0.sp),
                maxLines = 1,
            )
        }

        if (showCursor && visibleDigit == null) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 4.dp)
                        .width(1.dp)
                        .height(17.dp)
                        .background(textStyle.color.copy(alpha = cursorAlpha.value))
            )
        }
    }
}

private val CODE_FIELD_WIDTH = 131.dp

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
