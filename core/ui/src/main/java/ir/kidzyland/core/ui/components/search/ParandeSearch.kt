package ir.kidzyland.core.ui.components.search

import androidx.annotation.DrawableRes
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeSearchState {
    Default,
    Error,
    Active,
}

@Composable
fun ParandeSearch(
    text: String,
    modifier: Modifier = Modifier,
    state: ParandeSearchState = ParandeSearchState.Default,
    label: String? = null,
    placeholder: String = "",
    showMicIcon: Boolean = true,
    showCloseIcon: Boolean = true,
    showSearchIcon: Boolean = true,
    onMicClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.width(506.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        SearchBox(
            text = text,
            state = state,
            placeholder = placeholder,
            showMicIcon = showMicIcon,
            showCloseIcon = showCloseIcon,
            showSearchIcon = showSearchIcon,
            onMicClick = onMicClick,
            onCloseClick = onCloseClick,
            onSearchClick = onSearchClick,
        )

        label?.let {
            Text(
                modifier = Modifier.width(506.dp),
                text = it,
                style =
                    ParandeTheme.typography.labelSmall.copy(
                        color = state.labelColor(),
                        fontSize = 12.sp,
                        lineHeight = 12.sp,
                        textAlign = TextAlign.Right,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SearchBox(
    text: String,
    state: ParandeSearchState,
    placeholder: String,
    showMicIcon: Boolean,
    showCloseIcon: Boolean,
    showSearchIcon: Boolean,
    onMicClick: (() -> Unit)?,
    onCloseClick: (() -> Unit)?,
    onSearchClick: (() -> Unit)?,
) {
    Row(
        modifier =
            Modifier
                .width(506.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ParandeTheme.colors.onBrandPrimary)
                .border(1.dp, ParandeTheme.colors.borderDefault, RoundedCornerShape(12.dp))
                .padding(start = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.takeIf { it.isNotBlank() } ?: placeholder,
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = state.textColor(),
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Right,
            ),
            maxLines = 1,
        )

        SearchActions(
            showMicIcon = showMicIcon,
            showCloseIcon = showCloseIcon,
            showSearchIcon = showSearchIcon,
            onMicClick = onMicClick,
            onCloseClick = onCloseClick,
            onSearchClick = onSearchClick,
        )
    }
}

@Composable
private fun SearchActions(
    showMicIcon: Boolean,
    showCloseIcon: Boolean,
    showSearchIcon: Boolean,
    onMicClick: (() -> Unit)?,
    onCloseClick: (() -> Unit)?,
    onSearchClick: (() -> Unit)?,
) {
    Row(
        modifier =
            Modifier
                .width(114.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp))
                .background(ParandeTheme.colors.surfaceCardContainer)
                .padding(horizontal = 13.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showSearchIcon) {
            SearchIconButton(
                icon = R.drawable.ic_parande_search_magnifier,
                onClick = onSearchClick,
                modifier = Modifier.size(32.dp),
            )
        }

        if (showCloseIcon) {
            SearchIconButton(
                icon = R.drawable.ic_parande_search_close,
                onClick = onCloseClick,
                modifier = Modifier.width(28.dp),
            )
        }

        if (showMicIcon) {
            SearchIconButton(
                icon = R.drawable.ic_parande_search_mic,
                onClick = onMicClick,
                modifier = Modifier.width(28.dp),
            )
        }

        if (!showMicIcon && !showCloseIcon && !showSearchIcon) {
            Spacer(modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
private fun SearchIconButton(
    @DrawableRes icon: Int,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(32.dp)
                .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Icon(
            modifier =
                Modifier
                    .size(24.dp)
                    .offset(x = 4.dp),
            painter = painterResource(icon),
            contentDescription = null,
            tint = ParandeTheme.colors.brandPrimary,
        )
    }
}

@Composable
private fun ParandeSearchState.textColor(): Color =
    when (this) {
        ParandeSearchState.Active -> ParandeTheme.colors.textBrand
        ParandeSearchState.Default,
        ParandeSearchState.Error -> ParandeTheme.colors.textDisable
    }

@Composable
private fun ParandeSearchState.labelColor(): Color =
    when (this) {
        ParandeSearchState.Error -> ParandeTheme.colors.error
        ParandeSearchState.Default,
        ParandeSearchState.Active -> ParandeTheme.colors.textBrand
    }

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 550, heightDp = 440)
@Composable
private fun ParandeSearchLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeSearch(
                text = "",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Default,
            )
            ParandeSearch(
                text = "",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Error,
            )
            ParandeSearch(
                text = "متن جستجو شده",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Active,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 550, heightDp = 440)
@Composable
private fun ParandeSearchDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParandeSearch(
                text = "",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Default,
            )
            ParandeSearch(
                text = "",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Error,
            )
            ParandeSearch(
                text = "متن جستجو شده",
                label = "متن لیبل",
                placeholder = ":جستجو کن",
                state = ParandeSearchState.Active,
            )
        }
    }
}
