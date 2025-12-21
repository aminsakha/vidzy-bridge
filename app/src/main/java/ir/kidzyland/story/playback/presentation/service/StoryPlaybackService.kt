package ir.kidzyland.story.playback.presentation.service

import android.app.PendingIntent
import android.app.PendingIntent.FLAG_UPDATE_CURRENT
import android.app.PendingIntent.getActivity
import android.content.Intent
import android.os.Build
import androidx.core.app.TaskStackBuilder
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.story.playback.presentation.ui.StoryPlaybackActivity
import ir.kidzyland.story.view.activity.StoryDetailsActivity

@AndroidEntryPoint
class StoryPlaybackService : MediaPlaybackService() {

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

    companion object {
        private const val TAG = "StoryPlaybackService"

        private val immutableFlag =
            if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0

    }
}
