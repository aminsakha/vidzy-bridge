package ir.kidzyland.story.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavBar
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavItem
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.feature.categories.AllCategoriesScreenRoot
import ir.kidzyland.story.feature.categories.stories.CategoryStoriesScreenRoot
import ir.kidzyland.story.feature.home.HomeScreenRoot
import ir.kidzyland.story.feature.info.InfoPageType
import ir.kidzyland.story.feature.info.InfoScreenRoot
import ir.kidzyland.story.feature.login.otp.OtpScreenRoot
import ir.kidzyland.story.feature.login.phonenumber.PhoneNumberScreenRoot
import ir.kidzyland.story.feature.login.selectchild.SelectChildScreenRoot
import ir.kidzyland.story.feature.player.PlayerScreenRoot
import ir.kidzyland.story.feature.profile.ProfileScreen
import ir.kidzyland.story.feature.search.SearchScreenRoot

@Composable
fun ParandeNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(SearchRoute)
    val forwardDirection =
        if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val navigateToHome: () -> Unit = {
        backStack.clear()
        backStack.add(HomeRoute)
    }
    val navigateToPhoneNumber: () -> Unit = {
        while (backStack.lastOrNull() !is PhoneNumberRoute && backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }
    val navigateToAboutUs: () -> Unit = { backStack.add(AboutUsRoute) }
    val navigateToPrivacyPolicy: () -> Unit = { backStack.add(PrivacyPolicyRoute) }
    val selectedBottomNavItem =
        when (backStack.lastOrNull()) {
            is PlayerRoute -> ParandeBottomNavItem.Profile
            else -> ParandeBottomNavItem.Search
        }

    Scaffold(
        modifier = modifier,
        containerColor = ParandeTheme.colors.surfaceBackground,
        bottomBar = {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                ParandeBottomNavBar(
                    selectedItem = selectedBottomNavItem,
                    onSearchClick = {
                        if (backStack.lastOrNull() !is SearchRoute) {
                            backStack.clear()
                            backStack.add(SearchRoute)
                        }
                    },
                    onProfileClick = {
                        if (backStack.lastOrNull() !is PlayerRoute) {
                            backStack.clear()
                            backStack.add(PlayerRoute(TEMPORARY_PLAYER_STORY_ID))
                        }
                    },
                    onGardenClick = null,
                    onMarketClick = null,
                )
            }
        },
    ) { contentPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            onBack = {
                if (backStack.lastOrNull() is SelectChildRoute) {
                    navigateToPhoneNumber()
                } else if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            transitionSpec = { horizontalSlideTransition(forwardDirection) },
            popTransitionSpec = { horizontalSlideTransition(-forwardDirection) },
            predictivePopTransitionSpec = { horizontalSlideTransition(-forwardDirection) },
            entryProvider = entryProvider {
                entry<HomeRoute> {
                    HomeScreenRoot()
                }
                entry<ProfileRoute> {
                    ProfileScreen()
                }
                entry<SearchRoute> {
                    SearchScreenRoot(onStoryClick = {})
                }
                entry<PhoneNumberRoute> {
                    PhoneNumberScreenRoot(
                        onNavigateBack = {
                            if (backStack.size > 1) backStack.removeLastOrNull()
                        },
                        onNavigateToOtp = { phoneNumber, expiresInSeconds ->
                            backStack.add(OtpRoute(phoneNumber, expiresInSeconds))
                        },
                        onNavigateToAboutUs = navigateToAboutUs,
                        onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                    )
                }
                entry<OtpRoute> { route ->
                    OtpScreenRoot(
                        phoneNumber = route.phoneNumber,
                        expiresInSeconds = route.expiresInSeconds,
                        onNavigateToPhoneNumber = navigateToPhoneNumber,
                        onNavigateToSelectChild = { authorizedChildren ->
                            backStack.add(SelectChildRoute(authorizedChildren))
                        },
                        onFinishLogin = navigateToHome,
                        onNavigateToAboutUs = navigateToAboutUs,
                        onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                    )
                }
                entry<SelectChildRoute> { route ->
                    SelectChildScreenRoot(
                        authorizedChildren = route.authorizedChildren,
                        onNavigateToPhoneNumber = navigateToPhoneNumber,
                        onFinishLogin = navigateToHome,
                        onNavigateToAboutUs = navigateToAboutUs,
                        onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                    )
                }
                entry<AboutUsRoute> {
                    InfoScreenRoot(
                        pageType = InfoPageType.AboutUs,
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<PrivacyPolicyRoute> {
                    InfoScreenRoot(
                        pageType = InfoPageType.PrivacyPolicy,
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
                entry<AllCategoriesRoute> {
                    AllCategoriesScreenRoot(
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onNavigateToCategoryStories = { parentCategoryId ->
                            backStack.add(CategoryStoriesRoute(parentCategoryId))
                        },
                    )
                }
                entry<CategoryStoriesRoute> { route ->
                    CategoryStoriesScreenRoot(
                        parentCategoryId = route.parentCategoryId,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onNavigateToPlayer = { storyId -> backStack.add(PlayerRoute(storyId)) },
                    )
                }
                entry<PlayerRoute> { route ->
                    PlayerScreenRoot(
                        storyId = route.storyId,
                        onNavigateToStory = { storyId ->
                            backStack.removeLastOrNull()
                            backStack.add(PlayerRoute(storyId))
                        },
                    )
                }
            },
        )
    }
}

private fun horizontalSlideTransition(direction: Int) =
    slideInHorizontally(
        initialOffsetX = { fullWidth -> fullWidth * direction },
        animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
    ) togetherWith
        slideOutHorizontally(
            targetOffsetX = { fullWidth -> -fullWidth * direction },
            animationSpec = tween(NAV_TRANSITION_DURATION_MILLIS, easing = FastOutSlowInEasing),
        )

private const val NAV_TRANSITION_DURATION_MILLIS = 300
private const val TEMPORARY_PLAYER_STORY_ID = 0L
