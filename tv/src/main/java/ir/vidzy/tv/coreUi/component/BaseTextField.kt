package ir.vidzy.tv.coreUi.component

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.Dimens
import ir.vidzy.tv.coreUi.theme.Primary500
import ir.vidzy.tv.coreUi.theme.orange50
import ir.vidzy.tv.coreUi.theme.primaryColorPurple50
import ir.vidzy.tv.coreUi.theme.subscriptionHintLightGray

@Composable
fun BaseTextField(
    value: String,
    @StringRes hint: Int,
    maxLines: Int = 1,
    maxLength: Int = 1000,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    keyboardType: KeyboardType = KeyboardType.Text,
    textAlign: TextAlign = TextAlign.Right,
    modifier: Modifier,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(targetValue = if (isFocused) 1.1f else 1f, label = "scaleAnim")

    var textFieldValue by
        remember(value) {
            mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
        }

    OutlinedTextField(
        value = textFieldValue,
        onValueChange = {
            textFieldValue = it
            if (it.text.length <= maxLength) {
                onValueChange(it.text)
            }
        },
        keyboardOptions =
            KeyboardOptions(capitalization = capitalization, keyboardType = keyboardType),
        maxLines = maxLines,
        modifier =
            modifier
                .onFocusChanged { focusState -> isFocused = focusState.isFocused }
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .focusRequester(focusRequester)
                .clip(RoundedCornerShape(Dimens.cornerRadiusButton))
                .background(orange50),
        placeholder = {
            Text(
                text = stringResource(hint),
                modifier = Modifier,
                style = AppTextStyles.textSearchBar,
            )
        },
        textStyle = AppTextStyles.textSearchBar.copy(textAlign = textAlign),
        singleLine = true,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primaryColorPurple50,
                unfocusedBorderColor = primaryColorPurple50,
                disabledBorderColor = Color.Transparent,
                errorBorderColor = Color.Transparent,
                focusedTextColor = Primary500,
                unfocusedTextColor = subscriptionHintLightGray,
                cursorColor = Primary500,
            ),
    )
}

@Composable
fun OtpTextField(
    value: String,
    otpLength: Int = 6,
    onSendClicked: (String) -> Unit,
    onValueChange: (String) -> Unit,
) {

    var isFocused by remember { mutableStateOf(false) }
    val focusRequesters = List(otpLength) { FocusRequester() }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.clip(RoundedCornerShape(Dimens.cornerRadiusButton)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            BasicTextField(
                value = value,
                onValueChange = {
                    if (it.length <= otpLength) {
                        onValueChange(it)
                        if (it.length < otpLength) {
                            focusRequesters[it.length].requestFocus()
                        }
                        if (it.length == otpLength) {
                            onSendClicked(it)
                        }
                    }
                },
                decorationBox = { innerTextField ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(otpLength) { index ->
                            isFocused = index < value.length
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier =
                                    Modifier.padding(horizontal = 5.dp)
                                        .width(50.dp)
                                        .height(50.dp)
                                        .border(
                                            width = 2.dp,
                                            color = primaryColorPurple50,
                                            shape = RoundedCornerShape(Dimens.cornerRadiusButton),
                                        )
                                        .background(orange50)
                                        .focusRequester(focusRequesters[index]),
                            ) {
                                if (index < value.length) {
                                    Text(
                                        text = value[index].toString(),
                                        style = AppTextStyles.textPurpleBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                    innerTextField()
                },
                keyboardOptions =
                    KeyboardOptions.Default.copy(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier =
                    Modifier.padding(top = 18.dp)
                        .padding(horizontal = 12.dp)
                        .focusRequester(focusRequesters[0]),
                textStyle = TextStyle(color = Color.Transparent),
                cursorBrush = SolidColor(Color.Transparent),
            )
        }
    }
}
