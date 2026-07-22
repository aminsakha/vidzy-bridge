package ir.vidzy.app.feature.serial

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.events.AppAnalyticsEvents
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.BuildConfig
import ir.vidzy.app.R
import ir.vidzy.app.feature.serial.common.SerialDestination
import ir.vidzy.app.feature.serial.seasonlist.SeasonListScreenRoot
import ir.vidzy.app.feature.serial.serialsingle.SingleSerialScreenRoot
import ir.vidzy.app.util.extension.sharePost
import ir.vidzy.app.view.activity.BaseActivity
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class SerialActivity : BaseActivity() {

    companion object {
        private const val EXTRA_SERIAL_ID = "serial_id_extra"
        private const val EXTRA_EVENT_SOURCE_SCREEN = "event_source_screen_extra"
        fun showSerial(context: Context, serialId: Long, source: AppAnalyticsEvents.SourceScreens) {
            val intent = Intent(context, SerialActivity::class.java)
            intent.putExtra(EXTRA_SERIAL_ID, serialId)
            intent.putExtra(EXTRA_EVENT_SOURCE_SCREEN, source)
            context.startActivity(intent)
        }
    }

    private val intentFlow = MutableStateFlow<Intent?>(null)
    private var destination by mutableStateOf<SerialDestination>(SerialDestination.SeasonList)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        intentFlow.value = intent
        setContent {
            ProvideVidzyTheme {
                intent.extras?.let {
                    AnimatedContent(
                        targetState = destination,
                        label = "SerialNav"
                    ) { currentDestination ->
                        when (currentDestination) {
                            is SerialDestination.SeasonList -> {
                                SeasonListScreenRoot(
                                    serialId = it.getLong(EXTRA_SERIAL_ID),
                                    onNavigateToSingleSerial = { entityId, seasonId ->
                                        destination =
                                            SerialDestination.SingleSerial(entityId, seasonId)
                                    },
                                    onNavigateBack = { finish() }
                                )
                            }

                            is SerialDestination.SingleSerial -> {
                                val source =
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        intent.getSerializableExtra(
                                            EXTRA_EVENT_SOURCE_SCREEN,
                                            AppAnalyticsEvents.SourceScreens::class.java
                                        )
                                    } else {
                                        @Suppress("DEPRECATION")
                                        intent.getSerializableExtra(EXTRA_EVENT_SOURCE_SCREEN) as? AppAnalyticsEvents.SourceScreens
                                    }
                                SingleSerialScreenRoot(
                                    serialId = currentDestination.entityId,
                                    seasonId = currentDestination.seasonId,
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
                                    onNavigateBack = { destination = SerialDestination.SeasonList }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun shareUrl(entityId: Long) =
        "https://kidzy.land/deeplink?schema=vidzy&forceOpenApp=true&market=https://kidzy.land/vidzy" +
                BuildConfig.OPEN_VIDEO_DEEP_LINK + entityId
}