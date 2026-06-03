package ir.kidzyland.core.ui.components.storycard

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeStoryCardSize(
    val playWidth: Dp,
    val reloadWidth: Dp,
    val emptyWidth: Dp,
    val playHeight: Dp,
    val reloadHeight: Dp,
    val emptyHeight: Dp,
    val playThumbnailHeight: Dp,
    val reloadThumbnailHeight: Dp,
    val progressWidth: Dp,
) {
    Small(
        playWidth = 106.dp,
        reloadWidth = 106.dp,
        emptyWidth = 106.dp,
        playHeight = 143.dp,
        reloadHeight = 142.dp,
        emptyHeight = 133.dp,
        playThumbnailHeight = 98.dp,
        reloadThumbnailHeight = 96.dp,
        progressWidth = 94.dp,
    ),
    Medium(
        playWidth = 114.dp,
        reloadWidth = 114.dp,
        emptyWidth = 114.dp,
        playHeight = 164.dp,
        reloadHeight = 164.dp,
        emptyHeight = 154.dp,
        playThumbnailHeight = 118.671.dp,
        reloadThumbnailHeight = 118.671.dp,
        progressWidth = 102.dp,
    ),
    Large(
        playWidth = 152.dp,
        reloadWidth = 134.dp,
        emptyWidth = 152.dp,
        playHeight = 185.dp,
        reloadHeight = 185.dp,
        emptyHeight = 175.dp,
        playThumbnailHeight = 140.dp,
        reloadThumbnailHeight = 138.dp,
        progressWidth = 122.dp,
    ),
}

enum class ParandeStoryCardState {
    Default,
    NoCard,
}

enum class ParandeStoryCardStyle {
    Play,
    Reload,
}

@Composable
fun ParandeStoryCard(
    title: String,
    modifier: Modifier = Modifier,
    size: ParandeStoryCardSize = ParandeStoryCardSize.Medium,
    state: ParandeStoryCardState = ParandeStoryCardState.Default,
    style: ParandeStoryCardStyle = ParandeStoryCardStyle.Play,
    showDeleteIcon: Boolean = true,
    onDeleteClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
) {
    when (state) {
        ParandeStoryCardState.Default ->
            DefaultStoryCard(
                title = title,
                size = size,
                style = style,
                showDeleteIcon = showDeleteIcon,
                onDeleteClick = onDeleteClick,
                onActionClick = onActionClick,
                modifier = modifier,
            )

        ParandeStoryCardState.NoCard ->
            EmptyStoryCard(
                size = size,
                modifier = modifier,
            )
    }
}

@Composable
private fun DefaultStoryCard(
    title: String,
    size: ParandeStoryCardSize,
    style: ParandeStoryCardStyle,
    showDeleteIcon: Boolean,
    onDeleteClick: (() -> Unit)?,
    onActionClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val isReload = style == ParandeStoryCardStyle.Reload
    val cardWidth = if (isReload) size.reloadWidth else size.playWidth
    val cardHeight = if (isReload) size.reloadHeight else size.playHeight
    val thumbnailHeight = if (isReload) size.reloadThumbnailHeight else size.playThumbnailHeight
    val bottomTop = if (isReload) thumbnailHeight else thumbnailHeight - 7.dp

    Box(
        modifier =
            modifier
                .width(cardWidth)
                .height(cardHeight),
    ) {
        StoryThumbnail(
            modifier =
                Modifier
                    .offset(y = 10.dp)
                    .width(cardWidth)
                    .height(thumbnailHeight)
                    .zIndex(1f),
        )

        if (showDeleteIcon) {
            Image(
                modifier =
                    Modifier
                        .size(width = 26.dp, height = 24.dp)
                        .zIndex(2f)
                        .clickable(enabled = onDeleteClick != null) { onDeleteClick?.invoke() },
                painter = painterResource(R.drawable.parande_story_delete),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
            )
        }

        if (isReload) {
            ReloadProgress(
                size = size,
                modifier =
                    Modifier
                        .offset(y = bottomTop)
                        .zIndex(3f),
                onClick = onActionClick,
            )
            TitleBox(
                title = title,
                width = cardWidth,
                modifier = Modifier.offset(y = bottomTop + 11.dp),
            )
            BottomStrip(
                width = cardWidth,
                modifier = Modifier.offset(y = bottomTop + 39.dp),
            )
        } else {
            Image(
                modifier =
                    Modifier
                        .size(width = 22.313.dp, height = 21.dp)
                        .offset(x = cardWidth - 22.313.dp, y = bottomTop)
                        .zIndex(3f)
                        .clickable(enabled = onActionClick != null) { onActionClick?.invoke() },
                painter = painterResource(R.drawable.parande_story_play),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
            )
            TitleBox(
                title = title,
                width = cardWidth,
                modifier = Modifier.offset(y = bottomTop + 17.dp),
            )
            BottomStrip(
                width = cardWidth,
                modifier = Modifier.offset(y = bottomTop + 45.dp),
            )
        }
    }
}

