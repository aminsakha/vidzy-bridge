package ir.kidzyland.story.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavBar
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavItem
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.story.notification.NotificationPermissionPrompt

@Composable
fun ParandeNavigation(
    preferences: StoryPreferences,
    modifier: Modifier = Modifier,
) {
    val homeBackStack = rememberNavBackStack(HomeRoute)
    val profileBackStack = rememberNavBackStack(ProfileRoute)
    var isProfileSelected by rememberSaveable { mutableStateOf(false) }
    val backStack = if (isProfileSelected) profileBackStack else homeBackStack
    val currentRoute = backStack.lastOrNull()
    val sceneStrategies = rememberCategoriesSceneStrategies(backStack)
    val forwardDirection = navigationSlideDirection()
    val navigateToHome: () -> Unit = {
        homeBackStack.clear()
        homeBackStack.add(HomeRoute)
        profileBackStack.clear()
        profileBackStack.add(ProfileRoute)
        isProfileSelected = false
    }

    Scaffold(
        modifier = modifier,
        containerColor = ParandeTheme.colors.surfaceBackground,
        contentWindowInsets = if (currentRoute is PlayerRoute || currentRoute is InteractiveStoryWebRoute) {
            WindowInsets(0, 0, 0, 0)
        } else {
            WindowInsets.safeDrawing
        },
        bottomBar = {
            if (currentRoute is HomeRoute || currentRoute is ProfileRoute) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                        )
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ParandeBottomNavBar(
                        selectedItem = if (isProfileSelected) ParandeBottomNavItem.Profile else ParandeBottomNavItem.Home,
                        onHomeClick = { isProfileSelected = false },
                        onProfileClick = { isProfileSelected = true },
                        onGardenClick = null,
                        onMarketClick = null,
                    )
                }
            }
        },
    ) { contentPadding ->
        val entriesByTab = listOf(homeBackStack, profileBackStack).map { tabBackStack ->
            val challengeResult = rememberSaveable { mutableStateOf<Long?>(null) }
            rememberDecoratedNavEntries(
                backStack = tabBackStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = parandeEntryProvider(tabBackStack, navigateToHome, challengeResult),
            )
        }
        NavDisplay(
            entries = entriesByTab[if (isProfileSelected) 1 else 0],
            sceneStrategies = sceneStrategies,
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            onBack = {
                if (backStack.lastOrNull() is SelectChildRoute) {
                    backStack.popToPhoneNumber()
                } else if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            transitionSpec = { navigationTransition(forwardDirection) },
            popTransitionSpec = { navigationTransition(-forwardDirection) },
            predictivePopTransitionSpec = { navigationTransition(-forwardDirection) },
        )
    }
    NotificationPermissionPrompt(
        preferences = preferences,
        isHomeVisible = currentRoute is HomeRoute,
    )
}
