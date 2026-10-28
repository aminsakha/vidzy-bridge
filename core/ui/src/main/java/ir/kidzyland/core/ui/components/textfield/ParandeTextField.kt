package ir.kidzyland.core.ui.components.textfield

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButtonContainer
import ir.kidzyland.core.ui.components.button.ResolvedParandeButtonColors
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

enum class ParandeTextFieldType {
    Default,
    Code,
    Answer,
}

@Composable
fun ParandeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    helperText: String? = null,
    @DrawableRes leadingIcon: Int? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    type: ParandeTextFieldType = ParandeTextFieldType.Default,
    keyboardOptions: KeyboardOptions =
        KeyboardOptions(keyboardType = if (type == ParandeTextFieldType.Code) KeyboardType.Number else KeyboardType.Text),
    singleLine: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = ParandeTheme.colors
    val isAnswer = type == ParandeTextFieldType.Answer
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.borderDisabled
            isError -> colors.error
            isAnswer && focused -> colors.brandPrimary
            else -> colors.borderDefault
        },
        animationSpec = tween(160),
        label = "TextFieldBorder",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surfaceDisable
            isAnswer -> colors.surfaceCard
            else -> colors.tertiaryContainer
        },
        animationSpec = tween(160),
        label = "TextFieldContainer",
    )
    val enteredTextColor by animateColorAsState(
        targetValue = if (enabled) colors.textBrand else colors.textDisable,
        animationSpec = tween(160),
        label = "TextFieldEnteredText",
    )
    val hintColor by animateColorAsState(
        targetValue = if (enabled) colors.textOnSurfaceVariant else colors.textDisable,
        animationSpec = tween(160),
        label = "TextFieldHint",
    )
    val helperColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.textDisable
            isError -> colors.error
            else -> colors.textOnSurfaceVariant
        },
        animationSpec = tween(160),
        label = "TextFieldHelper",
    )
    val iconColor by animateColorAsState(
        targetValue = if (enabled) colors.onTertiaryContainer else colors.onSurfaceDisable,
        animationSpec = tween(160),
        label = "TextFieldIcon",
    )
    val codePlaceholderColor by animateColorAsState(
        targetValue = if (enabled) colors.borderVariant else colors.borderDisabled,
        animationSpec = tween(160),
        label = "TextFieldCodePlaceholder",
    )
    val isCode = type == ParandeTextFieldType.Code

    Column(modifier = modifier.width(200.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        CompositionLocalProvider(LocalLayoutDirection provides if (isAnswer) LocalLayoutDirection.current else LayoutDirection.Ltr) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth().height(if (isAnswer && !singleLine) 60.dp else 32.dp).semantics {
                    label?.let { contentDescription = it }
                    if (enabled && isError) error(helperText.orEmpty())
                },
                enabled = enabled,
                singleLine = isCode || singleLine,
                keyboardOptions = keyboardOptions,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(enteredTextColor),
                textStyle = (if (isAnswer) ParandeTheme.typography.caption else ParandeTheme.typography.labelSmall).copy(
                    color = enteredTextColor,
                    textAlign = if (isCode) TextAlign.Center else TextAlign.Start,
                    textDirection = if (isCode) TextDirection.Ltr else TextDirection.Content,
                    letterSpacing = if (isCode) 18.sp else 0.sp,
                ),
                decorationBox = { innerTextField ->
                    Box {
                        ParandeButtonContainer(
                            modifier = Modifier.matchParentSize(),
                            shape = RoundedCornerShape(if (isAnswer) 6.dp else 8.dp),
                            colors =
                                ResolvedParandeButtonColors(
                                    containerColor,
                                    enteredTextColor,
                                    borderColor,
                                ),
                            hasBorder = true,
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(
                                if (isAnswer) PaddingValues(10.dp)
                                else PaddingValues(start = 17.dp, end = 25.dp, bottom = 1.dp),
                            ),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = if (isAnswer) Alignment.Top else Alignment.CenterVertically,
                        ) {
                            AnimatedVisibility(
                                visible = leadingIcon != null,
                                enter = fadeIn(tween(160)),
                                exit = fadeOut(tween(160)),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    leadingIcon?.let {
                                        Image(
                                            painter = painterResource(it),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                            colorFilter = ColorFilter.tint(iconColor),
                                        )
                                    }
                                    Box(Modifier.width(1.dp).height(20.dp).background(colors.borderDivider))
                                }
                            }
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (isCode) {
                                    val slotCount = maxOf(6, value.length)
                                    Box(Modifier.align(Alignment.Center).width((slotCount * 26 - 3).dp).height(20.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxSize().clearAndSetSemantics {},
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            repeat(slotCount) { index ->
                                                ParandeCodeSlot(
                                                    digit = value.getOrNull(index),
                                                    textStyle =
                                                        ParandeTheme.typography.labelSmall.copy(
                                                            color = enteredTextColor
                                                        ),
                                                    placeholderColor = codePlaceholderColor,
                                                    showCursor = enabled && focused && index == value.length,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Box(Modifier.matchParentSize().graphicsLayer { alpha = 0f }) {
                                            innerTextField()
                                        }
                                    }
                                } else {
                                    if (value.isEmpty()) {
                                        label?.let {
                                            BasicText(
                                                text = it,
                                                style =
                                                    (if (isAnswer) ParandeTheme.typography.caption else ParandeTheme.typography.labelSmall).copy(
                                                        color = hintColor
                                                    ),
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                    innerTextField()
                                }
                            }
                        }
                    }
                },
            )
        }
        AnimatedVisibility(visible = helperText != null, enter = fadeIn(tween(160)), exit = fadeOut(tween(160))) {
            Crossfade(targetState = helperText.orEmpty(), animationSpec = tween(160), label = "TextFieldHelperText") {
                BasicText(
                    text = it,
                    modifier = Modifier.fillMaxWidth(),
                    style = ParandeTheme.typography.overlineSmall.copy(color = helperColor, textAlign = TextAlign.Right),
                )
            }
        }
    }
}

@Composable
private fun ParandeCodeSlot(
    digit: Char?,
    textStyle: TextStyle,
    placeholderColor: Color,
    showCursor: Boolean,
    modifier: Modifier = Modifier,
) {
    var visibleDigit by remember { mutableStateOf(digit) }
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    val translationY = remember { Animatable(0f) }
    val cursorAlpha = remember { Animatable(1f) }
    val startOffset = with(LocalDensity.current) { 4.dp.toPx() }

    LaunchedEffect(digit) {
        if (digit == visibleDigit) return@LaunchedEffect
        if (digit != null) {
            visibleDigit = digit
            scale.snapTo(0.62f)
            alpha.snapTo(0f)
            translationY.snapTo(startOffset)
            launch { scale.animateTo(1f, tween(170, easing = FastOutSlowInEasing)) }
            launch { alpha.animateTo(1f, tween(90, easing = LinearOutSlowInEasing)) }
            translationY.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
        } else {
            launch { scale.animateTo(0.62f, tween(150, easing = FastOutSlowInEasing)) }
            launch { alpha.animateTo(0f, tween(100, easing = LinearOutSlowInEasing)) }
            translationY.animateTo(startOffset, tween(150, easing = FastOutSlowInEasing))
            visibleDigit = null
        }
    }

    LaunchedEffect(showCursor) {
        cursorAlpha.snapTo(1f)
        if (showCursor) {
            while (true) {
                cursorAlpha.animateTo(0.18f, tween(450, easing = LinearOutSlowInEasing))
                cursorAlpha.animateTo(1f, tween(450, easing = LinearOutSlowInEasing))
            }
        }
    }

    Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        if (visibleDigit == null) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(placeholderColor))
        }
        visibleDigit?.let {
            BasicText(
                text = it.toString(),
                style = textStyle.copy(textAlign = TextAlign.Center),
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    this.translationY = translationY.value
                },
            )
        }
        if (showCursor && visibleDigit == null) {
            Box(
                Modifier.width(1.dp).height(17.dp)
                    .graphicsLayer { this.alpha = cursorAlpha.value }
                    .background(textStyle.color),
            )
        }
    }
}

