package ir.vidzy.app.view.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents.SourceScreens
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.movies.single.MovieDetailsScreenRoot
import ir.vidzy.app.util.extension.sharePost
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class SingleVideoActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO_ID = "video_extra_id"
        private const val EXTRA_EVENT_SOURCE_SCREEN = "event_source_screen_extra"

        fun showVideo(context: Context, videoId: Long, source: SourceScreens) {
            val intent = Intent(context, SingleVideoActivity::class.java)
            intent.putExtra(EXTRA_VIDEO_ID, videoId)
            intent.putExtra(EXTRA_EVENT_SOURCE_SCREEN, source)
            context.startActivity(intent)
        }
    }

    private val intentFlow = MutableStateFlow<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intentFlow.value = intent
        setContent {
            ProvideVidzyTheme {
                intent?.extras?.apply {
                    val source = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getSerializableExtra(
                            EXTRA_EVENT_SOURCE_SCREEN,
                            SourceScreens::class.java
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(EXTRA_EVENT_SOURCE_SCREEN) as? SourceScreens
                    }

                    MovieDetailsScreenRoot(
                        movieId = getLong(EXTRA_VIDEO_ID),
                        source = source ?: SourceScreens.DETAIL,
                        intent = intentFlow,
                        onShareClick = { title, entityId ->
                            sharePost(
                                getString(
                                    R.string.video_share_description,
                                    title
                                ) +
                                        "\r\n" +
                                        shareUrl(entityId)
                            )
                        },
                        onNavigateBack = { finish() }
                    )
                }
            }
        }
    }

    private fun shareUrl(entityId: Long) =
        "https://kidzy.land/deeplink?schema=vidzy&forceOpenApp=true&market=https://kidzy.land/vidzy" +
                BuildConfig.OPEN_VIDEO_DEEP_LINK + entityId
}
