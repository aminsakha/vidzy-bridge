package ir.kidzyland.story.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavBar
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavItem
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.feature.allcategories.AllCategoriesScreenRoot
import ir.kidzyland.story.feature.categorystories.CategoryStoriesScreenRoot
import ir.kidzyland.story.feature.characterstories.CharacterStoriesScreenRoot
import ir.kidzyland.story.feature.home.HomeScreenRoot
import ir.kidzyland.story.feature.info.InfoPageType
import ir.kidzyland.story.feature.info.InfoScreenRoot
import ir.kidzyland.story.feature.login.otp.OtpScreenRoot
import ir.kidzyland.story.feature.login.phonenumber.PhoneNumberScreenRoot
import ir.kidzyland.story.feature.login.selectchild.SelectChildScreenRoot
import ir.kidzyland.story.feature.player.PlayerScreenRoot
import ir.kidzyland.story.feature.profile.ProfileScreenRoot
import ir.kidzyland.story.feature.search.SearchScreenRoot

@Composable
fun ParandeNavigation(modifier: Modifier = Modifier) {
    // TODO: Remove temporary direct Player entry after testing.
    val homeBackStack = rememberNavBackStack(HomeRoute)
    val profileBackStack = rememberNavBackStack(ProfileRoute)
    var isProfileSelected by rememberSaveable { mutableStateOf(false) }
    val backStack = if (isProfileSelected) profileBackStack else homeBackStack
    val forwardDirection =
        if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
    val navigateToHome: () -> Unit = {
        homeBackStack.clear()
        homeBackStack.add(HomeRoute)
        profileBackStack.clear()
        profileBackStack.add(ProfileRoute)
        isProfileSelected = false
    }
    val navigateToPhoneNumber: (MutableList<NavKey>) -> Unit = { stack ->
        while (stack.lastOrNull() !is PhoneNumberRoute && stack.size > 1) {
            stack.removeLastOrNull()
        }
    }
    val finishLogin: (MutableList<NavKey>) -> Unit = { stack ->
        val loginStart = stack.indexOfLast { it is PhoneNumberRoute }
        if (loginStart > 0) {
            while (stack.size > loginStart) stack.removeLastOrNull()
        }
    }
    val selectHomeTab: () -> Unit = {
        isProfileSelected = false
    }
    val selectProfileTab: () -> Unit = {
        isProfileSelected = true
    }

    Scaffold(
        modifier = modifier,
        containerColor = ParandeTheme.colors.surfaceBackground,
        contentWindowInsets = if (backStack.lastOrNull() is PlayerRoute) {
            WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        } else {
            WindowInsets.safeDrawing
        },
        bottomBar = {
            if (backStack.lastOrNull() is HomeRoute || backStack.lastOrNull() is ProfileRoute) {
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
                        onHomeClick = selectHomeTab,
                        onProfileClick = selectProfileTab,
                        onGardenClick = null,
                        onMarketClick = null,
                    )
                }
            }
        },
    ) { contentPadding ->
        val entriesByTab = listOf(homeBackStack, profileBackStack).map { tabBackStack ->
            val backStack = tabBackStack
            val navigateToAboutUs: () -> Unit = { backStack.add(AboutUsRoute) }
            val navigateToPrivacyPolicy: () -> Unit = { backStack.add(PrivacyPolicyRoute) }
            rememberDecoratedNavEntries(
                backStack = tabBackStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider<NavKey> {
                    entry<HomeRoute> {
                        HomeScreenRoot(
                            onNavigateToAllCategories = {
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(
                                    AllCategoriesRoute
                                )
                            },
                            onNavigateToCategoryStories = { categoryId ->
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(
                                    CategoryStoriesRoute(categoryId)
                                )
                            },
                            onNavigateToSearch = {
                                if (backStack.lastOrNull() is HomeRoute) backStack.add(SearchRoute)
                            },
                            onNavigateToCharacterStories = { characterId, characterName ->
                                if (backStack.lastOrNull() is HomeRoute) {
                                    backStack.add(CharacterStoriesRoute(characterId, characterName))
                                }
                            },
                        )
                    }
                    entry<ProfileRoute> {
                        ProfileScreenRoot(
                            onNavigateToLogin = {
                                if (backStack.lastOrNull() is ProfileRoute) {
                                    backStack.add(PhoneNumberRoute)
                                }
                            },
                        )
                    }
                    entry<SearchRoute> {
                        SearchScreenRoot(
                            onStoryClick = { storyId ->
                                if (backStack.lastOrNull() is SearchRoute) {
                                    backStack.add(PlayerRoute(storyId))
                                }
                            },
                        )
                    }
                    entry<PhoneNumberRoute> {
                        PhoneNumberScreenRoot(
                            onNavigateBack = {
                                if (backStack.lastOrNull() is PhoneNumberRoute && backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                }
                            },
                            onNavigateToOtp = { phoneNumber, expiresInSeconds ->
                                if (backStack.lastOrNull() is PhoneNumberRoute) {
                                    backStack.add(OtpRoute(phoneNumber, expiresInSeconds))
                                }
                            },
                            onNavigateToAboutUs = navigateToAboutUs,
                            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                        )
                    }
                    entry<OtpRoute> { route ->
                        OtpScreenRoot(
                            phoneNumber = route.phoneNumber,
                            expiresInSeconds = route.expiresInSeconds,
                            onNavigateToPhoneNumber = { navigateToPhoneNumber(backStack) },
                            onNavigateToSelectChild = { authorizedChildren ->
                                if (backStack.lastOrNull() == route) {
                                    backStack.add(SelectChildRoute(authorizedChildren))
                                }
                            },
                            onFinishLogin = { finishLogin(backStack) },
                            onNavigateToAboutUs = navigateToAboutUs,
                            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                        )
                    }
                    entry<SelectChildRoute> { route ->
                        SelectChildScreenRoot(
                            authorizedChildren = route.authorizedChildren,
                            onNavigateToPhoneNumber = { navigateToPhoneNumber(backStack) },
                            onFinishLogin = { finishLogin(backStack) },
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
                                if (backStack.lastOrNull() == route) backStack.add(
                                    PlayerRoute(
                                        storyId
                                    )
                                )
                            },
                        )
                    }
                    entry<CharacterStoriesRoute> { route ->
                        CharacterStoriesScreenRoot(
                            characterId = route.characterId,
                            characterName = route.characterName,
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
                            onNavigateToLogin = {
                                if (backStack.lastOrNull() == route) backStack.add(PhoneNumberRoute)
                            },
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
        val tabContentKeys = entriesByTab.map { it.first().contentKey }.toSet()
        NavDisplay(
            entries = entriesByTab[if (isProfileSelected) 1 else 0],
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding),
            onBack = {
                if (backStack.lastOrNull() is SelectChildRoute) {
                    navigateToPhoneNumber(backStack)
                } else if (backStack.size > 1) {
                    backStack.removeLastOrNull()
                }
            },
            transitionSpec = { navigationTransition(forwardDirection, tabContentKeys) },
            popTransitionSpec = { navigationTransition(-forwardDirection, tabContentKeys) },
            predictivePopTransitionSpec = {
                navigationTransition(
                    -forwardDirection,
                    tabContentKeys
                )
            },
        )
    }
}

private fun AnimatedContentTransitionScope<Scene<NavKey>>.navigationTransition(
    direction: Int,
    tabContentKeys: Set<Any>,
): ContentTransform {
    val initialRoute = initialState.entries.lastOrNull()?.contentKey
    val targetRoute = targetState.entries.lastOrNull()?.contentKey
    return if (initialRoute in tabContentKeys && targetRoute in tabContentKeys) {
        fadeIn(tween(TAB_TRANSITION_DURATION_MILLIS)) togetherWith
                fadeOut(tween(TAB_TRANSITION_DURATION_MILLIS))
    } else {
        horizontalSlideTransition(direction)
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
private const val TAB_TRANSITION_DURATION_MILLIS = 200
