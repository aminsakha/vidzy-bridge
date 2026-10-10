package ir.kidzyland.story.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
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
    val backStack = rememberNavBackStack(HomeRoute)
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
    val selectHomeTab: () -> Unit = {
        if (backStack.lastOrNull() !is HomeRoute) navigateToHome()
    }
    val selectProfileTab: () -> Unit = {
        if (backStack.lastOrNull() !is ProfileRoute) {
            backStack.clear()
            backStack.add(ProfileRoute)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = ParandeTheme.colors.surfaceBackground,
        contentWindowInsets = if (backStack.lastOrNull() is PlayerRoute) {
            ScaffoldDefaults.contentWindowInsets.only(WindowInsetsSides.Bottom)
        } else {
            ScaffoldDefaults.contentWindowInsets
        },
    ) { contentPadding ->
        NavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize().padding(contentPadding).consumeWindowInsets(contentPadding),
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
                    ParandeTabScaffold(
                        selectedItem = ParandeBottomNavItem.Home,
                        onHomeClick = selectHomeTab,
                        onProfileClick = selectProfileTab,
                    ) { tabPadding ->
                        HomeScreenRoot(
                            onNavigateToAllCategories = {
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(AllCategoriesRoute)
                            },
                            onNavigateToCategoryStories = { categoryId ->
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(CategoryStoriesRoute(categoryId))
                            },
                            onNavigateToSearch = {
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(SearchRoute)
                            },
                            modifier = Modifier.padding(tabPadding).consumeWindowInsets(tabPadding),
                        )
                    }
                }
                entry<ProfileRoute> {
                    ParandeTabScaffold(
                        selectedItem = ParandeBottomNavItem.Profile,
                        onHomeClick = selectHomeTab,
                        onProfileClick = selectProfileTab,
                    ) { tabPadding ->
                        Box(Modifier.padding(tabPadding).consumeWindowInsets(tabPadding)) {
                            ProfileScreen()
                        }
                    }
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
                        onNavigateBack = {
                            if (backStack.lastOrNull() is AllCategoriesRoute) {
                                if (backStack.size > 1) backStack.removeLastOrNull()
                                else navigateToHome()
                            }
                        },
                        onNavigateToCategoryStories = { parentCategoryId ->
                            if (backStack.lastOrNull() is AllCategoriesRoute) {
                                backStack.add(CategoryStoriesRoute(parentCategoryId))
                            }
                        },
                    )
                }
                entry<CategoryStoriesRoute> { route ->
                    CategoryStoriesScreenRoot(
                        parentCategoryId = route.parentCategoryId,
                        onNavigateBack = {
                            if (backStack.lastOrNull() == route) backStack.removeLastOrNull()
                        },
                        onNavigateToPlayer = { storyId ->
                            if (backStack.lastOrNull() == route) backStack.add(PlayerRoute(storyId))
                        },
                    )
                }
                entry<PlayerRoute> { route ->
                    PlayerScreenRoot(
                        storyId = route.storyId,
                        onNavigateToStory = { storyId ->
                            if (backStack.lastOrNull() == route && storyId != route.storyId) {
                                backStack.add(PlayerRoute(storyId))
                            }
                        },
                        onNavigateBack = {
                            if (backStack.lastOrNull() == route) {
                                if (backStack.size > 1) backStack.removeLastOrNull()
                                else {
                                    backStack.clear()
                                    backStack.add(HomeRoute)
                                }
                            }
                        },
                    )
                }
            },
        )
    }
}

@Composable
private fun ParandeTabScaffold(
    selectedItem: ParandeBottomNavItem,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = ParandeTheme.colors.surfaceBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Box(
                Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                ParandeBottomNavBar(
                    firstItem = ParandeBottomNavItem.Home,
                    selectedItem = selectedItem,
                    onSearchClick = onHomeClick,
                    onProfileClick = onProfileClick,
                    onGardenClick = null,
                    onMarketClick = null,
                )
            }
        },
        content = content,
    )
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
