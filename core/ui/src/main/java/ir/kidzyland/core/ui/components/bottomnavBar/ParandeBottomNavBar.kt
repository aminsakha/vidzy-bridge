package ir.kidzyland.core.ui.components.bottomnavBar

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import ir.kidzyland.core.ui.R
import ir.kidzyland.core.ui.components.button.*
import ir.kidzyland.core.ui.components.button.ParandeButtonDefaults.colors
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme

enum class ParandeBottomNavItem(
    @param:DrawableRes internal val icon: Int,
    internal val label: String,
) {
    Home(R.drawable.ic_parande_nav_home, "خانه"),
    Profile(R.drawable.ic_parande_nav_profile, "پروفایل"),
    Garden(R.drawable.ic_parande_nav_garden, "باغچه"),
    Market(R.drawable.ic_parande_nav_market, "بازار"),
}

@Composable
fun ParandeBottomNavBar(
    selectedItem: ParandeBottomNavItem,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onGardenClick: () -> Unit,
    onMarketClick: () -> Unit,
    modifier: Modifier = Modifier,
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
                .size(width = 312.dp, height = 48.dp),
    ) {
        ParandeButtonContainer(
            modifier = Modifier.matchParentSize(),
            shape = shape,
            colors = containerColors,
            hasBorder = true,
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier =
                    Modifier
                        .matchParentSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ParandeBottomNavBarItem(
                    item = ParandeBottomNavItem.Home,
                    selected = selectedItem == ParandeBottomNavItem.Home,
                    onClick = onHomeClick,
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
private fun ParandeBottomNavBarItem(
    item: ParandeBottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val transition = updateTransition(targetState = selected, label = "BottomNavSelection")
    val height by
        transition.animateDp(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "BottomNavItemHeight",
        ) { isSelected ->
            if (isSelected) 40.dp else 32.dp
        }
    val horizontalPadding by
        transition.animateDp(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "BottomNavItemHorizontalPadding",
        ) { isSelected ->
            if (isSelected) 8.dp else 0.dp
        }
    val verticalPadding by
        transition.animateDp(
            transitionSpec = {
                spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                )
            },
            label = "BottomNavItemVerticalPadding",
        ) { isSelected ->
            if (isSelected) 4.dp else 0.dp
        }
    val containerColor by
        transition.animateColor(
            transitionSpec = { tween(durationMillis = 150) },
            label = "BottomNavItemContainerColor",
        ) { isSelected ->
            if (isSelected) {
                ParandeTheme.colors.brandPrimary
            } else {
                ParandeTheme.colors.brandPrimary.copy(alpha = 0f)
            }
        }
    val cornerRadius by
        transition.animateDp(
            transitionSpec = { tween(durationMillis = 150) },
            label = "BottomNavItemCornerRadius",
        ) { isSelected ->
            if (isSelected) 8.dp else 6.dp
        }
    val interactionSource = remember { MutableInteractionSource() }
    val itemShape = RoundedCornerShape(cornerRadius)

    Row(
        modifier =
            Modifier
                .height(height)
                .clip(itemShape)
                .background(containerColor)
                .semantics(mergeDescendants = true) {
                    contentDescription = item.label
                }
                .selectable(
                    selected = selected,
                    interactionSource = interactionSource,
                    indication =
                        ripple(
                            bounded = true,
                            color =
                                if (selected) {
                                    ParandeTheme.colors.onBrandPrimary.copy(alpha = 0.24f)
                                } else {
                                    ParandeTheme.colors.brandPrimary.copy(alpha = 0.16f)
                                },
                        ),
                    role = Role.Tab,
                    onClick = onClick,
                )
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ParandeBottomNavIcon(item = item)

        AnimatedVisibility(
            visible = selected,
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
            var selectedItem by remember { mutableStateOf(ParandeBottomNavItem.Home) }

            ParandeBottomNavBar(
                selectedItem = selectedItem,
                onHomeClick = { selectedItem = ParandeBottomNavItem.Home },
                onProfileClick = { selectedItem = ParandeBottomNavItem.Profile },
                onGardenClick = { selectedItem = ParandeBottomNavItem.Garden },
                onMarketClick = { selectedItem = ParandeBottomNavItem.Market },
            )
        }
    }
}
