package ir.kidzyland.core.ui.components.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.avatar.VidzyAvatar
import ir.kidzyland.core.ui.components.avatar.VidzyAvatarSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

private const val ItemSelectionAnimationDurationMillis = 170
private val SelectedItemShape = RoundedCornerShape(8.dp)

sealed interface VidzyBottomNavigationIcon {
    data class Drawable(@param:DrawableRes val resourceId: Int) : VidzyBottomNavigationIcon

    data class Avatar(val imageUrl: String?) : VidzyBottomNavigationIcon
}

@Immutable
data class VidzyBottomNavigationItem(
    val key: String,
    val label: String,
    val icon: VidzyBottomNavigationIcon,
    val enabled: Boolean = true,
    val contentDescription: String? = label,
)

@Composable
fun VidzyBottomNavigation(
    items: List<VidzyBottomNavigationItem>,
    selectedItemKey: String,
    onItemClick: (VidzyBottomNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reversedItems = remember(items) { items.asReversed() }
    val currentOnItemClick by rememberUpdatedState(onItemClick)

    Row(
        modifier =
            modifier.padding(horizontal = 32.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(topEnd = 6.dp, topStart = 6.dp))
                .background(VidzyTheme.colors.brandPrimary),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(24.dp))
        reversedItems.forEach { item ->
            key(item.key) {
                val onClick = remember(item) { { currentOnItemClick(item) } }
                VidzyBottomNavigationItemContent(
                    item = item,
                    selected = item.key == selectedItemKey,
                    onClick = onClick,
                )
            }
        }
        Spacer(Modifier.width(24.dp))
    }
}

@Composable
fun VidzyBottomNavigationByIndex(
    items: List<VidzyBottomNavigationItem>,
    selectedIndex: Int,
    onItemClick: (index: Int, item: VidzyBottomNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedItemKey = items.getOrNull(selectedIndex)?.key.orEmpty()

    VidzyBottomNavigation(
        items = items,
        selectedItemKey = selectedItemKey,
        onItemClick = { item ->
            val index = items.indexOfFirst { it.key == item.key }
            if (index >= 0) {
                onItemClick(index, item)
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun VidzyBottomNavigationItemContent(
    item: VidzyBottomNavigationItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isAvatar = item.icon is VidzyBottomNavigationIcon.Avatar
    val animatedBackgroundColor =
        animateColorAsState(
            targetValue =
                if (selected) VidzyTheme.colors.onPrimaryContainer else Color.Transparent,
            animationSpec =
                tween(
                    durationMillis = ItemSelectionAnimationDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
            label = "VidzyBottomNavigationItemBackground",
        )
    val animatedIconTop by
        animateDpAsState(
            targetValue = if (selected) 0.dp else 7.dp,
            animationSpec =
                tween(
                    durationMillis = ItemSelectionAnimationDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
            label = "VidzyBottomNavigationItemIconTop",
        )
    val animatedAvatarScale by
        animateFloatAsState(
            targetValue = if (selected && isAvatar) 0.75f else 1f,
            animationSpec =
                tween(
                    durationMillis = ItemSelectionAnimationDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
            label = "VidzyBottomNavigationItemAvatarScale",
        )
    val animatedLabelAlpha by
        animateFloatAsState(
            targetValue = if (selected) 1f else 0f,
            animationSpec =
                tween(
                    durationMillis = ItemSelectionAnimationDurationMillis,
                    easing = FastOutSlowInEasing,
                ),
            label = "VidzyBottomNavigationItemLabelAlpha",
        )
    val contentColor =
        if (item.enabled) VidzyTheme.colors.textOnPrimary else VidzyTheme.colors.onSurfaceDisable
    val itemAlpha = if (item.enabled) 1f else 0.38f
    val avatarContainerStart = VidzyTheme.colors.surfaceCard
    val avatarContainerEnd = VidzyTheme.colors.surfaceCardContainer
    val avatarContainerBrush =
        remember(avatarContainerStart, avatarContainerEnd) {
            Brush.verticalGradient(listOf(avatarContainerStart, avatarContainerEnd))
        }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier =
                Modifier
                    .width(40.dp)
                    .height(46.dp)
                    .shadow(
                        elevation = if (selected) 2.dp else 0.dp,
                        shape = SelectedItemShape,
                        ambientColor = Color.Black.copy(alpha = 0.2f),
                        spotColor = Color.Black.copy(alpha = 0.2f),
                    )
                    .clip(SelectedItemShape)
                    .drawBehind {
                        drawRect(animatedBackgroundColor.value)
                    }
                    .alpha(itemAlpha)
                    .clickable(enabled = item.enabled, role = Role.Tab, onClick = onClick),
        ) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .size(32.dp)
                        .graphicsLayer {
                            translationY = animatedIconTop.toPx()
                            if (isAvatar) {
                                scaleX = animatedAvatarScale
                                scaleY = animatedAvatarScale
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                when (val icon = item.icon) {
                    is VidzyBottomNavigationIcon.Drawable ->
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = painterResource(icon.resourceId),
                            contentDescription = item.contentDescription,
                        )

                    is VidzyBottomNavigationIcon.Avatar ->
                        VidzyAvatar(
                            size = VidzyAvatarSize.Small,
                            imageUrl = icon.imageUrl,
                            contentDescription = item.contentDescription,
                            borderWidth = 1.dp,
                            containerBrush = avatarContainerBrush,
                        )
                }
            }

            Text(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 2.dp, end = 2.dp, bottom = 2.dp)
                        .graphicsLayer {
                            alpha = animatedLabelAlpha
                        }
                        .semantics {
                            if (!selected) hideFromAccessibility()
                        },
                text = item.label,
                style =
                    VidzyTheme.typography.caption.copy(
                        color = contentColor,
                        textAlign = TextAlign.Center,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE3E3E3, widthDp = 420, heightDp = 140)
@Composable
private fun VidzyBottomNavigationLightPreview() {
    ProvideVidzyTheme {
        val items =
            listOf(
                VidzyBottomNavigationItem(
                    key = "challenge",
                    label = "چالش",
                    icon =
                        VidzyBottomNavigationIcon.Drawable(
                            R.drawable.ic_vidzy_bottom_navigation_challenge
                        ),
                ),
                VidzyBottomNavigationItem(
                    key = "search",
                    label = "جستجو",
                    icon = VidzyBottomNavigationIcon.Drawable(R.drawable.ic_vidzy_search_magnifier),
                ),
                VidzyBottomNavigationItem(
                    key = "home",
                    label = "خانه",
                    icon =
                        VidzyBottomNavigationIcon.Drawable(
                            R.drawable.ic_vidzy_bottom_navigation_home
                        ),
                ),
                VidzyBottomNavigationItem(
                    key = "download",
                    label = "دانلود",
                    icon =
                        VidzyBottomNavigationIcon.Drawable(
                            R.drawable.ic_vidzy_bottom_navigation_download
                        ),
                ),
                VidzyBottomNavigationItem(
                    key = "profile",
                    label = "پروفایل",
                    icon = VidzyBottomNavigationIcon.Avatar(imageUrl = null),
                ),
            )
        val selectedIndex = remember { mutableIntStateOf(2) }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VidzyBottomNavigationByIndex(
                items = items,
                selectedIndex = selectedIndex.intValue,
                onItemClick = { index, _ -> selectedIndex.intValue = index },
            )
        }
    }
}
