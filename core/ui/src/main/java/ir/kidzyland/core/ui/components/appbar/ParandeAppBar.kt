package ir.kidzyland.core.ui.components.appbar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeAppBarSize(
    val width: Dp,
    val contentWidth: Dp,
    val contentGap: Dp,
) {
    Small(width = 608.dp, contentWidth = 474.dp, contentGap = 16.dp),
    Medium(width = 764.dp, contentWidth = 506.dp, contentGap = 16.dp),
    Large(width = 992.dp, contentWidth = 655.dp, contentGap = 71.dp),
}

enum class ParandeAppBarState {
    Default,
    NoBack,
    NoBackTextRight,
}

@Composable
fun ParandeAppBar(
    title: String,
    noBackTitle: String,
    modifier: Modifier = Modifier,
    size: ParandeAppBarSize = ParandeAppBarSize.Medium,
    state: ParandeAppBarState = ParandeAppBarState.Default,
    speakerLabels: List<String> = emptyList(),
    selectedSpeakerIndex: Int = 2,
    showBack: Boolean = true,
    showSearch: Boolean = true,
    showDownload: Boolean = true,
    showAvatar: Boolean = true,
    onBackClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    onDownloadClick: (() -> Unit)? = null,
    onSpeakerClick: ((Int) -> Unit)? = null,
) {
    when (state) {
        ParandeAppBarState.Default ->
            DefaultAppBar(
                modifier = modifier,
                size = size,
                title = title,
                speakerLabels = speakerLabels,
                selectedSpeakerIndex = selectedSpeakerIndex,
                showBack = showBack,
                showSearch = showSearch,
                showAvatar = showAvatar,
                onBackClick = onBackClick,
                onSearchClick = onSearchClick,
                onSpeakerClick = onSpeakerClick,
            )

        ParandeAppBarState.NoBack,
        ParandeAppBarState.NoBackTextRight ->
            NoBackAppBar(
                modifier = modifier,
                state = state,
                title = noBackTitle,
                showDownload = showDownload,
                showSearch = showSearch,
                onDownloadClick = onDownloadClick,
                onSearchClick = onSearchClick,
            )
    }
}

@Composable
private fun DefaultAppBar(
    modifier: Modifier,
    size: ParandeAppBarSize,
    title: String,
    speakerLabels: List<String>,
    selectedSpeakerIndex: Int,
    showBack: Boolean,
    showSearch: Boolean,
    showAvatar: Boolean,
    onBackClick: (() -> Unit)?,
    onSearchClick: (() -> Unit)?,
    onSpeakerClick: ((Int) -> Unit)?,
) {
    Row(
        modifier = modifier.width(size.width),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showSearch) {
            AppBarImageButton(
                icon = R.drawable.search_icon,
                onClick = onSearchClick,
            )
        } else {
            Box(Modifier.size(width = 51.dp, height = 48.dp))
        }

        AppBarContent(
            width = size.contentWidth,
            gap = size.contentGap,
            title = title,
            speakerLabels = speakerLabels,
            selectedSpeakerIndex = selectedSpeakerIndex,
            showAvatar = showAvatar,
            onSpeakerClick = onSpeakerClick,
        )

        if (showBack) {
            AppBarImageButton(
                icon = R.drawable.back,
                onClick = onBackClick,
            )
        } else {
            Box(Modifier.size(width = 51.dp, height = 48.dp))
        }
    }
}

