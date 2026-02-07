package ir.kidzyland.story.playback.ui.service

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.app.PendingIntent.getActivity
import android.content.Intent
import androidx.annotation.OptIn
import androidx.core.app.TaskStackBuilder
import androidx.media3.common.util.UnstableApi
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.playback.ui.activity.StoryPlaybackActivity
import ir.kidzyland.story.view.activity.StoryDetailsActivity

@OptIn(UnstableApi::class)
@AndroidEntryPoint
class StoryPlaybackService : MediaPlaybackService() {
    private val immutableFlag =
        PendingIntent.FLAG_IMMUTABLE

    override fun getSessionSingleTopActivity(): PendingIntent? {
        return getActivity(
            this,
            0,
            Intent(this, StoryPlaybackActivity::class.java),
            immutableFlag or FLAG_UPDATE_CURRENT
        )
    }

    override fun getBackStackedActivity(): PendingIntent? {
        return TaskStackBuilder.create(this).run {
            addNextIntent(Intent(this@StoryPlaybackService, StoryDetailsActivity::class.java))
            addNextIntent(Intent(this@StoryPlaybackService, StoryPlaybackActivity::class.java))
            getPendingIntent(0, immutableFlag or FLAG_UPDATE_CURRENT)
        }
    }
}
