package ir.kidzyland.story.feature.search.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.util.compose.rememberInitialFocusRequester
import ir.kidzyland.core.ui.R as CoreUiR

@Composable
internal fun SearchInput(
    query: String,
    showClear: Boolean,
    onQueryChanged: (String) -> Unit,
    onClearClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = rememberInitialFocusRequester()
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier =
            modifier
                .height(48.dp)
                .background(ParandeTheme.colors.borderDefault, shape),
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = 2.dp)
                    .clip(shape)
                    .background(ParandeTheme.colors.secondaryContainer)
                    .border(1.dp, ParandeTheme.colors.borderDefault, shape)
                    .focusRequester(focusRequester)
                    .onFocusChanged { onFocusChanged(it.isFocused) },
            textStyle =
                ParandeTheme.typography.labelSmall.copy(
                    color = ParandeTheme.colors.textBrand,
                ),
            cursorBrush = SolidColor(ParandeTheme.colors.textBrand),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            BasicText(
                                text = stringResource(R.string.search_hint),
                                style =
                                    ParandeTheme.typography.labelSmall.copy(
                                        color = ParandeTheme.colors.textOnSurfaceVariant,

                                    ),
                                maxLines = 1,
                            )
                        }
                        innerTextField()
                    }

                    if (showClear) {
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_search_clear,
                            contentDescription = stringResource(R.string.search_clear_action),
                            onClick = onClearClick,
                        )
                    } else {
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_search,
                            contentDescription = stringResource(R.string.search_action),
                            onClick = onSearchClick,
                        )
                        SearchActionButton(
                            icon = CoreUiR.drawable.ic_parande_voice,
                            contentDescription = stringResource(R.string.search_voice_action),
                            onClick = onVoiceClick,
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun SearchActionButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    ParandeIconButton(
        icon = icon,
        onClick = onClick,
        modifier = Modifier.semantics { this.contentDescription = contentDescription },
        color = ParandeButtonColor.Tertiary,
        size = ParandeButtonSize.Small,
    )
}