@Composable
private fun AppBarContent(
    width: Dp,
    gap: Dp,
    title: String,
    speakerLabels: List<String>,
    selectedSpeakerIndex: Int,
    showAvatar: Boolean,
    onSpeakerClick: ((Int) -> Unit)?,
) {
    Box(
        modifier =
            Modifier
                .width(width)
                .size(height = 48.dp, width = width),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier =
                Modifier
                    .width(width)
                    .size(height = 40.dp, width = width)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(start = 56.dp, end = 56.dp),
            horizontalArrangement = Arrangement.spacedBy(gap, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style =
                    ParandeTheme.typography.labelSmall.copy(
                        color = ParandeTheme.colors.textOnPrimary,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Right,
                ),
                maxLines = 1,
            )

            SpeakerButtonGroup(
                speakerLabels = speakerLabels,
                selectedSpeakerIndex = selectedSpeakerIndex,
                onSpeakerClick = onSpeakerClick,
            )
        }

        if (showAvatar) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .align(Alignment.CenterStart)
                        .zIndex(2f)
                        .dropShadow(
                            shape = CircleShape,
                            shadow =
                                Shadow(
                                    radius = 4.dp,
                                    spread = 0.dp,
                                    color = Color.Black.copy(alpha = 0.35f),
                                    offset = DpOffset(0.dp, 2.dp),
                                ),
                        )
                        .clip(CircleShape)
                        .background(ParandeTheme.colors.onBrandPrimary)
                        .border(2.dp, ParandeTheme.colors.onBrandPrimary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    modifier =
                        Modifier
                            .size(44.69.dp)
                            .clip(CircleShape),
                    painter = painterResource(R.drawable.parande_appbar_avatar),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}

@Composable
private fun SpeakerButtonGroup(
    speakerLabels: List<String>,
    selectedSpeakerIndex: Int,
    onSpeakerClick: ((Int) -> Unit)?,
) {
    Row(
        modifier = Modifier.width(294.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        speakerLabels.withIndex().toList().asReversed().forEach { (index, label) ->
            ParandeButton(
                text = label,
                onClick = { onSpeakerClick?.invoke(index) },
                modifier = Modifier.width(90.dp),
                style =
                    if (index == selectedSpeakerIndex) {
                        ParandeButtonStyle.Tonal.Active
                    } else {
                        ParandeButtonStyle.Tonal.Enabled
                    },
                buttonSpec = ParandeButtonSpec.Small,
            )
        }
    }
}

@Composable
private fun NoBackAppBar(
    modifier: Modifier,
    state: ParandeAppBarState,
    title: String,
    showDownload: Boolean,
    showSearch: Boolean,
    onDownloadClick: (() -> Unit)?,
    onSearchClick: (() -> Unit)?,
) {
    Row(
        modifier = modifier.width(764.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state == ParandeAppBarState.NoBack && showSearch) {
            AppBarImageButton(
                icon = R.drawable.parande_appbar_search,
                onClick = onSearchClick,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style =
                    ParandeTheme.typography.titleMedium.copy(
                        color = ParandeTheme.colors.textOnPrimary,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Right,
                    ),
                maxLines = 1,
            )

            if (showDownload) {
                AppBarImageButton(
                    icon = R.drawable.download,
                    onClick = onDownloadClick,
                )
            }
        }
    }
}

@Composable
private fun AppBarImageButton(
    icon: Int,
    onClick: (() -> Unit)?,
) {
    Image(
        modifier =
            Modifier
                .size(width = 51.dp, height = 48.dp)
                .clickable(enabled = onClick != null) { onClick?.invoke() },
        painter = painterResource(icon),
        contentDescription = null,
        contentScale = ContentScale.FillBounds,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 1200, heightDp = 580)
@Composable
private fun ParandeAppBarLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Small,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Medium,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Large,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                state = ParandeAppBarState.NoBack,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                state = ParandeAppBarState.NoBackTextRight,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 1200, heightDp = 580)
@Composable
private fun ParandeAppBarDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Small,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Medium,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                size = ParandeAppBarSize.Large,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                state = ParandeAppBarState.NoBack,
            )
            ParandeAppBar(
                title = "بامزه‌هامون",
                noBackTitle = "قصه های دانلود شده",
                speakerLabels = listOf("گوینده سه", "گوینده دو", "گوینده یک"),
                state = ParandeAppBarState.NoBackTextRight,
            )
        }
    }
}
