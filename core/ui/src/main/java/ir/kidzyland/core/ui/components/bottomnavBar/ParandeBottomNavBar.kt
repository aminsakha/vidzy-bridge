package ir.kidzyland.core.ui.components.bottomnavBar

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonContainer
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.colors
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeBottomNavItem(
    @param:DrawableRes internal val icon: Int,
    internal val label: String,
) {
    Home(R.drawable.ic_parande_nav_home, "خانه"),
    Search(R.drawable.ic_parande_search, "جستجو"),
    Profile(R.drawable.ic_parande_nav_profile, "پروفایل"),
    Garden(R.drawable.ic_parande_nav_garden, "باغچه"),
    Market(R.drawable.ic_parande_nav_market, "بازار"),
}

@Composable
fun ParandeBottomNavBar(
    selectedItem: ParandeBottomNavItem,
    onSearchClick: (() -> Unit)?,
    onProfileClick: (() -> Unit)?,
    onGardenClick: (() -> Unit)?,
    onMarketClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    firstItem: ParandeBottomNavItem = ParandeBottomNavItem.Search,
) {
    val shape = RoundedCornerShape(10.dp)
    val containerColors = colors(
        style = ParandeButtonStyle.Filled,
        color = ParandeButtonColor.Secondary,
        enabled = true,
    )

    Box(
        modifier =
            modifier
                .height(48.dp).fillMaxWidth(),
    ) {
        ParandeButtonContainer(
            modifier = Modifier.matchParentSize(),
            shape = shape,
            colors = containerColors,
            hasBorder = true,
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            NavigationBar(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(horizontal = 8.dp),
                containerColor = Color.Transparent,
                contentColor = ParandeTheme.colors.onBrandPrimary,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
                ParandeBottomNavBarItem(
                    item = firstItem,
                    selected = selectedItem == firstItem,
                    onClick = onSearchClick,
                )
                ParandeBottomNavBarItem(
                    item = ParandeBottomNavItem.Profile,
                    selected = selectedItem == ParandeBottomNavItem.Profile,
                    onClick = onProfileClick,
                )
                ParandeBottomNavBarItem(
                    item = ParandeBottomNavItem.Garden,
                    selected = selectedItem == ParandeBottomNavItem.Garden,
                    onClick = onGardenClick,
                )
                ParandeBottomNavBarItem(
                    item = ParandeBottomNavItem.Market,
                    selected = selectedItem == ParandeBottomNavItem.Market,
                    onClick = onMarketClick,
                )
            }
        }
    }
}

@Composable
private fun RowScope.ParandeBottomNavBarItem(
    item: ParandeBottomNavItem,
    selected: Boolean,
    onClick: (() -> Unit)?,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick ?: {},
        icon = {
            ParandeBottomNavItemContent(
                item = item,
                selected = selected,
            )
        },
        modifier = Modifier.clip(RoundedCornerShape(8.dp)).semantics { contentDescription = item.label },
        enabled = onClick != null,
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = ParandeTheme.colors.brandPrimary,
                unselectedIconColor = ParandeTheme.colors.brandPrimary,
                disabledIconColor = ParandeTheme.colors.brandPrimary,
                indicatorColor = Color.Transparent,
            ),
    )
}

@Composable
private fun ParandeBottomNavItemContent(
    item: ParandeBottomNavItem,
    selected: Boolean,
) {
    val transition = updateTransition(targetState = selected, label = "BottomNavSelection")
    val selectionProgress by
        transition.animateFloat(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "BottomNavItemSelection",
        ) { isSelected ->
            if (isSelected) 1f else 0f
        }
    val containerAlpha by
        transition.animateFloat(
            transitionSpec = { tween(durationMillis = 150) },
            label = "BottomNavItemContainerAlpha",
        ) { isSelected ->
            if (isSelected) 1f else 0f
        }
    val containerColor = ParandeTheme.colors.brandPrimary

    Row(
        modifier =
            Modifier
                .height(40.dp)
                .drawBehind {
                    val progress = selectionProgress
                    val height = (32 + 8 * progress).dp.toPx()
                    val horizontalInset = 8.dp.toPx() * (1 - progress)
                    drawRoundRect(
                        color = containerColor.copy(alpha = containerAlpha),
                        topLeft = Offset(horizontalInset, (size.height - height) / 2),
                        size = Size((size.width - 2 * horizontalInset).coerceAtLeast(0f), height),
                        cornerRadius = CornerRadius((6 + 2 * progress).dp.toPx()),
                    )
                }
                .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ParandeBottomNavIcon(item = item)

        transition.AnimatedVisibility(
            visible = { it },
            enter =
                expandHorizontally(
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    expandFrom = Alignment.End,
                ) + fadeIn(animationSpec = tween(durationMillis = 100)),
            exit =
                shrinkHorizontally(
                    animationSpec = tween(durationMillis = 120),
                    shrinkTowards = Alignment.End,
                ) + fadeOut(animationSpec = tween(durationMillis = 80)),
        ) {
            BasicText(
                text = item.label,
                style =
                    ParandeTheme.typography.caption.copy(
                        color = ParandeTheme.colors.onBrandPrimary,
                    ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ParandeBottomNavIcon(item: ParandeBottomNavItem) {
    val shape = RoundedCornerShape(6.dp)

    Box(
        modifier = Modifier.size(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .padding(bottom = 1.dp)
                    .offset { IntOffset(x = 0, y = 1.dp.roundToPx()) }
                    .background(ParandeTheme.colors.borderDefault, shape),
        )
        Box(
            modifier =
                Modifier
                    .matchParentSize()
                    .padding(bottom = 1.dp)
                    .background(ParandeTheme.colors.secondaryContainer, shape)
                    .border(BorderStroke(1.dp, ParandeTheme.colors.borderDefault), shape),
        )
        Image(
            painter = painterResource(item.icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(ParandeTheme.colors.brandPrimary),
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 260, locale = "fa")
@Composable
private fun ParandeBottomNavBarPreview() {
    ProvideParandeTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(ParandeTheme.colors.surfaceCard)
                    .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            var selectedItem by remember { mutableStateOf(ParandeBottomNavItem.Search) }

            ParandeBottomNavBar(
                selectedItem = selectedItem,
                onSearchClick = { selectedItem = ParandeBottomNavItem.Search },
                onProfileClick = { selectedItem = ParandeBottomNavItem.Profile },
                onGardenClick = null,
                onMarketClick = null,
            )
        }
    }
}
