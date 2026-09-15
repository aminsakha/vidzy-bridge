package ir.kidzyland.story.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import ir.kidzyland.core.ui.components.toast.ParandeTopToast
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.story.feature.home.HomeScreen
import ir.kidzyland.story.feature.login.LoginFlowScreen
import ir.kidzyland.story.feature.profile.ProfileScreen
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ParandeNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeRoute)
    var loginSuccessMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(loginSuccessMessage) {
        if (loginSuccessMessage != null) {
            delay(LOGIN_SUCCESS_MESSAGE_DURATION_MILLIS.milliseconds)
            loginSuccessMessage = null
        }
    }

    Box(modifier = modifier) {
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize(),
            onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<HomeRoute> {
                    HomeScreen(
                        onProfileClick = { backStack.add(ProfileRoute) },
                        onLoginClick = { backStack.add(LoginRoute) },
                    )
                }
                entry<ProfileRoute> {
                    ProfileScreen()
                }
                entry<LoginRoute> {
                    LoginFlowScreen(
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onLoginFinished = { successMessage ->
                            if (backStack.lastOrNull() is LoginRoute) {
                                backStack.removeLastOrNull()
                            }
                            if (backStack.isEmpty()) backStack.add(HomeRoute)
                            loginSuccessMessage = successMessage
                        },
                    )
                }
            },
        )

        loginSuccessMessage?.let { message ->
            ParandeTopToast(
                message = message,
                modifier = Modifier.width(312.dp),
                type = ParandeTopToastType.Secondary,
            )
        }
    }
}

private const val LOGIN_SUCCESS_MESSAGE_DURATION_MILLIS = 2_000L
