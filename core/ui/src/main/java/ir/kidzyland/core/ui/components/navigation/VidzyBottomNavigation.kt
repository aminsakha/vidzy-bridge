package ir.kidzyland.core.ui.components.navigation

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.kidzyland.core.ui.theme.VidzyTheme

data class VidzyBottomNavigationItem(
    val key: String,
    val label: String,
    @param:DrawableRes val iconRes: Int,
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
    Row(
        modifier =
            modifier
                .width(328.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VidzyTheme.colors.brandPrimary)
                .padding(
                    horizontal = 24.dp,
                    vertical = 8.dp,
                ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.asReversed().forEach { item ->
            VidzyBottomNavigationItemContent(
                item = item,
                selected = item.key == selectedItemKey,
                onClick = { onItemClick(item) },
            )
        }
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
    val selectedShape = RoundedCornerShape(8.dp)
    val animatedHeight = animateDpAsState(
        targetValue = if (selected) 46.dp else 32.dp,
        label = "VidzyBottomNavigationItemHeight",
    )
    val animatedBackgroundColor = animateColorAsState(
        targetValue = if (selected) VidzyTheme.colors.onPrimaryContainer else Color.Transparent,
        label = "VidzyBottomNavigationItemBackground",
    )
    val animatedElevation = animateDpAsState(
        targetValue = if (selected) 2.dp else 0.dp,
        label = "VidzyBottomNavigationItemShadow",
    )
    val animatedContentColor = animateColorAsState(
        targetValue =
            if (item.enabled) {
                VidzyTheme.colors.textOnPrimary
            } else {
                VidzyTheme.colors.onSurfaceDisable
            },
        label = "VidzyBottomNavigationItemContentColor",
    )
    val animatedAlpha = animateFloatAsState(
        targetValue = if (item.enabled) 1f else 0.38f,
        label = "VidzyBottomNavigationItemAlpha",
    )

    CompositionLocalProvider(LocalContentColor provides animatedContentColor.value) {
        Column(
            modifier =
                Modifier
                    .width( 48.dp)
                    .shadow(
                        elevation = animatedElevation.value,
                        shape = selectedShape,
                        ambientColor = Color.Black.copy(alpha = 0.2f),
                        spotColor = Color.Black.copy(alpha = 0.2f),
                    )
                    .clip(selectedShape)
                    .background(animatedBackgroundColor.value, selectedShape)
                    .alpha(animatedAlpha.value)
                    .clickable(
                        enabled = item.enabled,
                        role = Role.Tab,
                        onClick = onClick,
                    ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(item.iconRes),
                contentDescription = item.contentDescription,
            )

            AnimatedVisibility(
                visible = selected,
                enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
            ) {
                Text(
                    modifier =
                        Modifier
                            .width(48.dp),
                    text = item.label,
                    style =
                        VidzyTheme.typography.caption.copy(
                            color = animatedContentColor.value,
                            textAlign = TextAlign.Center,
                        ),
                    maxLines = 1,
                )
            }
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
                    key = "profile",
                    label = "نام کاربر",
                    iconRes = R.drawable.ic_vidzy_bottom_navigation_profile,
                ),
                VidzyBottomNavigationItem(
                    key = "download",
                    label = "دانلود",
                    iconRes = R.drawable.ic_vidzy_bottom_navigation_download,
                ),
                VidzyBottomNavigationItem(
                    key = "challenge",
                    label = "چالش",
                    iconRes = R.drawable.ic_vidzy_bottom_navigation_challenge,
                ),
                VidzyBottomNavigationItem(
                    key = "home",
                    label = "خانه",
                    iconRes = R.drawable.ic_vidzy_bottom_navigation_home,
                ),
            )
        val selectedIndex = remember { mutableIntStateOf(0) }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            VidzyBottomNavigationByIndex(
                items = items,
                selectedIndex = selectedIndex.intValue,
                onItemClick = { index, _ ->
                    selectedIndex.intValue = index
                },
            )
        }
    }
}
