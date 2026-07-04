package ir.kidzyland.core.ui.components.search

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzySearchBarState {
    Default,
    Active,
}

enum class VidzySearchBarSize(
    val width: Dp,
    val height: Dp,
    val accentWidth: Dp,
    val contentStartPadding: Dp,
    val actionSize: Dp,
    val actionIconSize: Dp,
    val actionRadius: Dp,
    val actionsGap: Dp,
    val dividerHeight: Dp,
) {
    Medium(
        width = 328.dp,
        height = 40.dp,
        accentWidth = 114.dp,
        contentStartPadding = 9.dp,
        actionSize = 24.dp,
        actionIconSize = 20.dp,
        actionRadius = 4.5.dp,
        actionsGap = 8.dp,
        dividerHeight = 29.5.dp,
    ),
    Giant(
        width = 475.dp,
        height = 56.dp,
        accentWidth = 126.dp,
        contentStartPadding = 10.dp,
        actionSize = 32.dp,
        actionIconSize = 24.dp,
        actionRadius = 6.dp,
        actionsGap = 4.dp,
        dividerHeight = 40.dp,
    );

    val actionAreaWidth: Dp
        get() = accentWidth - contentStartPadding
}

/**
 * TV-only modifiers for per-action focus & animation handling. Each action button (mic, search,
 * clear) may have independent focus behavior, used primarily for scale and visual feedback in
 * Android TV environments.
 */
@Composable
fun VidzySearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    micModifier: Modifier = Modifier,
    searchModifier: Modifier = Modifier,
    clearModifier: Modifier = Modifier,
    placeholder: String = "",
    size: VidzySearchBarSize = VidzySearchBarSize.Medium,
    state: VidzySearchBarState? = null,
    enabled: Boolean = true,
    showMic: Boolean = true,
    showClear: Boolean = true,
    showSearch: Boolean = true,
    onMicClick: (() -> Unit)? = null,
    onClearClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    micIcon: @Composable (() -> Unit)? = null,
    clearIcon: @Composable (() -> Unit)? = null,
    searchIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var isFocused by remember { mutableStateOf(false) }
    val resolvedState =
        state
            ?: if (isFocused || value.isNotBlank()) {
                VidzySearchBarState.Active
            } else {
                VidzySearchBarState.Default
            }
    val colors = VidzyTheme.colors
    val shape = RoundedCornerShape(32.dp)
    val textColor =
        when (resolvedState) {
            VidzySearchBarState.Default -> colors.textDisable
            VidzySearchBarState.Active -> colors.textVariant
        }

    Box(
        modifier =
            modifier
                .width(size.width)
                .height(size.height)
                .shadow(
                    elevation = 4.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.2f),
                )
                .clip(shape)
                .background(colors.onPrimary, shape)
    ) {
        SearchAccent(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(size.accentWidth)
                .fillMaxHeight(),
            color = colors.secondaryContainer,
        )

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = size.contentStartPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isFocused = it.isFocused },
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle =
                    VidzyTheme.typography.labelSmall.copy(
                        color = textColor,
                        textAlign = TextAlign.End,
                    ),
                cursorBrush = SolidColor(textColor),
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
                                style = VidzyTheme.typography.labelSmall.copy(color = textColor),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            SearchActions(
                size = size,
                enabled = enabled,
                showMic = showMic,
                showClear = showClear,
                showSearch = showSearch,
                micModifier = micModifier,
                searchModifier = searchModifier,
                clearModifier = clearModifier,
                onMicClick = onMicClick,
                onClearClick = { onClearClick?.invoke() ?: onValueChange("") },
                onSearchClick = onSearchClick,
                iconColor = colors.surfaceCardContainer,
                micIcon = micIcon,
                clearIcon = clearIcon,
                searchIcon = searchIcon,
            )
        }

        SearchDivider(
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = size.accentWidth - 0.5.dp)
                    .height(size.dividerHeight),
            color = colors.borderDefault,
        )
    }
}

@Composable
private fun SearchActions(
    size: VidzySearchBarSize,
    enabled: Boolean,
    showMic: Boolean,
    showClear: Boolean,
    showSearch: Boolean,
    micModifier: Modifier = Modifier,
    searchModifier: Modifier = Modifier,
    clearModifier: Modifier = Modifier,
    onMicClick: (() -> Unit)?,
    onClearClick: () -> Unit,
    onSearchClick: (() -> Unit)?,
    iconColor: Color,
    micIcon: @Composable (() -> Unit)?,
    clearIcon: @Composable (() -> Unit)?,
    searchIcon: @Composable (() -> Unit)?,
) {
    CompositionLocalProvider(LocalContentColor provides iconColor) {
        Box(
            modifier = Modifier.width(size.actionAreaWidth),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Row(
                modifier = Modifier.width(105.dp),
                horizontalArrangement =
                    Arrangement.spacedBy(size.actionsGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showMic) {
                    SearchActionButton(size, enabled, micModifier, onMicClick, micIcon) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_vidzy_search_mic),
                            contentDescription = null,
                        )
                    }
                }
                if (showClear) {
                    SearchActionButton(size, enabled, searchModifier, onClearClick, clearIcon) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_vidzy_search_close),
                            contentDescription = null,
                        )
                    }
                }
                if (showSearch) {
                    SearchActionButton(size, enabled, clearModifier, onSearchClick, searchIcon) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_vidzy_search_magnifier),
                            contentDescription = null,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchActionButton(
    size: VidzySearchBarSize,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?,
    customIcon: @Composable (() -> Unit)?,
    defaultIcon: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier
                .size(size.actionSize)
                .clip(RoundedCornerShape(size.actionRadius))
                .clickable(
                    enabled = enabled && onClick != null,
                    role = Role.Button,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                ) {
                    onClick?.invoke()
                },
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(size.actionIconSize), contentAlignment = Alignment.Center) {
            customIcon?.invoke() ?: defaultIcon()
        }
    }
}

@Composable
private fun SearchAccent(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = color,
            size = size,
            cornerRadius =
                androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f),
        )
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width / 2f, size.height),
        )
    }
}

@Composable
private fun SearchDivider(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.width(1.dp)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 560, heightDp = 460)
@Composable
private fun VidzySearchBarPreview() {
    ProvideVidzyTheme {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            VidzySearchBar(
                value = "",
                onValueChange = {},
                placeholder = "جستجو کنید",
                size = VidzySearchBarSize.Medium,
            )
            VidzySearchBar(
                value = "متن جستجو شده",
                onValueChange = {},
                placeholder = "جستجو کنید",
                size = VidzySearchBarSize.Medium,
            )
            VidzySearchBar(
                value = "",
                onValueChange = {},
                placeholder = "جستجو کنید",
                size = VidzySearchBarSize.Giant,
            )
            VidzySearchBar(
                value = "متن جستجو شده",
                onValueChange = {},
                placeholder = "جستجو کنید",
                size = VidzySearchBarSize.Giant,
            )
        }
    }
}
