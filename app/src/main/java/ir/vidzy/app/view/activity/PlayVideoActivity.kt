package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.feature.player.ui.PlayVideoContract
import ir.vidzy.app.feature.player.ui.PlayVideoScreenRoot
import ir.vidzy.app.feature.player.ui.PlayVideoViewModel
import ir.vidzy.app.feature.subscriptions.SubscriptionActivity
import ir.vidzy.app.model.VideoUiModel
import ir.vidzy.app.util.MusicManager
import ir.vidzy.app.util.deeplink.handleDeepLink
import ir.vidzy.app.util.removeSystemUi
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
            context.startActivity(
                Intent(context, PlayVideoActivity::class.java).putExtra(EXTRA_VIDEO_ID, videoId),
            )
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

    @Inject lateinit var downloadCache: SimpleCache

    private var isUsageTimerLocked by mutableStateOf(value = false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        handleIntentData(intent)
        observeUsageTimer()

        setContent {
            ProvideVidzyTheme {
                PlayVideoScreenRoot(
                    viewModel = viewModel,
                    downloadCache = downloadCache,
                    isUsageTimerLocked = isUsageTimerLocked,
                    onNavigateBack = ::finish,
                    onNavigateToSubscription = {
                        SubscriptionActivity.showSubscription(
                            this@PlayVideoActivity,
                            BuildConfig.PAYMENT_REDIRECT_URL,
                        )
                    },
                    onOpenAdLink = { link ->
                        handleDeepLink(link = link, dataUri = link.toUri())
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
                    onExitApp = ::finishAffinity,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        removeSystemUi(window)
        MusicManager.getInstance().pauseMusic()
        usageTimerViewModel.checkAppUsageTimer()
        viewModel.onAction(PlayVideoContract.Action.ScreenResumed)
    }

    override fun onStop() {
        usageTimerViewModel.stopCheckingAppUsageTimer()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { handleDeepLink(it.toString(), it) }
    }

    private fun observeUsageTimer() {
        usageTimerViewModel.usageTimerIsFinished.observe(this) { isFinished ->
            isUsageTimerLocked = isFinished == true
        }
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
                        PlayVideoContract.Action.InitializeVideoId(getLong(EXTRA_VIDEO_ID))
                    )

                containsKey(EXTRA_CHALLENGE_VIDEO_ID) ->
                    viewModel.onAction(
                        PlayVideoContract.Action.InitializeChallenge(
                            getLong(EXTRA_CHALLENGE_VIDEO_ID)
                        )
                    )
            }
        }

        sourceIntent?.data?.let { handleDeepLink(it.toString(), it) }
    }
}
