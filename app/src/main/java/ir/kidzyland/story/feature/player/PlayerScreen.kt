package ir.kidzyland.story.feature.player

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.withResumed
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeConfirmationDialog
import ir.kidzyland.core.ui.components.dialog.ParandeLoginRequiredDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.loading.ParandeFullScreenLoading
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.components.topbar.ParandeTopBarStyle
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.component.PlayerDetailsCard
import ir.kidzyland.story.feature.player.component.PlayerFullscreenWindow
import ir.kidzyland.story.feature.player.component.PlayerGallery
import ir.kidzyland.story.feature.player.component.PlayerRatingDialog
import ir.kidzyland.story.feature.player.component.SuggestedStories
import ir.kidzyland.story.feature.player.component.playStoryTitle
import ir.kidzyland.story.feature.player.component.shareStory

@Composable
fun PlayerScreenRoot(
    storyId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToStory: (Long) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    modifier: Modifier = Modifier,
    startPositionMs: Long? = null,
    viewModel: PlayerViewModel = hiltViewModel<PlayerViewModel, PlayerViewModel.Factory>(
        creationCallback = { factory -> factory.create(storyId, startPositionMs) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    PlayerFullscreenWindow(isFullscreen)
    BackHandler(enabled = isFullscreen) { isFullscreen = false }
    if (state.showDownloadConfirmation) {
        ParandeConfirmationDialog(
            title = stringResource(R.string.downloads_start_confirmation),
            confirmText = stringResource(R.string.player_download),
            dismissText = stringResource(R.string.favorites_remove_cancel),
            onConfirm = { viewModel.onAction(PlayerContract.Action.DownloadConfirmed) },
            onDismissRequest = { viewModel.onAction(PlayerContract.Action.DownloadDismissed) },
        )
    }
    val context = LocalContext.current
    val toastHost = LocalParandeToastHost.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onAction(PlayerContract.Action.ScreenPaused)
    }
    val audioTitle = state.audioTitle
    LaunchedEffect(viewModel, lifecycle, audioTitle) {
        if (audioTitle == null) return@LaunchedEffect
        try {
            lifecycle.withResumed { }
            playStoryTitle(audioTitle) {
                viewModel.uiState.value.audioTitle == audioTitle && viewModel.canPlayTitle()
            }
        } finally {
            viewModel.clearAudioTitle()
        }
    }
    CollectSideEffect(
        viewModel.playbackErrors,
        minActiveState = Lifecycle.State.RESUMED
    ) { message ->
        toastHost.show(message, ParandeTopToastType.Error)
    }
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        when (effect) {
            PlayerContract.Effect.NavigateBack -> onNavigateBack()
            PlayerContract.Effect.NavigateToLogin -> onNavigateToLogin()
            PlayerContract.Effect.NavigateToDownloads -> {
                isFullscreen = false
                onNavigateToDownloads()
            }

            is PlayerContract.Effect.ShowDownloadInfo ->
                toastHost.show(effect.message, type = ParandeTopToastType.Info)

            is PlayerContract.Effect.NavigateToStory -> onNavigateToStory(effect.storyId)
            is PlayerContract.Effect.ShowMessage -> toastHost.show(
                effect.message,
                type = if (effect.isError) ParandeTopToastType.Error else ParandeTopToastType.Success,
            )

            is PlayerContract.Effect.ShareStory -> shareStory(
                context,
                effect.storyId,
                effect.message
            )
        }
    }
    PlayerScreen(
        state = state,
        isFullscreen = isFullscreen,
        onFullscreenChange = { isFullscreen = it },
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun PlayerScreen(
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    modifier: Modifier = Modifier,
    isFullscreen: Boolean = false,
    onFullscreenChange: (Boolean) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    if (state.showLoginRequiredDialog) {
        ParandeLoginRequiredDialog(
            onLoginClick = { onAction(PlayerContract.Action.LoginClicked) },
            onDismissRequest = { onAction(PlayerContract.Action.LoginDialogDismissed) },
        )
    }
    if (state.showRatingDialog && !state.showLoginRequiredDialog) {
        PlayerRatingDialog(
            onSubmit = { onAction(PlayerContract.Action.RatingSubmitted(it)) },
            onDismissRequest = { onAction(PlayerContract.Action.RatingDialogDismissed) },
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ParandeTheme.colors.surfaceBackground)
            .condition(!isFullscreen) {
                windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Crossfade(
            targetState = state.isGalleryLoading to (state.galleryErrorMessage != null),
            modifier = Modifier.fillMaxSize(),
            label = "PlayerContentState",
        ) { (isLoading, hasError) ->
            when {
                isLoading -> ParandeFullScreenLoading()
                hasError ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        ParandeFullScreenError(
                            onRetryClick = { onAction(PlayerContract.Action.RetryClicked) },
                            description =
                                state.galleryErrorMessage
                                    ?: UiText.StringResource(
                                        ir.kidzyland.core.ui.R.string.full_screen_error_description
                                    ),
                        )
                    }

                else ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .condition(!isFullscreen) { verticalScroll(scrollState) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PlayerGallery(
                            state = state,
                            onBackClick = { onAction(PlayerContract.Action.BackClicked) },
                            onAction = onAction,
                            isFullscreen = isFullscreen,
                            onFullscreenChange = onFullscreenChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .condition(isFullscreen) { weight(1f) },
                        )
                        if (!isFullscreen) {
                            PlayerDetailsCard(
                                state = state,
                                onAction = onAction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp, top = 24.dp, end = 24.dp),
                            )
                            SuggestedStories(
                                state = state,
                                onAction = onAction,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
            }
        }
        if (state.isGalleryLoading || state.galleryErrorMessage != null) {
            ParandeTopBar(
                isLoading = state.isGalleryLoading,
                style = ParandeTopBarStyle.Clear,
                actionOneIcon = R.drawable.ic_login_back,
                onActionOneClick = rememberParandeClickAfterPress({ onAction(PlayerContract.Action.BackClicked) }),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            )
        }
    }
}

@Preview(name = "پخش قصه در تبلت عمودی", showBackground = true, widthDp = 800, heightDp = 1280)
@Preview(name = "پخش قصه در تبلت افقی", showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
private fun PlayerScreenPreview(
    @PreviewParameter(PlayerPreviewProvider::class) scenario: PlayerPreviewScenario,
) {
    ProvideParandeTheme {
        PlayerScreen(
            state = scenario.state,
            onAction = {},
        )
    }
}
