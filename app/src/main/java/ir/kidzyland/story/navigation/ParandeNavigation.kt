package ir.kidzyland.story.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import ir.kidzyland.story.feature.home.HomeScreen
import ir.kidzyland.story.feature.profile.ProfileScreen

@Composable
fun ParandeNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(onProfileClick = { backStack.add(ProfileRoute) })
            }
            entry<ProfileRoute> {
                ProfileScreen()
            }
        },
    )
}
