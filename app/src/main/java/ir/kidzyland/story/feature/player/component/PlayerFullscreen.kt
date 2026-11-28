package ir.kidzyland.story.feature.player.component

import android.content.pm.ActivityInfo
import android.os.Build
import android.view.accessibility.AccessibilityManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import coil3.compose.AsyncImage
import ir.kidzyland.core.ui.components.button.ParandeButtonColor
import ir.kidzyland.core.ui.components.button.ParandeButtonSize
import ir.kidzyland.core.ui.components.button.ParandeButtonStyle
import ir.kidzyland.core.ui.components.button.ParandeIconButton
import ir.kidzyland.core.ui.extensions.condition
import ir.kidzyland.core.ui.theme.ParandeTheme
import ir.kidzyland.core.ui.theme.ProvideParandeTheme
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.story.R
import ir.kidzyland.story.feature.player.PlayerContract
import ir.kidzyland.story.feature.player.model.PlayerDetailsUiModel
import ir.kidzyland.story.feature.player.model.PlayerSlideUiModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
@Suppress("DEPRECATION")
internal fun PlayerFullscreenWindow(fullscreen: Boolean) {
    val activity = LocalActivity.current ?: return
    if (fullscreen) {
        val legacyNavBarColor = ParandeTheme.colors.borderDefault.toArgb()
        // Edge-to-edge reapplies bar appearance on configuration changes, including rotation.
        LifecycleResumeEffect(activity, LocalConfiguration.current, legacyNavBarColor) {
            val window = activity.window
            val bars = WindowCompat.getInsetsController(window, window.decorView)
            val previousBehavior = bars.systemBarsBehavior
            val lightStatusBars = bars.isAppearanceLightStatusBars
            val lightNavigationBars = bars.isAppearanceLightNavigationBars
            val legacyNavigationBar = Build.VERSION.SDK_INT in Build.VERSION_CODES.O until Build.VERSION_CODES.Q
            val previousNavBarColor = if (legacyNavigationBar) window.navigationBarColor else null

            if (legacyNavigationBar) window.navigationBarColor = legacyNavBarColor
            bars.isAppearanceLightStatusBars = false
            bars.isAppearanceLightNavigationBars = false
            bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bars.hide(WindowInsetsCompat.Type.systemBars())

            onPauseOrDispose {
                bars.isAppearanceLightStatusBars = lightStatusBars
                bars.isAppearanceLightNavigationBars = lightNavigationBars
                bars.systemBarsBehavior = previousBehavior
                if (previousNavBarColor != null) window.navigationBarColor = previousNavBarColor
                bars.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val originalOrientation = remember(activity) { activity.requestedOrientation }
    val currentFullscreen by rememberUpdatedState(fullscreen)
    var portraitAfterFullscreen by remember(activity) { mutableStateOf(false) }
    LifecycleResumeEffect(activity, fullscreen) {
        if (fullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else if (portraitAfterFullscreen) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onPauseOrDispose {
            if (fullscreen && !currentFullscreen) {
                portraitAfterFullscreen = true
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            } else if (fullscreen || portraitAfterFullscreen) {
                activity.requestedOrientation = originalOrientation
            }
        }
    }
}

@Preview(name = "قصه در حالت تمام‌صفحه", widthDp = 760, heightDp = 360)
@Preview(name = "تمام‌صفحه در پنجره کوچک", widthDp = 600, heightDp = 300)
@Preview(name = "تمام‌صفحه عمودی", widthDp = 360, heightDp = 760)
@Preview(name = "تمام‌صفحه تبلت عمودی", widthDp = 800, heightDp = 1280)
@Preview(name = "تمام‌صفحه تبلت افقی", widthDp = 1280, heightDp = 800)
@Composable
private fun PlayerFullscreenPreview() {
    var fullscreen by remember { mutableStateOf(true) }
    ProvideParandeTheme {
        PlayerGallery(
            state = PlayerContract.State(
                isGalleryLoading = false,
                slides = List(3) { PlayerSlideUiModel(imageUrl = "", durationSeconds = null) },
                details = PlayerDetailsUiModel(
                    favoritePostId = 1L,
                    title = "قصه مردی که لب نداشت",
                ),
                positionMs = 80_000L,
                durationMs = 178_000L,
                isControllerConnected = true,
                canSeek = true,
            ),
            onBackClick = {},
            isFullscreen = fullscreen,
            onFullscreenChange = { fullscreen = it },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
internal fun PlayerFullscreen(
    enabled: Boolean,
    state: PlayerContract.State,
    onAction: (PlayerContract.Action) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    gallery: @Composable BoxScope.(controlsVisible: Boolean) -> Unit,
) {
    var controlsVisible by remember(enabled) { mutableStateOf(false) }
    var interacting by remember(enabled) { mutableStateOf(false) }
    var seekForward by remember(enabled) { mutableStateOf(false) }
    var seekFeedbackId by remember(enabled) { mutableIntStateOf(0) }
    val seekFeedbackAlpha = remember(enabled) { Animatable(0f) }
    val currentOnAction by rememberUpdatedState(onAction)
    LaunchedEffect(seekFeedbackId, enabled) {
        if (seekFeedbackId == 0) return@LaunchedEffect
        seekFeedbackAlpha.animateTo(1f, tween(100))
        delay(300.milliseconds)
        seekFeedbackAlpha.animateTo(0f, tween(250))
    }
    val seekInteraction = remember { MutableInteractionSource() }
    val seekFocused by seekInteraction.collectIsFocusedAsState()
    val keyboardSeeking =
        seekFocused && LocalInputModeManager.current.inputMode == InputMode.Keyboard
    var interactionVersion by remember(enabled) { mutableIntStateOf(0) }
    val context = LocalContext.current
    val accessibility = remember(context) { context.getSystemService<AccessibilityManager>() }
    var touchExploration by remember { mutableStateOf(accessibility?.isTouchExplorationEnabled == true) }
    val timeout = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = 3_000L,
        containsIcons = true,
        containsText = true,
        containsControls = true,
    ) ?: 3_000L
    val lifecycleOwner = LocalLifecycleOwner.current
    val controlsLabel = stringResource(R.string.player_toggle_controls)
    DisposableEffect(accessibility) {
        val listener =
            AccessibilityManager.TouchExplorationStateChangeListener { touchExploration = it }
        accessibility?.addTouchExplorationStateChangeListener(listener)
        onDispose { accessibility?.removeTouchExplorationStateChangeListener(listener) }
    }
    LaunchedEffect(
        enabled,
        controlsVisible,
        interacting,
        keyboardSeeking,
        interactionVersion,
        touchExploration,
        timeout,
        lifecycleOwner
    ) {
        if (enabled && controlsVisible && !interacting && !keyboardSeeking && !touchExploration) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                delay(timeout.milliseconds)
                controlsVisible = false
            }
        }
    }
    Box(
        modifier
            .condition(enabled) {
                semantics {
                    onClick(label = controlsLabel) {
                        controlsVisible = !controlsVisible
                        true
                    }
                }
            }
            .pointerInput(enabled) {
                if (enabled) awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    interacting = true
                    interactionVersion++
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                        } while (event.changes.any { it.pressed })
                    } finally {
                        interacting = false
                    }
                }
            }
            .pointerInput(enabled, state.canSeek) {
                if (enabled) detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = if (state.canSeek) { position ->
                        seekForward = position.x >= size.width / 2f
                        currentOnAction(PlayerContract.Action.SeekByClicked(if (seekForward) 10_000L else -10_000L))
                        seekFeedbackId++
                    } else null,
                )
            },
    ) {
        AnimatedVisibility(
            visible = enabled,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(240)),
            modifier = Modifier.matchParentSize(),
        ) {
            AsyncImage(
                model = state.slides.firstOrNull()?.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.tint(
                    Color.Black.copy(alpha = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 0.1f else 0.4f),
                    BlendMode.SrcOver,
                ),
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .blur(10.dp, BlurredEdgeTreatment.Unbounded),
            )
        }
        gallery(controlsVisible)
        if (enabled && seekFeedbackId > 0) {
            Box(
                Modifier
                    .align(if (seekForward) AbsoluteAlignment.CenterRight else AbsoluteAlignment.CenterLeft)
                    .fillMaxWidth(0.5f)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .size(144.dp)
                        .graphicsLayer {
                            alpha = seekFeedbackAlpha.value
                            scaleX = 0.9f + 0.1f * seekFeedbackAlpha.value
                            scaleY = scaleX
                        }
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    ParandeTheme.colors.brandPrimary.copy(alpha = 0.55f),
                                    ParandeTheme.colors.brandPrimary.copy(alpha = 0.15f),
                                    Color.Transparent,
                                )
                            )
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                ) {
                    Icon(
                        painter = painterResource(if (seekForward) R.drawable.ic_player_forward else R.drawable.ic_player_rewind),
                        contentDescription = null,
                        tint = ParandeTheme.colors.onBrandSecondary,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
        }
        if (enabled) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.6f),
                            106f / 360f to Color.Transparent,
                            259f / 360f to Color.Transparent,
                            332f / 360f to Color.Black.copy(alpha = 0.6f),
                            1f to Color.Black.copy(alpha = 0.6f),
                        )
                    )
            )
        }
        AnimatedVisibility(
            visible = enabled && controlsVisible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.matchParentSize(),
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = state.details?.title.orEmpty(),
                            modifier = Modifier.weight(1f),
                            style = ParandeTheme.typography.titleLarge,
                            color = ParandeTheme.colors.onBrandSecondary,
                            textAlign = TextAlign.Left,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val exitLabel = stringResource(R.string.player_exit_fullscreen)
                        ParandeIconButton(
                            icon = R.drawable.ic_player_exit_fullscreen,
                            onClick = onExit,
                            modifier = Modifier.semantics { contentDescription = exitLabel },
                            size = ParandeButtonSize.Small,
                            color = ParandeButtonColor.Secondary,
                            iconGlyphSize = 24.dp,
                        )
                    }
                    Column(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(662f / 760f)
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlayerSeekbar(
                                state = state,
                                onAction = onAction,
                                modifier = Modifier.weight(1f),
                                compact = true,
                                interactionSource = seekInteraction,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val downloadLabel = stringResource(
                                        if (state.downloadStatus == Status.Completed) R.string.downloads_title else R.string.player_download
                                    )
                                ParandeIconButton(
                                    icon = R.drawable.ic_player_download,
                                    onClick = { onAction(PlayerContract.Action.DownloadClicked) },
                                    loading = state.isDownloadStarting,
                                    color = if (state.downloadStatus == Status.Completed) ParandeButtonColor.Success else ParandeButtonColor.Primary,
                                    modifier = Modifier.semantics {
                                        contentDescription = downloadLabel
                                    },
                                    size = ParandeButtonSize.Tiny,
                                    style = ParandeButtonStyle.Outline,
                                    iconGlyphSize = 20.dp,
                                )
                                PlayerFavoriteButton(
                                    isFavorite = state.details?.isFavorite == true,
                                    onClick = { onAction(PlayerContract.Action.FavoriteClicked) },
                                    size = ParandeButtonSize.Tiny,
                                )
                            }
                        }
                        PlayerPlaybackButtons(state, onAction, compact = true)
                    }
                }
            }
        }
    }
}
