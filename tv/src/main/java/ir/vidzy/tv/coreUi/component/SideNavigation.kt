package ir.vidzy.tv.coreUi.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import ir.vidzy.app.tv.R
import ir.vidzy.tv.coreUi.model.NavItem
import ir.vidzy.tv.coreUi.navigation.Screen
import ir.vidzy.tv.coreUi.theme.AppTextStyles
import ir.vidzy.tv.coreUi.theme.LocalNavigation
import ir.vidzy.tv.coreUi.theme.Primary800
import ir.vidzy.tv.coreUi.theme.transparent
import ir.vidzy.tv.coreUi.theme.white
import kotlinx.coroutines.delay

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SideNavigation() {
    val navigation = LocalNavigation.current
    var isFocused by remember { mutableStateOf(false) }
    var isLogoFocused by remember { mutableStateOf(false) }
    var selectedFocusedIndex by remember { mutableStateOf(0) }
    var clickTimer by remember { mutableStateOf(0) }

    LaunchedEffect(clickTimer) {
        while (true) {
            delay(1000)
            if (clickTimer == 0) break
            clickTimer -= 1
        }
    }

    val items = listOf(
        NavItem(R.drawable.ic_home, R.string.nav_bar_home_label),
        NavItem(R.drawable.ic_search_sidebar, R.string.nav_bar_search_label),
        NavItem(R.drawable.ic_subscription, R.string.nav_bar_subscription_label),
        NavItem(R.drawable.ic_film, R.string.nav_bar_film_label),
        NavItem(R.drawable.ic_cinematic, R.string.nav_bar_cinema_label),
        NavItem(R.drawable.ic_download, R.string.nav_bar_download_label),
        NavItem(R.drawable.ic_profile, R.string.nav_bar_profile_label),
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(150.dp)
            .onFocusChanged { isFocused = it.isFocused }
    ) {
        val scale by animateFloatAsState(
            targetValue = if (isLogoFocused) 1.1f else 1f,
            label = "scaleAnim"
        )

        if (isFocused) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(transparent, Primary800)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(150.dp)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = AbsoluteAlignment.Right
            ) {

                items.forEachIndexed { index, item ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .onFocusChanged {
                                if (it.isFocused) {
                                    selectedFocusedIndex = index
                                }
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (clickTimer == 0) {
                                    clickTimer = 4
                                    navigation.navigate(getRouteScreenByIndex(index)) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                        launchSingleTop = true
                                        restoreState = false
                                    }
                                }
                            }
                            .padding(horizontal = 12.dp)
                    ) {

                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = stringResource(item.label),
                            tint = white,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .shadow(if (index == selectedFocusedIndex) 12.dp else 0.dp)
                                .background(if (index == selectedFocusedIndex) Color(0xFF4A2FCF) else Color.Transparent)
                                .size(30.dp)
                                .padding(3.dp)
                        )

                        if (index == selectedFocusedIndex) {
                            Text(
                                text = stringResource(item.label),
                                style = AppTextStyles.textWhite,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }


                    }
                }
            }

            Image(
                painter = painterResource(R.drawable.ic_vidzy_logo_tv_banner),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp)
                    .size(60.dp)
                    .onFocusChanged {
                        isLogoFocused = it.isFocused
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {}
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp)
                .size(60.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
        )
    }
}

private fun getRouteScreenByIndex(index: Int): String = when (index) {
    0 -> {
        Screen.Home.route
    }

    1 -> {
        Screen.Search.route
    }

    2 -> {
        Screen.SubscriptionRoute.route
    }

    3 -> {
        Screen.SerialMovie.route
    }

    4 -> {
        Screen.Movie.route
    }

    5 -> {
        Screen.Downloads.route
    }

    6 -> {
        Screen.Profile.route
    }

    else -> {
        Screen.Home.route
    }
}

