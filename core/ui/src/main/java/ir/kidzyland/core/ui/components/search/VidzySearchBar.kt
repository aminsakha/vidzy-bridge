package ir.kidzyland.core.ui.components.search

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

enum class VidzySearchBarState {
    Default,
    Active,
}

enum class VidzySearchBarSize {
    Medium,
    Giant,
}

@Composable
fun VidzySearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "جستجو کنید",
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

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                    .background(colors.onPrimary, shape),
        ) {
            SearchAccent(
                modifier = Modifier.width(size.accentWidth).fillMaxHeight(),
                color = colors.secondaryContainer,
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(start = size.contentStartPadding, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchActions(
                    size = size,
                    enabled = enabled,
                    showMic = showMic,
                    showClear = showClear,
                    showSearch = showSearch,
                    onMicClick = onMicClick,
                    onClearClick = { onClearClick?.invoke() ?: onValueChange("") },
                    onSearchClick = onSearchClick,
                    iconColor = colors.surfaceCardContainer,
                    micIcon = micIcon,
                    clearIcon = clearIcon,
                    searchIcon = searchIcon,
                )

                BasicTextField(
                    modifier =
                        Modifier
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
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style =
                                        VidzyTheme.typography.labelSmall.copy(
                                            color = textColor,
                                            textAlign = TextAlign.End,
                                        ),
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
            }

            SearchDivider(
                modifier =
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = size.accentWidth - 0.5.dp)
                        .height(size.dividerHeight),
                color = colors.borderDefault,
            )
        }
    }
}

@Composable
private fun SearchActions(
    size: VidzySearchBarSize,
    enabled: Boolean,
    showMic: Boolean,
    showClear: Boolean,
    showSearch: Boolean,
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
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.width(105.dp),
                horizontalArrangement = Arrangement.spacedBy(size.actionsGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showMic) {
                    SearchActionButton(size, enabled, onMicClick, micIcon) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_vidzy_search_mic),
                            contentDescription = null,
                        )
                    }
                }
                if (showClear) {
                    SearchActionButton(size, enabled, onClearClick, clearIcon) {
                        Icon(
                            modifier = Modifier.fillMaxSize(),
                            painter = painterResource(R.drawable.ic_vidzy_search_close),
                            contentDescription = null,
                        )
                    }
                }
                if (showSearch) {
                    SearchActionButton(size, enabled, onSearchClick, searchIcon) {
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
    onClick: (() -> Unit)?,
    customIcon: @Composable (() -> Unit)?,
    defaultIcon: @Composable () -> Unit,
) {
    Box(
        modifier =
            Modifier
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
        Box(
            modifier = Modifier.size(size.actionIconSize),
            contentAlignment = Alignment.Center,
        ) {
            customIcon?.invoke() ?: defaultIcon()
        }
    }
}

private val VidzySearchBarSize.width: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 328.dp
            VidzySearchBarSize.Giant -> 475.dp
        }

private val VidzySearchBarSize.height: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 40.dp
            VidzySearchBarSize.Giant -> 56.dp
        }

private val VidzySearchBarSize.accentWidth: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 114.dp
            VidzySearchBarSize.Giant -> 126.dp
        }

private val VidzySearchBarSize.contentStartPadding: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 9.dp
            VidzySearchBarSize.Giant -> 10.dp
        }

private val VidzySearchBarSize.actionAreaWidth: Dp
    get() = accentWidth - contentStartPadding

private val VidzySearchBarSize.actionSize: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 24.dp
            VidzySearchBarSize.Giant -> 32.dp
        }

private val VidzySearchBarSize.actionIconSize: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 20.dp
            VidzySearchBarSize.Giant -> 24.dp
        }

private val VidzySearchBarSize.actionRadius: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 4.5.dp
            VidzySearchBarSize.Giant -> 6.dp
        }

private val VidzySearchBarSize.actionsGap: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 8.dp
            VidzySearchBarSize.Giant -> 4.dp
        }

private val VidzySearchBarSize.dividerHeight: Dp
    get() =
        when (this) {
            VidzySearchBarSize.Medium -> 29.5.dp
            VidzySearchBarSize.Giant -> 40.dp
        }

@Composable
private fun SearchAccent(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = color,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f),
        )
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width / 2f, size.height),
        )
    }
}

@Composable
private fun SearchDivider(
    color: Color,
    modifier: Modifier = Modifier,
) {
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
                size = VidzySearchBarSize.Medium,
            )
            VidzySearchBar(
                value = "متن جستجو شده",
                onValueChange = {},
                size = VidzySearchBarSize.Medium,
            )
            VidzySearchBar(
                value = "",
                onValueChange = {},
                size = VidzySearchBarSize.Giant,
            )
            VidzySearchBar(
                value = "متن جستجو شده",
                onValueChange = {},
                size = VidzySearchBarSize.Giant,
            )
        }
    }
}
