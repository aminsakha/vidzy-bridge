package ir.kidzyland.core.ui.components.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.avatar.VidzyAvatar
import ir.kidzyland.core.ui.components.avatar.VidzyAvatarSize
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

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
    val avatarContainerStart = VidzyTheme.colors.surfaceCard
    val avatarContainerEnd = VidzyTheme.colors.surfaceCardContainer
    val avatarContainerBrush =
        remember(avatarContainerStart, avatarContainerEnd) {
            Brush.verticalGradient(listOf(avatarContainerStart, avatarContainerEnd))
        }

    NavigationBar(
        modifier =
            modifier
                .padding(horizontal = 32.dp)
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(topEnd = 6.dp, topStart = 6.dp)),
        containerColor = VidzyTheme.colors.brandPrimary,
        contentColor = VidzyTheme.colors.textOnPrimary,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0),
    ) {
        Spacer(Modifier.width(8.dp))
        reversedItems.forEach { item ->
            key(item.key) {
                val onClick = remember(item) { { currentOnItemClick(item) } }
                NavigationBarItem(
                    selected = item.key == selectedItemKey,
                    onClick = onClick,
                    icon = {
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
                    },
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    enabled = item.enabled,
                    label = {
                        Text(
                            text = item.label,
                            style = VidzyTheme.typography.caption,
                            maxLines = 1,
                        )
                    },
                    alwaysShowLabel = false,
                    colors =
                        NavigationBarItemDefaults.colors(
                            selectedIconColor = VidzyTheme.colors.textOnPrimary,
                            selectedTextColor = VidzyTheme.colors.textOnPrimary,
                            indicatorColor = VidzyTheme.colors.onPrimaryContainer,
                            unselectedIconColor = VidzyTheme.colors.textOnPrimary,
                            unselectedTextColor = VidzyTheme.colors.textOnPrimary,
                            disabledIconColor = VidzyTheme.colors.onSurfaceDisable,
                            disabledTextColor = VidzyTheme.colors.onSurfaceDisable,
                        ),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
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
