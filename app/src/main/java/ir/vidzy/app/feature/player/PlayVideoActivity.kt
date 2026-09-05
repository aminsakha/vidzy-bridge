package ir.vidzy.app.feature.player

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.runtime.*
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.SimpleCache
import dagger.hilt.android.AndroidEntryPoint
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

    private var resumeEventKey by mutableLongStateOf(0L)

    @Inject lateinit var downloadCache: SimpleCache

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val initialAction = parseIntentData(intent)

        setContent {
            ProvideVidzyTheme {
                PlayVideoScreenRoot(
                    initialAction = initialAction,
                    resumeEventKey = resumeEventKey,
                    downloadCache = downloadCache,
                    onNavigateBack = ::finish,
                    onNavigateToSubscription = {
                        SubscriptionActivity.showSubscription(
                            this@PlayVideoActivity,
                            BuildConfig.PAYMENT_REDIRECT_URL,
                        )
                    },
                    onOpenAdLink = { link ->
                        handleDeepLink(link = link)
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
        resumeEventKey++
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.let { handleDeepLink(it.toString()) }
    }

    @Suppress("DEPRECATION")
    private fun parseIntentData(sourceIntent: Intent?): PlayVideoContract.Action? {
        val action =
            sourceIntent?.extras?.let { extras ->
                when {
                    extras.containsKey(EXTRA_VIDEO) -> {
                        extras.getParcelable<VideoUiModel>(EXTRA_VIDEO)?.let { video ->
                            if (extras.getBoolean(EXTRA_IS_OFFLINE_PLAYER_TYPE, false)) {
                                PlayVideoContract.Action.InitializeOffline(video)
                            } else {
                                PlayVideoContract.Action.InitializeOnline(video)
                            }
                        }
                    }

                    extras.containsKey(EXTRA_VIDEO_ID) ->
                        PlayVideoContract.Action.InitializeVideoId(
                            extras.getLong(EXTRA_VIDEO_ID),
                        )

                    extras.containsKey(EXTRA_CHALLENGE_VIDEO_ID) ->
                        PlayVideoContract.Action.InitializeChallenge(
                            extras.getLong(EXTRA_CHALLENGE_VIDEO_ID),
                        )

                    else -> null
                }
            }

        sourceIntent?.data?.let { handleDeepLink(it.toString()) }
        return action
    }
}
