package ir.kidzyland.story.navigation

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavBar
import ir.kidzyland.core.ui.components.bottomnavBar.ParandeBottomNavItem
import ir.kidzyland.core.ui.components.dialog.TreasuryComingSoonDialog
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.crashrecovery.CrashReportContext

@Composable
fun ParandeNavigation(
    pendingLink: String?,
    onLinkHandled: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeBackStack = rememberNavBackStack(HomeRoute)
    val profileBackStack = rememberNavBackStack(ProfileRoute)
    var isProfileSelected by rememberSaveable { mutableStateOf(false) }
    var showTreasuryDialog by rememberSaveable { mutableStateOf(false) }
    val backStack = if (isProfileSelected) profileBackStack else homeBackStack
    val currentRoute = backStack.lastOrNull()
    val activity = LocalActivity.current
    val toastHost = LocalParandeToastHost.current
    var exitDeadline by remember(currentRoute) { mutableLongStateOf(0L) }
    val isTabRoot = backStack.size == 1 && (currentRoute == HomeRoute || currentRoute == ProfileRoute)
    SideEffect { CrashReportContext.recordScreen(currentRoute.crashScreenName()) }
    val sceneStrategies = rememberCategoriesSceneStrategies(backStack)
    val layoutDirection = LocalLayoutDirection.current
    val dispatcherOwner = LocalNavigationEventDispatcherOwner.current
    val dispatcher = dispatcherOwner?.navigationEventDispatcher
    val directInput = remember { DirectNavigationEventInput() }
    DisposableEffect(dispatcher, directInput) {
        dispatcher?.addInput(directInput)
        onDispose {
            dispatcher?.removeInput(directInput)
        }
    }
    val uriHandler = LocalUriHandler.current

    val openLink: (String) -> Unit = { url ->
        when (val target = ParandeLinkRouter.resolve(url)) {
            null -> Unit
            is ParandeLinkRouter.Target.Browser -> runCatching { uriHandler.openUri(target.url) }
            is ParandeLinkRouter.Target.Destination -> {
                showTreasuryDialog = false
                val route = target.route
                val isProfileDestination =
                    route == ProfileRoute || route == FavoritesRoute || route == DownloadsRoute ||
                        profileBackStack.any { it.matchesDestination(route) }
                isProfileSelected = isProfileDestination
                val destinationStack = if (isProfileDestination) profileBackStack else homeBackStack
                destinationStack.openLinkDestination(route)
            }
        }
    }
    LaunchedEffect(pendingLink) {
        pendingLink?.let { url ->
            openLink(url)
            onLinkHandled(url)
        }
    }
    val navigateToHome: () -> Unit = {
        homeBackStack.clear()
        homeBackStack.add(HomeRoute)
        profileBackStack.clear()
        profileBackStack.add(ProfileRoute)
        isProfileSelected = false
    }

    Scaffold(
        modifier = modifier.condition(showTreasuryDialog) {
            drawWithContent {
                drawContent()
                drawRect(Color.White.copy(alpha = 0.4f))
            }.blur(3.dp)
        },
        containerColor = ParandeTheme.colors.surfaceBackground,
        contentWindowInsets = when (currentRoute) {
            is PlayerRoute, is InteractiveStoryWebRoute -> WindowInsets(0, 0, 0, 0)
            ProfileRoute -> WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
            else -> WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
        },
    ) { contentPadding ->
        val (homeEntries, profileEntries) = listOf(
            homeBackStack,
            profileBackStack
        ).map { tabBackStack ->
            val challengeResult = rememberSaveable { mutableStateOf<Long?>(null) }
            rememberDecoratedNavEntries(
                backStack = tabBackStack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = parandeEntryProvider(
                    backStack = tabBackStack,
                    navigateToHome = navigateToHome,
                    challengeResult = challengeResult,
                    onOpenLink = openLink,
                ),
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(ParandeTheme.colors.surfaceBackground)
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
                .interactiveSwipeBack(
                    backStack = backStack,
                    directInput = directInput,
                    dispatcher = dispatcher,
                ),
        ) {
            NavDisplay(
                entries = if (isProfileSelected) profileEntries else homeEntries,
                sceneStrategies = sceneStrategies,
                modifier = Modifier.fillMaxSize(),
                onBack = {
                    CrashReportContext.recordAction("navigation_back")
                    if (backStack.lastOrNull() is SelectChildRoute) {
                        backStack.popToPhoneNumber()
                    } else if (backStack.size > 1) {
                        backStack.removeLastOrNull()
                    }
                },
                transitionSpec = {
                    navigationTransition(
                        NavigationDirection.Forward,
                        layoutDirection
                    )
                },
                popTransitionSpec = {
                    navigationTransition(
                        NavigationDirection.Pop,
                        layoutDirection
                    )
                },
                predictivePopTransitionSpec = { parallaxPredictivePopTransition() },
            )
            BackHandler(enabled = isTabRoot && !showTreasuryDialog && activity != null) {
                val now = SystemClock.elapsedRealtime()
                if (now < exitDeadline) {
                    activity?.finish()
                } else {
                    exitDeadline = now + 3_000L
                    toastHost.show(UiText.StringResource(R.string.exit_description), ParandeTopToastType.Info)
                }
            }
            AnimatedVisibility(
                visible = currentRoute is HomeRoute || currentRoute is ProfileRoute,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    ParandeBottomNavBar(
                        selectedItem = if (isProfileSelected) ParandeBottomNavItem.Profile else ParandeBottomNavItem.Home,
                        onHomeClick = { isProfileSelected = false },
                        onProfileClick = { isProfileSelected = true },
                        onTreasuryClick = { showTreasuryDialog = true },
                    )
                }
            }
        }
    }
    if (showTreasuryDialog) {
        TreasuryComingSoonDialog(onDismiss = { showTreasuryDialog = false })
    }
}

private fun MutableList<NavKey>.openLinkDestination(route: NavKey) {
    val existingIndex = indexOfLast { it.matchesDestination(route) }
    if (existingIndex >= 0) {
        while (lastIndex > existingIndex) removeLastOrNull()
        return
    }
    if (lastOrNull() == HomeRoute && route is ChallengeDetailRoute) {
        add(ChallengeListRoute)
    }
    add(route)
}

private fun NavKey.matchesDestination(other: NavKey): Boolean =
    this == other || (this is PlayerRoute && other is PlayerRoute && storyId == other.storyId)