internal class ParandeTextFieldPreviewProvider : PreviewParameterProvider<Pair<ParandeTextFieldType, String>> {
    override val values = ParandeTextFieldType.entries.asSequence().flatMap { type ->
        sequenceOf("Empty", "Focused", "Disabled", "Error").map { type to it }
    }
}

@Preview(showBackground = true, widthDp = 232, heightDp = 90)
@Composable
private fun ParandeTextFieldCodeAnimationPreview() {
    var code by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            for (value in listOf("", "1", "12", "123", "1234", "123", "12", "1", "")) {
                code = value
                delay(450.milliseconds)
            }
        }
    }

    ProvideParandeTheme {
        ParandeTextField(
            value = code,
            onValueChange = { code = it },
            modifier = Modifier.padding(16.dp),
            type = ParandeTextFieldType.Code,
            helperText = "کد تأیید",
        )
    }
}

@Preview(showBackground = true, widthDp = 232, heightDp = 90)
@Composable
private fun ParandeTextFieldPreview(
    @PreviewParameter(ParandeTextFieldPreviewProvider::class) variant: Pair<ParandeTextFieldType, String>,
) {
    val (type, state) = variant
    var value by remember {
        mutableStateOf(when {
            state == "Empty" -> ""
            type == ParandeTextFieldType.Code -> "1234"
            type == ParandeTextFieldType.Answer -> "متن نوشته شده"
            else -> "09377395151"
        })
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(state) {
        if (state == "Focused") focusRequester.requestFocus()
    }

    ProvideParandeTheme {
        ParandeTextField(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier.padding(16.dp).focusRequester(focusRequester),
            label = when (type) {
                ParandeTextFieldType.Default -> "09..."
                ParandeTextFieldType.Code -> "کد تأیید"
                ParandeTextFieldType.Answer -> "نوشتن"
            },
            helperText = "لیبل کمکی",
            leadingIcon = R.drawable.ic_parande_text_field_phone.takeIf { type == ParandeTextFieldType.Default },
            enabled = state != "Disabled",
            isError = state == "Error",
            type = type,
            keyboardOptions = KeyboardOptions(keyboardType = when (type) {
                ParandeTextFieldType.Code -> KeyboardType.Number
                ParandeTextFieldType.Default -> KeyboardType.Phone
                ParandeTextFieldType.Answer -> KeyboardType.Text
            }),
        )
    }
}
