package ir.kidzyland.story.feature.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastDuration
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.crashrecovery.CrashReportContext
import ir.kidzyland.story.feature.home.component.HomeCategories
import ir.kidzyland.story.feature.home.component.HomeCharacters
import ir.kidzyland.story.feature.home.component.HomeHeader
import ir.kidzyland.story.feature.home.component.HomeRecommendation
import ir.kidzyland.story.feature.home.component.NotificationPermissionDialog
import ir.kidzyland.story.notification.isNotificationPermissionRequired
import ir.kidzyland.story.util.NetworkType
import ir.kidzyland.story.util.getNetworkType
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreenRoot(
    onNavigateToAllCategories: () -> Unit,
    onNavigateToCategoryStories: (Long) -> Unit,
    onNavigateToCharacterStories: (Long, String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToInteractiveStories: () -> Unit,
    onNavigateToChallengeList: () -> Unit,
    onNavigateToPlayer: (Long) -> Unit,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val toastHost = LocalParandeToastHost.current
    LaunchedEffect(Unit) {
        if (context.getNetworkType() == NetworkType.Vpn) {
            toastHost.show(
                UiText.StringResource(R.string.home_vpn_warning),
                type = ParandeTopToastType.Error,
                duration = ParandeTopToastDuration.Long,
            )
        }
    }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var notificationPromptHandled by rememberSaveable { mutableStateOf(false) }

    CollectSideEffect(viewModel.sideEffect) { effect ->
        when (effect) {
            HomeContract.Effect.NavigateToAllCategories -> onNavigateToAllCategories()
            HomeContract.Effect.NavigateToSearch -> onNavigateToSearch()
            HomeContract.Effect.NavigateToInteractiveStories -> onNavigateToInteractiveStories()
            HomeContract.Effect.NavigateToChallengeList -> onNavigateToChallengeList()
            is HomeContract.Effect.NavigateToPlayer -> onNavigateToPlayer(effect.storyId)
            is HomeContract.Effect.NavigateToCategoryStories -> onNavigateToCategoryStories(effect.categoryId)
            is HomeContract.Effect.NavigateToCharacterStories ->
                onNavigateToCharacterStories(effect.characterId, effect.characterName)

            is HomeContract.Effect.OpenBannerLink ->
                onOpenLink(effect.link)
        }
    }

    HomeScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )

    if (!notificationPromptHandled && lifecycleState == Lifecycle.State.RESUMED &&
        context.isNotificationPermissionRequired()
    ) {
        val showDialog by produceState(false) {
            delay(800.milliseconds)
            value = true
        }
        if (showDialog) {
            NotificationPermissionDialog(
                onConfirm = {
                    if (!notificationPromptHandled) {
                        notificationPromptHandled = true
                        if (context.isNotificationPermissionRequired()) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                },
                onDismissRequest = { notificationPromptHandled = true },
            )
        }
    }
}

@Composable
private fun HomeScreen(
    state: HomeContract.State,
    onAction: (HomeContract.Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasFullScreenError = !state.isCategoriesLoading && !state.isCharactersLoading &&
            state.hasCategoriesError && state.charactersError != null &&
            !state.isRecommendationLoading && state.recommendedStory == null
    Crossfade(
        targetState = hasFullScreenError,
        modifier = modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground),
        label = "HomeContentState",
    ) { showFullScreenError ->
        if (showFullScreenError) {
            ParandeFullScreenError(
                onRetryClick = { onAction(HomeContract.Action.RetryClicked) },
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top
                    )
                ),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column {
                    HomeHeader(
                        banners = state.banners,
                        onBannerLinkClick = { onAction(HomeContract.Action.BannerClicked(it)) },
                        onSearchClick = {
                            CrashReportContext.recordAction("home_search_clicked")
                            onAction(HomeContract.Action.SearchClicked)
                        },
                        onInteractiveStoriesClick = { onAction(HomeContract.Action.InteractiveStoriesClicked) },
                        onChallengeListClick = { onAction(HomeContract.Action.ChallengeListClicked) },
                    )
                }
                HomeRecommendation(state, onAction)
                HomeCategories(state, onAction)
                HomeCharacters(state, onAction)
            }
        }
    }
}

@Preview(name = "خانه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun HomeScreenPreview(
    @PreviewParameter(HomePreviewProvider::class) scenario: HomePreviewScenario,
) {
    ProvideParandeTheme {
        HomeScreen(
            state = scenario.state,
            onAction = {},
        )
    }
}
