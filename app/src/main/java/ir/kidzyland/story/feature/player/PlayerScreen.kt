package ir.kidzyland.story.feature.player

import android.os.Bundle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import ir.kidzyland.core.ui.common.UiText
import ir.kidzyland.core.ui.components.button.rememberParandeClickAfterPress
import ir.kidzyland.core.ui.components.dialog.ParandeLoginRequiredDialog
import ir.kidzyland.core.ui.components.error.ParandeFullScreenError
import ir.kidzyland.core.ui.components.toast.LocalParandeToastHost
import ir.kidzyland.core.ui.components.toast.ParandeTopToastType
import ir.kidzyland.core.ui.components.topbar.ParandeTopBar
import ir.kidzyland.core.ui.components.topbar.ParandeTopBarStyle
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.mvi.CollectSideEffect
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.categorystories.component.CategoryStoriesLoading
import ir.kidzyland.story.feature.player.component.PlayerDetailsCard
import ir.kidzyland.story.feature.player.component.PlayerFullscreenWindow
import ir.kidzyland.story.feature.player.component.PlayerGallery
import ir.kidzyland.story.feature.player.component.PlayerRatingDialog
import ir.kidzyland.story.feature.player.component.SuggestedStories
import ir.kidzyland.story.feature.player.component.isCurrentStory
import ir.kidzyland.story.feature.player.component.rememberPlayerController
import ir.kidzyland.story.feature.player.component.shareStory
import ir.kidzyland.story.feature.player.model.PlayerDetailsUiModel
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import ir.kidzyland.story.feature.player.model.SuggestedStoryUiModel
import ir.kidzyland.story.playback.ui.service.StoryPlaybackService

