package ir.kidzyland.story.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.feature.allcategories.AllCategoriesScreenRoot
import ir.kidzyland.story.feature.allcategories.component.CategoryStoriesPlaceholder
import ir.kidzyland.story.feature.categorystories.CategoryStoriesScreenRoot
import ir.kidzyland.story.feature.challenge.detail.ChallengeDetailScreenRoot
import ir.kidzyland.story.feature.challenge.list.ChallengeListScreenRoot
import ir.kidzyland.story.feature.challenge.questions.ChallengeQuestionsScreenRoot
import ir.kidzyland.story.feature.characterstories.CharacterStoriesScreenRoot
import ir.kidzyland.story.feature.downloads.DownloadsScreenRoot
import ir.kidzyland.story.feature.favorites.FavoritesScreenRoot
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

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun parandeEntryProvider(
    backStack: MutableList<NavKey>,
    navigateToHome: () -> Unit,
    challengeResult: MutableState<Long?>,
    onOpenLink: (String) -> Unit,
) = entryProvider<NavKey> {
    val navigateToAboutUs: () -> Unit = { backStack.add(AboutUsRoute) }
    val navigateToPrivacyPolicy: () -> Unit = { backStack.add(PrivacyPolicyRoute) }

    entry<HomeRoute> {
        HomeScreenRoot(
            onOpenLink = onOpenLink,
            onNavigateToPlayer = { backStack.pushFrom(HomeRoute, PlayerRoute(it)) },
            onNavigateToAllCategories = { backStack.pushFrom(HomeRoute, AllCategoriesRoute) },
            onNavigateToCategoryStories = { categoryId ->
                backStack.pushFrom(HomeRoute, CategoryStoriesRoute(categoryId))
            },
            onNavigateToSearch = { backStack.pushFrom(HomeRoute, SearchRoute) },
            onNavigateToInteractiveStories = {
                backStack.pushFrom(HomeRoute, InteractiveStoriesRoute)
            },
            onNavigateToChallengeList = { backStack.pushFrom(HomeRoute, ChallengeListRoute) },
            onNavigateToCharacterStories = { characterId, characterName ->
                backStack.pushFrom(HomeRoute, CharacterStoriesRoute(characterId, characterName))
            },
        )
    }
    entry<ChallengeListRoute> {
        ChallengeListScreenRoot(
            onOpenLink = onOpenLink,
            onNavigateBack = { backStack.popFrom(ChallengeListRoute) },
            onNavigateToChallenge = {
                backStack.pushFrom(ChallengeListRoute, ChallengeDetailRoute(it))
            },
        )
    }
    entry<ChallengeDetailRoute> { route ->
        ChallengeDetailScreenRoot(
            challengeId = route.challengeId,
            participationConfirmed = challengeResult.value == route.challengeId,
            onParticipationConsumed = { challengeResult.value = null },
            onNavigateBack = { backStack.popFrom(route) },
            onNavigateToPlayer = { backStack.pushFrom(route, PlayerRoute(it)) },
            onNavigateToQuestions = { id, title ->
                backStack.pushFrom(route, ChallengeQuestionsRoute(id, title))
            },
            onNavigateToLogin = { backStack.pushFrom(route, PhoneNumberRoute) },
        )
    }
    entry<ChallengeQuestionsRoute> { route ->
        ChallengeQuestionsScreenRoot(
            challengeId = route.challengeId,
            challengeTitle = route.challengeTitle,
            onNavigateBack = { backStack.popFrom(route) },
            onSubmitted = {
                if (backStack.lastOrNull() == route) {
                    challengeResult.value = route.challengeId
                    backStack.popFrom(route)
                }
            },
        )
    }
    entry<InteractiveStoriesRoute> {
        InteractiveStoriesScreenRoot(
            onOpenLink = onOpenLink,
            onNavigateToLogin = { backStack.pushFrom(InteractiveStoriesRoute, PhoneNumberRoute) },
            onNavigateToStory = { entityId, url, title ->
                backStack.pushFrom(
                    InteractiveStoriesRoute,
                    InteractiveStoryWebRoute(url = url, title = title, entityId = entityId),
                )
            },
            onNavigateBack = { backStack.popFrom(InteractiveStoriesRoute) },
        )
    }
    entry<InteractiveStoryWebRoute> { route ->
        InteractiveStoryWebScreenRoot(
            entityId = route.entityId,
            url = route.url,
            title = route.title,
            onNavigateBack = { backStack.popFrom(route) },
        )
    }
    entry<ProfileRoute> {
        ProfileScreenRoot(
            onNavigateToLogin = { backStack.pushFrom(ProfileRoute, PhoneNumberRoute) },
            onNavigateToDownloads = { backStack.pushFrom(ProfileRoute, DownloadsRoute) },
            onNavigateToFavorites = { backStack.pushFrom(ProfileRoute, FavoritesRoute) },
            onNavigateToPlayer = { id, startMs -> backStack.pushFrom(ProfileRoute, PlayerRoute(id, startMs)) },
            onNavigateToAboutUs = navigateToAboutUs,
            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
            onLoggedOut = navigateToHome,
        )
    }
    entry<DownloadsRoute> {
        DownloadsScreenRoot(
            onNavigateBack = { backStack.popFrom(DownloadsRoute) },
            onOpenStory = { backStack.pushFrom(DownloadsRoute, PlayerRoute(it)) },
        )
    }
    entry<SearchRoute> {
        SearchScreenRoot(
            onStoryClick = { storyId -> backStack.pushFrom(SearchRoute, PlayerRoute(storyId)) }
        )
    }
    entry<FavoritesRoute> {
        FavoritesScreenRoot(
            onNavigateBack = { backStack.popFrom(FavoritesRoute) },
            onNavigateToPlayer = { storyId ->
                backStack.pushFrom(FavoritesRoute, PlayerRoute(storyId))
            },
        )
    }
    entry<PhoneNumberRoute> {
        PhoneNumberScreenRoot(
            onNavigateBack = { backStack.popFrom(PhoneNumberRoute) },
            onNavigateToOtp = { phoneNumber, expiresInSeconds ->
                backStack.pushFrom(PhoneNumberRoute, OtpRoute(phoneNumber, expiresInSeconds))
            },
            onNavigateToAboutUs = navigateToAboutUs,
            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
        )
    }
    entry<OtpRoute> { route ->
        OtpScreenRoot(
            phoneNumber = route.phoneNumber,
            expiresInSeconds = route.expiresInSeconds,
            onNavigateToPhoneNumber = backStack::popToPhoneNumber,
            onNavigateToSelectChild = { authorizedChildren ->
                backStack.pushFrom(route, SelectChildRoute(authorizedChildren))
            },
            onFinishLogin = backStack::finishLogin,
            onNavigateToAboutUs = navigateToAboutUs,
            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
        )
    }
    entry<SelectChildRoute> { route ->
        SelectChildScreenRoot(
            authorizedChildren = route.authorizedChildren,
            onNavigateToPhoneNumber = backStack::popToPhoneNumber,
            onFinishLogin = backStack::finishLogin,
            onNavigateToAboutUs = navigateToAboutUs,
            onNavigateToPrivacyPolicy = navigateToPrivacyPolicy,
        )
    }
    entry<AboutUsRoute> {
        InfoScreenRoot(
            pageType = InfoPageType.AboutUs,
            onNavigateBack = { backStack.popFrom(AboutUsRoute) },
        )
    }
    entry<PrivacyPolicyRoute> {
        InfoScreenRoot(
            pageType = InfoPageType.PrivacyPolicy,
            onNavigateBack = { backStack.popFrom(PrivacyPolicyRoute) },
        )
    }
    entry<AllCategoriesRoute>(
        metadata =
            ListDetailSceneStrategy.listPane(detailPlaceholder = {
                DestinationWithTopInset { CategoryStoriesPlaceholder() }
            })
    ) {
        AllCategoriesScreenRoot(
            onNavigateBack = {
                if (
                    backStack.lastOrNull() is CategoryStoriesRoute &&
                        backStack.getOrNull(backStack.lastIndex - 1) is AllCategoriesRoute
                ) {
                    backStack.removeLastOrNull()
                }
                if (backStack.lastOrNull() is AllCategoriesRoute) {
                    if (backStack.size > 1) backStack.removeLastOrNull() else navigateToHome()
                }
            },
            onNavigateToCategoryStories = backStack::selectCategory,
        )
    }
    entry<CategoryStoriesRoute>(metadata = ListDetailSceneStrategy.detailPane()) { route ->
        CategoryStoriesScreenRoot(
            parentCategoryId = route.parentCategoryId,
            showBackButton = LocalListDetailSceneScope.current == null,
            onNavigateBack = { backStack.popFrom(route, keepRoot = false) },
            onNavigateToPlayer = { storyId -> backStack.pushFrom(route, PlayerRoute(storyId)) },
        )
    }
    entry<CharacterStoriesRoute> { route ->
        CharacterStoriesScreenRoot(
            characterId = route.characterId,
            characterName = route.characterName,
            onNavigateBack = { backStack.popFrom(route, keepRoot = false) },
            onNavigateToPlayer = { storyId -> backStack.pushFrom(route, PlayerRoute(storyId)) },
        )
    }
    entry<PlayerRoute> { route ->
        PlayerScreenRoot(
            storyId = route.storyId,
            startPositionMs = route.startPositionMs,
            onNavigateToDownloads = {
                if (backStack.lastOrNull() == route) {
                    val downloadsIndex = backStack.indexOfLast { it == DownloadsRoute }
                    if (downloadsIndex < 0) backStack.add(DownloadsRoute)
                    else while (backStack.lastIndex > downloadsIndex) backStack.removeLastOrNull()
                }
            },
            onNavigateToLogin = { backStack.pushFrom(route, PhoneNumberRoute) },
            onNavigateToStory = { storyId ->
                if (storyId != route.storyId) backStack.pushFrom(route, PlayerRoute(storyId))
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
}.let { provider ->
    { route: NavKey ->
        val entry = provider(route)
        when (route) {
            HomeRoute, ProfileRoute, is PlayerRoute, is InteractiveStoryWebRoute -> entry
            else -> NavEntry(navEntry = entry) {
                DestinationWithTopInset { entry.Content() }
            }
        }
    }
}

@Composable
private fun DestinationWithTopInset(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
    ) {
        content()
    }
}

private fun MutableList<NavKey>.pushFrom(source: NavKey, destination: NavKey) {
    if (lastOrNull() == source) add(destination)
}

private fun MutableList<NavKey>.popFrom(source: NavKey, keepRoot: Boolean = true) {
    if (lastOrNull() == source && (!keepRoot || size > 1)) removeLastOrNull()
}

internal fun MutableList<NavKey>.popToPhoneNumber() {
    while (lastOrNull() !is PhoneNumberRoute && size > 1) {
        removeLastOrNull()
    }
}

private fun MutableList<NavKey>.finishLogin() {
    val loginStart = indexOfLast { it is PhoneNumberRoute }
    if (loginStart > 0) {
        while (size > loginStart) removeLastOrNull()
    }
}

internal fun MutableList<NavKey>.selectCategory(parentCategoryId: Long) {
    val current = lastOrNull()
    val destination = CategoryStoriesRoute(parentCategoryId)
    if (current == destination) return
    when (current) {
        is AllCategoriesRoute -> add(destination)
        is CategoryStoriesRoute if getOrNull(lastIndex - 1) is AllCategoriesRoute ->
            this[lastIndex] = destination
    }
}