@Composable
private fun StoryThumbnail(modifier: Modifier = Modifier) {
    Image(
        modifier =
            modifier
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .border(
                    width = 2.dp,
                    color = ParandeTheme.colors.borderDivider,
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                ),
        painter = painterResource(R.drawable.parande_story_thumbnail_placeholder),
        contentDescription = null,
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun TitleBox(
    title: String,
    width: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(width)
                .height(28.dp)
                .background(ParandeTheme.colors.onBrandPrimary)
                .padding(horizontal = 5.dp, vertical = 2.dp)
                .zIndex(2f),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            style =
                ParandeTheme.typography.labelSmall.copy(
                    color = ParandeTheme.colors.brandPrimary,
                    lineHeight = 14.sp,
                    textAlign = TextAlign.Center,
                ),
            maxLines = 1,
        )
    }
}

@Composable
private fun ReloadProgress(
    size: ParandeStoryCardSize,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?,
) {
    Row(
        modifier =
            modifier
                .width(size.reloadWidth)
                .height(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(16.dp)
                    .offset(x = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(ParandeTheme.colors.brandPrimary)
                    .clickable(enabled = onClick != null) { onClick?.invoke() }
                    .padding(3.dp)
                    .zIndex(2f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.size(10.dp),
                painter = painterResource(R.drawable.ic_parande_story_reload),
                contentDescription = null,
                tint = ParandeTheme.colors.onBrandPrimary,
            )
        }

        Box(
            modifier =
                Modifier
                    .width(size.progressWidth)
                    .height(8.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ParandeTheme.colors.brandPrimary,
                                ParandeTheme.colors.surfaceBackground,
                            )
                        )
                    )
                    .zIndex(1f)
        )
    }
}

@Composable
private fun BottomStrip(
    width: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(width)
                .height(7.dp)
                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .background(ParandeTheme.colors.surfaceVariant)
                .zIndex(1f)
    )
}

@Composable
private fun EmptyStoryCard(
    size: ParandeStoryCardSize,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(size.emptyWidth)
                .height(size.emptyHeight)
                .clip(RoundedCornerShape(10.dp))
                .background(ParandeTheme.colors.surfaceCardContainer)
                .border(1.dp, ParandeTheme.colors.borderDivider, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(width = 32.336.dp, height = 31.dp),
            painter = painterResource(R.drawable.ic_parande_story_star),
            contentDescription = null,
            tint = emptyStarColor(),
        )
    }
}

@Composable
private fun emptyStarColor(): Color =
    if (ParandeTheme.colors.textOnSurface == Color.White) {
        ParandeTheme.colors.surfaceBackground
    } else {
        ParandeTheme.colors.surfaceVariant
    }

@Preview(showBackground = true, backgroundColor = 0xFFE4E4E4, widthDp = 540, heightDp = 430)
@Composable
private fun ParandeStoryCardLightPreview() {
    ProvideParandeTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Small,
                    style = ParandeStoryCardStyle.Play,
                )
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Medium,
                    style = ParandeStoryCardStyle.Reload,
                )
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Large,
                    style = ParandeStoryCardStyle.Play,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Small,
                    state = ParandeStoryCardState.NoCard,
                )
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Medium,
                    state = ParandeStoryCardState.NoCard,
                )
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Large,
                    state = ParandeStoryCardState.NoCard,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF001C67, widthDp = 540, heightDp = 430)
@Composable
private fun ParandeStoryCardDarkPreview() {
    ProvideParandeTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Small,
                    style = ParandeStoryCardStyle.Play,
                )
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Medium,
                    style = ParandeStoryCardStyle.Reload,
                )
                ParandeStoryCard(
                    title = "نام و نام خانوادگی",
                    size = ParandeStoryCardSize.Large,
                    style = ParandeStoryCardStyle.Play,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Small,
                    state = ParandeStoryCardState.NoCard,
                )
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Medium,
                    state = ParandeStoryCardState.NoCard,
                )
                ParandeStoryCard(
                    title = "",
                    size = ParandeStoryCardSize.Large,
                    state = ParandeStoryCardState.NoCard,
                )
            }
        }
    }
}