@Composable
fun PlayerScreenRoot(
    storyId: Long,
    onNavigateBack: () -> Unit,
    onNavigateToStory: (Long) -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayerViewModel = hiltViewModel<PlayerViewModel, PlayerViewModel.Factory>(
        creationCallback = { factory -> factory.create(storyId) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    PlayerFullscreenWindow(isFullscreen)
    BackHandler(enabled = isFullscreen) { isFullscreen = false }
    val context = LocalContext.current
    val toastHost = LocalParandeToastHost.current
    val controller = rememberPlayerController(
        storyId = storyId,
        slides = state.slides,
        onAction = viewModel::onAction,
    )
    val currentController by rememberUpdatedState(controller)
    val currentDetails by rememberUpdatedState(state.details)
    CollectSideEffect(viewModel.sideEffect, minActiveState = Lifecycle.State.RESUMED) { effect ->
        val player = currentController
        when (effect) {
            PlayerContract.Effect.NavigateBack -> onNavigateBack()
            PlayerContract.Effect.NavigateToLogin -> onNavigateToLogin()
            is PlayerContract.Effect.NavigateToStory -> onNavigateToStory(effect.storyId)
            is PlayerContract.Effect.ShowMessage -> toastHost.show(
                effect.message,
                type = if (effect.isError) ParandeTopToastType.Error else ParandeTopToastType.Success,
            )
            is PlayerContract.Effect.ShareStory -> shareStory(context, effect.storyId, effect.message)
            is PlayerContract.Effect.Play -> if (player != null) {
                val currentStory = player.isCurrentStory(storyId)
                if (!currentStory) {
                    val url = effect.url ?: return@CollectSideEffect
                    val details = currentDetails
                    player.setMediaItem(
                        MediaItem.Builder()
                            .setMediaId(storyId.toString())
                            .setUri(url)
                            .setMimeType(MimeTypes.APPLICATION_M3U8)
                            .setMediaMetadata(
                                MediaMetadata.Builder()
                                    .setTitle(details?.title)
                                    .setArtist(details?.author)
                                    .setAlbumTitle(details?.collectionName)
                                    .setDescription(details?.description)
                                    .setArtworkUri(details?.artworkUrl?.toUri())
                                    .setExtras(Bundle().apply { putLong(StoryPlaybackService.STORY_ID_EXTRA, storyId) })
                                    .build(),
                            )
                            .build(),
                        0L,
                    )
                    player.prepare()
                } else {
                    if (player.playerError != null || player.playbackState == Player.STATE_IDLE) player.prepare()
                    if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
                }
                player.play()
            }
            PlayerContract.Effect.Pause -> if (player?.isCurrentStory(storyId) == true) player.pause()
            is PlayerContract.Effect.SeekTo -> if (player?.isCurrentStory(storyId) == true && player.duration > 0L) {
                player.seekTo(effect.positionMs.coerceIn(0L, player.duration))
            }
            is PlayerContract.Effect.SeekBy -> if (player?.isCurrentStory(storyId) == true && player.duration > 0L) {
                player.seekTo((player.currentPosition + effect.offsetMs).coerceIn(0L, player.duration))
            }
        }
    }
    PlayerScreen(
        state = state,
        isFullscreen = isFullscreen,
        onFullscreenChange = { isFullscreen = it },
        onAction = { action ->
            viewModel.onAction(
                if (action is PlayerContract.Action.PlayClicked) {
                    action.copy(isCurrentStory = controller?.isCurrentStory(storyId) == true)
                } else action,
            )
        },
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
        modifier = modifier.fillMaxSize().background(ParandeTheme.colors.surfaceBackground)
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
                isLoading -> CategoryStoriesLoading()
                hasError ->
                    Box(Modifier.fillMaxSize().statusBarsPadding()) {
                        ParandeFullScreenError(
                            onRetryClick = { onAction(PlayerContract.Action.RetryClicked) },
                            description =
                                state.galleryErrorMessage
                                    ?: UiText.StringResource(
                                        ir.kidzyland.core.ui.R.string.full_screen_error_description
                                    ),
                        )
                        ParandeTopBar(
                            style = ParandeTopBarStyle.Clear,
                            actionOneIcon = R.drawable.ic_login_back,
                            onActionOneClick = rememberParandeClickAfterPress({ onAction(PlayerContract.Action.BackClicked) }),
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                        )
                    }
                else ->
                    Column(
                        modifier = Modifier.fillMaxSize().condition(!isFullscreen) { verticalScroll(scrollState) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PlayerGallery(
                            state = state,
                            onBackClick = { onAction(PlayerContract.Action.BackClicked) },
                            onAction = onAction,
                            isFullscreen = isFullscreen,
                            onFullscreenChange = onFullscreenChange,
                            modifier = Modifier.fillMaxWidth().condition(isFullscreen) { weight(1f) },
                        )
                        if (!isFullscreen) {
                            PlayerDetailsCard(
                                state = state,
                                onAction = onAction,
                                modifier = Modifier.fillMaxWidth()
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
    }
}

@Preview(name = "بارگذاری تصاویر قصه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PlayerLoadingPreview() {
    ProvideParandeTheme {
        PlayerScreen(state = PlayerContract.State(), onAction = {})
    }
}

@Preview(name = "تصاویر و قصه‌های پیشنهادی", showBackground = true, widthDp = 360, heightDp = 760)
@Preview(name = "قصه‌های پیشنهادی در گوشی عریض", showBackground = true, widthDp = 448, heightDp = 920)
@Composable
private fun PlayerContentPreview() {
    ProvideParandeTheme {
        PlayerScreen(
            state = PlayerContract.State(
                isGalleryLoading = false,
                slides = listOf(PlayerSlideUiModel(imageUrl = "", durationSeconds = null)),
                details = PlayerDetailsUiModel(
                    favoritePostId = 1L,
                    title = "قصه مردی که لب نداشت",
                    episode = "قسمت ۱۲",
                    duration = "۲۳:۰۷ دقیقه",
                    description = "روباه نارنجی و دوستانش در جنگلی نزدیک برکه زندگی می‌کنند. این جنگل ماجراهای زیادی دارد.",
                    rating = 3.1f,
                    ratingCount = 45,
                    isFavorite = false,
                    artworkUrl = null,
                ),
                positionMs = 80_000L,
                durationMs = 320_000L,
                isControllerConnected = true,
                canSeek = true,
                suggestedStories = List(5) { index ->
                    SuggestedStoryUiModel(
                        entityId = index.toLong(),
                        title = "قصه مردی که لب نداشت",
                        episode = "قسمت ۱۲",
                        imageUrl = null,
                    )
                },
            ),
            onAction = {},
        )
    }
}

@Preview(name = "خطای تصاویر قصه", showBackground = true, widthDp = 360, heightDp = 760)
@Composable
private fun PlayerErrorPreview() {
    ProvideParandeTheme {
        PlayerScreen(
            state = PlayerContract.State(
                isGalleryLoading = false,
                galleryErrorMessage = UiText.StringResource(R.string.player_gallery_error),
            ),
            onAction = {},
        )
    }
}
