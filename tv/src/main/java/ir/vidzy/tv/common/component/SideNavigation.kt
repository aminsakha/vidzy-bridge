package ir.vidzy.tv.common.component

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.tv.material3.DrawerValue
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.NavigationDrawer
import androidx.tv.material3.NavigationDrawerItem
import androidx.tv.material3.NavigationDrawerItemDefaults
import androidx.tv.material3.Text
import androidx.tv.material3.rememberDrawerState
import ir.kidzyland.core.ui.theme.VidzyTheme
import ir.vidzy.app.tv.R
import ir.vidzy.tv.common.model.NavItem
import ir.vidzy.tv.common.navigation.Screen
import ir.vidzy.tv.common.util.LocalNavigation
import kotlinx.coroutines.launch

private fun getRouteScreenByIndex(index: Int): String =
    when (index) {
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

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SideNavigationDrawer(content: @Composable () -> Unit) {

    val navigation = LocalNavigation.current
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedIndex by remember { mutableStateOf(0) }

    val currentBackStackEntry by navigation.currentBackStackEntryAsState()
    val route = currentBackStackEntry?.destination?.route
    val isSplashOrCrashScreen = route == null ||
            route == Screen.Splash.route ||
            route == Screen.Crash.route
    val isVideoPlayerScreen = route?.startsWith(Screen.VideoPlayer.BASE_ROUTE) == true

    val items =
        listOf(
            NavItem(R.drawable.ic_home, R.string.nav_bar_home_label),
            NavItem(R.drawable.ic_search_sidebar, R.string.nav_bar_search_label),
            NavItem(R.drawable.ic_subscription, R.string.nav_bar_subscription_label),
            NavItem(R.drawable.ic_film, R.string.nav_bar_film_label),
            NavItem(R.drawable.ic_cinematic, R.string.nav_bar_cinema_label),
            NavItem(R.drawable.ic_download, R.string.nav_bar_download_label),
            NavItem(R.drawable.ic_profile, R.string.nav_bar_profile_label),
        )

    NavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            if (!isSplashOrCrashScreen && !isVideoPlayerScreen)
                Box(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .background(VidzyTheme.colors.brandPrimary)
                            .background(
                                brush =
                                    Brush.horizontalGradient(
                                        colors =
                                            listOf(
                                                Color.Transparent,
                                                VidzyTheme.colors.surfaceCardDesktop,
                                            )
                                    )
                            )
                            .onPreviewKeyEvent() { event ->
                                if (event.type == KeyEventType.KeyDown) {

                                    if (
                                        event.key == Key.DirectionLeft &&
                                        drawerState.currentValue == DrawerValue.Closed
                                    ) {
                                        scope.launch { drawerState.setValue(DrawerValue.Open) }
                                        return@onPreviewKeyEvent true
                                    }

                                    if (
                                        event.key == Key.DirectionRight &&
                                        drawerState.currentValue == DrawerValue.Open
                                    ) {
                                        scope.launch { drawerState.setValue(DrawerValue.Closed) }
                                        return@onPreviewKeyEvent true
                                    }
                                }
                                false
                            }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        items.forEachIndexed { index, item ->
                            NavigationDrawerItem(
                                modifier =
                                    Modifier.pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown()
                                            selectedIndex = index
                                            scope.launch {
                                                drawerState.setValue(DrawerValue.Closed)
                                            }
                                            navigation.navigate(getRouteScreenByIndex(index)) {
                                                popUpTo(Screen.Home.route) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        }
                                    },
                                selected = selectedIndex == index,
                                onClick = {
                                    selectedIndex = index
                                    scope.launch { drawerState.setValue(DrawerValue.Closed) }
                                    navigation.navigate(getRouteScreenByIndex(index)) {
                                        popUpTo(Screen.Home.route) { inclusive = false }
                                        launchSingleTop = true
                                    }
                                },
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(item.icon),
                                        contentDescription = stringResource(item.label),
                                        tint = VidzyTheme.colors.onPrimary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .padding(start = 4.dp),
                                    )
                                },
                                colors =
                                    NavigationDrawerItemDefaults.colors(
                                        containerColor = Color.Transparent,
                                        focusedContainerColor = VidzyTheme.colors.surfaceBackground,
                                        focusedSelectedContainerColor =
                                            VidzyTheme.colors.surfaceBackground,
                                    ),
                            ) {
                                Text(
                                    text = stringResource(item.label),
                                    style = VidzyTheme.typography.labelMedium,
                                    color = VidzyTheme.colors.textOnPrimary,
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    }
                }
        },
    ) {
        content()
    }
}
