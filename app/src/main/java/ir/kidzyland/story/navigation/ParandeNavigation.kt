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
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.story.feature.allcategories.AllCategoriesScreenRoot
import ir.kidzyland.story.feature.categorystories.CategoryStoriesScreenRoot
import ir.kidzyland.story.feature.characterstories.CharacterStoriesScreenRoot
import ir.kidzyland.story.feature.home.HomeScreenRoot
import ir.kidzyland.story.feature.info.InfoPageType
import ir.kidzyland.story.feature.info.InfoScreenRoot
import ir.kidzyland.story.feature.interactivestories.InteractiveStoriesScreenRoot
import ir.kidzyland.story.feature.interactivestories.web.InteractiveStoryWebScreenRoot
import ir.kidzyland.story.feature.login.otp.OtpScreenRoot
import ir.kidzyland.story.feature.login.phonenumber.PhoneNumberScreenRoot
import ir.kidzyland.story.feature.login.selectchild.SelectChildScreenRoot
import ir.kidzyland.story.feature.player.PlayerScreenRoot
import ir.kidzyland.story.feature.profile.ProfileScreenRoot
import ir.kidzyland.story.feature.search.SearchScreenRoot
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
        contentWindowInsets = if (backStack.lastOrNull() is PlayerRoute || backStack.lastOrNull() is InteractiveStoryWebRoute) {
            WindowInsets(0, 0, 0, 0)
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
            val navigateToAboutUs: () -> Unit = { tabBackStack.add(AboutUsRoute) }
            val navigateToPrivacyPolicy: () -> Unit = { tabBackStack.add(PrivacyPolicyRoute) }
            rememberDecoratedNavEntries(
                backStack = tabBackStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<HomeRoute> {
                        HomeScreenRoot(
                            onNavigateToAllCategories = {
                                if (tabBackStack.lastOrNull() is HomeRoute) tabBackStack.add(
                                    AllCategoriesRoute
                                )
                            },
                            onNavigateToCategoryStories = { categoryId ->
                                if (tabBackStack.lastOrNull() is HomeRoute) tabBackStack.add(
                                    CategoryStoriesRoute(categoryId)
                                )
                            },
                            onNavigateToSearch = {
                                if (tabBackStack.lastOrNull() is HomeRoute) tabBackStack.add(
                                    SearchRoute
                                )
                            },
                            onNavigateToInteractiveStories = {
                                if (tabBackStack.lastOrNull() is HomeRoute) {
                                    tabBackStack.add(InteractiveStoriesRoute)
                                }
                            },
                            onNavigateToCharacterStories = { characterId, characterName ->
                                if (tabBackStack.lastOrNull() is HomeRoute) {
                                    tabBackStack.add(
                                        CharacterStoriesRoute(
                                            characterId,
                                            characterName
                                        )
                                    )
                                }
                            },
                        )
                    }
                    entry<InteractiveStoriesRoute> {
                        InteractiveStoriesScreenRoot(
                            onNavigateToStory = { url, title ->
                                if (tabBackStack.lastOrNull() is InteractiveStoriesRoute) {
                                    tabBackStack.add(InteractiveStoryWebRoute(url, title))
                                }
                            },
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() is InteractiveStoriesRoute && tabBackStack.size > 1) {
                                    tabBackStack.removeLastOrNull()
                                }
                            },
                        )
                    }
                    entry<InteractiveStoryWebRoute> { route ->
                        InteractiveStoryWebScreenRoot(
                            url = route.url,
                            title = route.title,
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() == route && tabBackStack.size > 1) {
                                    tabBackStack.removeLastOrNull()
                                }
                            },
                        )
                    }
                    entry<ProfileRoute> {
                        ProfileScreenRoot(
                            onNavigateToLogin = {
                                if (tabBackStack.lastOrNull() is ProfileRoute) {
                                    tabBackStack.add(PhoneNumberRoute)
                                }
                            },
                        )
                    }
                    entry<SearchRoute> {
                        SearchScreenRoot(
                            onStoryClick = { storyId ->
                                if (tabBackStack.lastOrNull() is SearchRoute) {
                                    tabBackStack.add(PlayerRoute(storyId))
                                }
                            },
                        )
                    }
                    entry<PhoneNumberRoute> {
                        PhoneNumberScreenRoot(
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() is PhoneNumberRoute && tabBackStack.size > 1) {
                                    tabBackStack.removeLastOrNull()
                                }
                            },
                            onNavigateToOtp = { phoneNumber, expiresInSeconds ->
                                if (tabBackStack.lastOrNull() is PhoneNumberRoute) {
                                    tabBackStack.add(OtpRoute(phoneNumber, expiresInSeconds))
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
                            onNavigateToPhoneNumber = { navigateToPhoneNumber(tabBackStack) },
                            onNavigateToSelectChild = { authorizedChildren ->
                                if (tabBackStack.lastOrNull() == route) {
                                    tabBackStack.add(SelectChildRoute(authorizedChildren))
                                }
                            },
                            onFinishLogin = { finishLogin(tabBackStack) },
                            onNavigateToAboutUs = navigateToAboutUs,
                            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                        )
                    }
                    entry<SelectChildRoute> { route ->
                        SelectChildScreenRoot(
                            authorizedChildren = route.authorizedChildren,
                            onNavigateToPhoneNumber = { navigateToPhoneNumber(tabBackStack) },
                            onFinishLogin = { finishLogin(tabBackStack) },
                            onNavigateToAboutUs = navigateToAboutUs,
                            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
                        )
                    }
                    entry<AboutUsRoute> {
                        InfoScreenRoot(
                            pageType = InfoPageType.AboutUs,
                            onNavigateBack = { tabBackStack.removeLastOrNull() },
                        )
                    }
                    entry<PrivacyPolicyRoute> {
                        InfoScreenRoot(
                            pageType = InfoPageType.PrivacyPolicy,
                            onNavigateBack = { tabBackStack.removeLastOrNull() },
                        )
                    }
                    entry<AllCategoriesRoute> {
                        AllCategoriesScreenRoot(
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() is AllCategoriesRoute) {
                                    if (tabBackStack.size > 1) tabBackStack.removeLastOrNull()
                                    else navigateToHome()
                                }
                            },
                            onNavigateToCategoryStories = { parentCategoryId ->
                                if (tabBackStack.lastOrNull() is AllCategoriesRoute) {
                                    tabBackStack.add(CategoryStoriesRoute(parentCategoryId))
                                }
                            },
                        )
                    }
                    entry<CategoryStoriesRoute> { route ->
                        CategoryStoriesScreenRoot(
                            parentCategoryId = route.parentCategoryId,
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() == route) tabBackStack.removeLastOrNull()
                            },
                            onNavigateToPlayer = { storyId ->
                                if (tabBackStack.lastOrNull() == route) tabBackStack.add(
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
                                if (tabBackStack.lastOrNull() == route) tabBackStack.removeLastOrNull()
                            },
                            onNavigateToPlayer = { storyId ->
                                if (tabBackStack.lastOrNull() == route) tabBackStack.add(
                                    PlayerRoute(
                                        storyId
                                    )
                                )
                            },
                        )
                    }
                    entry<PlayerRoute> { route ->
                        PlayerScreenRoot(
                            storyId = route.storyId,
                            onNavigateToLogin = {
                                if (tabBackStack.lastOrNull() == route) tabBackStack.add(
                                    PhoneNumberRoute
                                )
                            },
                            onNavigateToStory = { storyId ->
                                if (tabBackStack.lastOrNull() == route && storyId != route.storyId) {
                                    tabBackStack.add(PlayerRoute(storyId))
                                }
                            },
                            onNavigateBack = {
                                if (tabBackStack.lastOrNull() == route) {
                                    if (tabBackStack.size > 1) tabBackStack.removeLastOrNull()
                                    else {
                                        tabBackStack.clear()
                                        tabBackStack.add(HomeRoute)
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
    NotificationPermissionPrompt(
        preferences = preferences,
        isHomeVisible = backStack.lastOrNull() is HomeRoute,
    )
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
