package ir.vidzy.app.feature.movies

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.movies.single.MovieDetailsScreenRoot
import ir.vidzy.app.util.extension.sharePost
import ir.vidzy.app.view.activity.BaseActivity
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class SingleMoviesActivity : BaseActivity() {

    companion object {
        private const val EXTRA_VIDEO_ID = "video_extra_id"
        private const val EXTRA_EVENT_SOURCE_SCREEN = "event_source_screen_extra"

        fun showVideo(context: Context, videoId: Long, source: AppAnalyticsEvents.SourceScreens) {
            val intent = Intent(context, SingleMoviesActivity::class.java)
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
                            AppAnalyticsEvents.SourceScreens::class.java
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getSerializableExtra(EXTRA_EVENT_SOURCE_SCREEN) as? AppAnalyticsEvents.SourceScreens
                    }

                    MovieDetailsScreenRoot(
                        movieId = getLong(EXTRA_VIDEO_ID),
                        source = source ?: AppAnalyticsEvents.SourceScreens.DETAIL,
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