package ir.kidzyland.core.ui.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.extensions.conditional
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzyTextFieldSize(
    val width: Dp,
    val fieldHeight: Dp,
) {
    Medium(
        width = 296.dp,
        fieldHeight = 40.dp,
    ),
    Large(
        width = 475.dp,
        fieldHeight = 52.dp,
    );

    val textStyle: TextStyle
        @Composable
        @ReadOnlyComposable
        get() = VidzyTheme.typography.labelSmall
}

enum class VidzyTextFieldState(
    val multiline: Boolean,
) {
    Default(multiline = false),
    Select(multiline = false),
    Active(multiline = false),
    Wide(multiline = true);

    val fieldHeightOverride: Dp?
        get() =
            when (this) {
                Wide -> 80.dp
                Default,
                Select,
                Active -> null
            }

    val hasBorder: Boolean
        get() = this == Select

    val textColor: Color
        @Composable
        @ReadOnlyComposable
        get() =
            when (this) {
                Active -> VidzyTheme.colors.textBrand
                Default,
                Select,
                Wide -> VidzyTheme.colors.textOnPrimary
            }
}

@Composable
fun VidzyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    size: VidzyTextFieldSize = VidzyTextFieldSize.Medium,
    state: VidzyTextFieldState = VidzyTextFieldState.Default,
    placeholder: String = "",
    maxLength: Int = 500,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val shape = RoundedCornerShape(6.dp)
    val fieldHeight = state.fieldHeightOverride ?: size.fieldHeight
    val safeMaxLength = maxLength.coerceAtLeast(0)
    val displayValue = value.take(safeMaxLength)

    Column(
        modifier = modifier.width(size.width),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(fieldHeight)
                    .clip(shape)
                    .background(VidzyTheme.colors.primaryContainer, shape)
                    .conditional(state.hasBorder) {
                        border(1.dp, VidzyTheme.colors.borderDefault, shape)
                    }
                    .padding(8.dp),
            contentAlignment =
                if (state.multiline) {
                    Alignment.TopStart
                } else {
                    Alignment.CenterStart
                },
        ) {
            VidzyTextFieldInput(
                value = displayValue,
                onValueChange = { onValueChange(it.take(safeMaxLength)) },
                placeholder = placeholder,
                state = state,
                size = size,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
            )
        }

        VidzyTextFieldFooter(
            count = displayValue.length,
            maxLength = safeMaxLength,
        )
    }
}

@Composable
private fun VidzyTextFieldInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    state: VidzyTextFieldState,
    size: VidzyTextFieldSize,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    val textStyle =
        size.textStyle.copy(
            color = state.textColor,
            textAlign = TextAlign.Right,
        )

    BasicTextField(
        modifier = Modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        singleLine = !state.multiline,
        textStyle = textStyle,
        cursorBrush = SolidColor(textStyle.color),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = textStyle,
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun VidzyTextFieldFooter(
    count: Int,
    maxLength: Int,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            modifier = Modifier
                .fillMaxWidth()
               ,
            text = "$count / $maxLength",
            style =
                VidzyTheme.typography.titleMedium.copy(
                    color = VidzyTheme.colors.textVariant,
                    textAlign = TextAlign.Right,
                ),
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 860, heightDp = 530)
@Composable
private fun VidzyTextFieldLightPreview() {
    ProvideVidzyTheme {
        val mediumValues = remember { mutableStateMapOf<VidzyTextFieldState, String>() }
        val largeValues = remember { mutableStateMapOf<VidzyTextFieldState, String>() }

        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(90.dp),
            verticalAlignment = Alignment.Top,
        ) {
            listOf(VidzyTextFieldSize.Medium to mediumValues, VidzyTextFieldSize.Large to largeValues).forEach { (size, values) ->
                Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                    VidzyTextFieldState.entries.forEach { state ->
                        val initialValue =
                            if (state == VidzyTextFieldState.Active) {
                                "متن آزمایشی بعد از تایپ کردن کاربر"
                            } else {
                                ""
                            }
                        val value = values.getOrPut(state) { initialValue }

                        VidzyTextField(
                            value = value,
                            onValueChange = { values[state] = it },
                            size = size,
                            state = state,
                            placeholder = "فیلم 1",
                        )
                    }
                }
            }
        }
    }
}
