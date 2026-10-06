package ir.vidzy.app.feature.player

import android.app.PictureInPictureParams
import android.app.PictureInPictureUiState
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.deeplink.handleDeepLink
import ir.vidzy.app.util.removeSystemUi
import ir.vidzy.app.view.activity.BaseActivity
import ir.vidzy.app.view.widget.Toaster
import javax.inject.Inject

@AndroidEntryPoint
@OptIn(UnstableApi::class)
class PlayVideoActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO = "video_extra"
        private const val EXTRA_VIDEO_ID = "video_extra_id"
        private const val EXTRA_CHALLENGE_VIDEO_ID = "challenge_video_extra_id"
        private const val EXTRA_IS_OFFLINE_PLAYER_TYPE = "extra_is_offline_player_type"

        fun showVideo(context: Context, video: VideoUiModel) {
            context.startActivity(
                Intent(context, PlayVideoActivity::class.java).putExtra(EXTRA_VIDEO, video),
            )
        }

        fun showVideo(context: Context, videoId: Long) {
            val intent = Intent(context, PlayVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            context.startActivity(intent)
        }

        fun showChallengeVideo(context: Context, videoId: Long) {
            context.startActivity(
                Intent(context, PlayVideoActivity::class.java)
                    .putExtra(EXTRA_CHALLENGE_VIDEO_ID, videoId),
            )
        }

        fun showOfflineVideo(context: Context, video: VideoUiModel) {
            context.startActivity(
                Intent(context, PlayVideoActivity::class.java)
                    .putExtra(EXTRA_VIDEO, video)
                    .putExtra(EXTRA_IS_OFFLINE_PLAYER_TYPE, true),
            )
        }
    }

    private val viewModel: PlayVideoViewModel by viewModels()
    private var hidePlayerUiForPictureInPicture by mutableStateOf(false)
    private var shouldEnterPictureInPicture = false
    private val supportsPictureInPicture by lazy {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    @Inject lateinit var downloadCache: SimpleCache

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        handleIntentData(intent)

        setContent {
            ProvideVidzyTheme {
                PlayVideoScreenRoot(
                    viewModel = viewModel,
                    downloadCache = downloadCache,
                    isPictureInPictureUiHidden = hidePlayerUiForPictureInPicture,
                    onPictureInPictureParamsChanged = ::updatePictureInPictureParams,
                    onNavigateBack = ::finish,
                    onNavigateToSubscription = {
                        SubscriptionActivity.showSubscription(
                            this@PlayVideoActivity,
                            BuildConfig.PAYMENT_REDIRECT_URL,
                        )
                    },
                    onOpenAdLink = { link ->
                        handleDeepLink(link = link, source = SourceScreens.BANNER)
                    },
                    onShowMessage = { message ->
                        if (message.isNotBlank()) {
                            Toaster.error(
                                context = this@PlayVideoActivity,
                                message = message,
                                isFullScreen = false,
                            )
                        }
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
        MusicManager.getInstance().pauseMusic()
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !isInPictureInPictureMode &&
            hidePlayerUiForPictureInPicture
        ) {
            viewModel.onAction(PlayVideoContract.Action.HideControls)
            hidePlayerUiForPictureInPicture = false
        }
        viewModel.onAction(PlayVideoContract.Action.ScreenResumed)
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!prepareForPictureInPicture()) return

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
        }
    }

    override fun onPictureInPictureRequested(): Boolean {
        if (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S &&
            prepareForPictureInPicture()
        ) {
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
        }
        return true
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.onAction(PlayVideoContract.Action.HideControls)
        hidePlayerUiForPictureInPicture = isInPictureInPictureMode
    }

    override fun onPictureInPictureUiStateChanged(pipState: PictureInPictureUiState) {
        super.onPictureInPictureUiStateChanged(pipState)
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM &&
            pipState.isTransitioningToPip
        ) {
            viewModel.onAction(PlayVideoContract.Action.HideControls)
            hidePlayerUiForPictureInPicture = true
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { handleDeepLink(it.toString()) }
    }

    private fun updatePictureInPictureParams(
        isPlaying: Boolean,
        sourceRect: Rect,
        videoSize: VideoSize,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || !supportsPictureInPicture) return

        shouldEnterPictureInPicture = isPlaying
        val params =
            PictureInPictureParams.Builder().apply {
                if (isPlaying) {
                    if (!sourceRect.isEmpty) setSourceRectHint(sourceRect)
                    videoSize.toPictureInPictureAspectRatio()?.let(::setAspectRatio)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    setAutoEnterEnabled(isPlaying)
                    setSeamlessResizeEnabled(true)
                }
            }
        setPictureInPictureParams(params.build())
    }

    private fun prepareForPictureInPicture(): Boolean {
        if (!supportsPictureInPicture || !shouldEnterPictureInPicture) return false
        viewModel.onAction(PlayVideoContract.Action.HideControls)
        hidePlayerUiForPictureInPicture = true
        return true
    }

    @Suppress("DEPRECATION")
    private fun handleIntentData(sourceIntent: Intent?) {
        sourceIntent?.extras?.apply {
            when {
                containsKey(EXTRA_VIDEO) -> {
                    val video = getParcelable<VideoUiModel>(EXTRA_VIDEO) ?: return@apply
                    val isOffline = getBoolean(EXTRA_IS_OFFLINE_PLAYER_TYPE, false)
                    viewModel.onAction(
                        if (isOffline) {
                            PlayVideoContract.Action.InitializeOffline(video)
                        } else {
                            PlayVideoContract.Action.InitializeOnline(video)
                        }
                    )
                }

                containsKey(EXTRA_VIDEO_ID) ->
                    viewModel.onAction(
                        PlayVideoContract.Action.InitializeVideoId(
                            getLong(EXTRA_VIDEO_ID),
                        )
                    )

                containsKey(EXTRA_CHALLENGE_VIDEO_ID) ->
                    viewModel.onAction(
                        PlayVideoContract.Action.InitializeChallenge(
                            getLong(EXTRA_CHALLENGE_VIDEO_ID),
                        )
                    )
            }
        }

        sourceIntent?.data?.let { handleDeepLink(it.toString()) }
    }
}

private fun VideoSize.toPictureInPictureAspectRatio(): Rational? {
    if (width <= 0 || height <= 0) return null
    val aspectRatio = width.toDouble() / height
    if (aspectRatio !in MIN_PICTURE_IN_PICTURE_ASPECT_RATIO..MAX_PICTURE_IN_PICTURE_ASPECT_RATIO) {
        return null
    }
    return Rational(width, height)
}

private const val MAX_PICTURE_IN_PICTURE_ASPECT_RATIO = 2.39
private const val MIN_PICTURE_IN_PICTURE_ASPECT_RATIO = 1.0 / MAX_PICTURE_IN_PICTURE_ASPECT_RATIO
