package ir.vidzy.app.feature.videoslist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import ir.kidzyland.core.ui.theme.ProvideVidzyTheme
import ir.vidzy.app.feature.videoslist.model.VideoListType
import ir.vidzy.app.feature.videoslist.model.toVideoListType
import ir.vidzy.app.view.activity.BaseActivity

@AndroidEntryPoint
class VideoListActivity : BaseActivity() {

    companion object {
        private const val ACTIVITY_TYPE = "activity_type"
        private const val EXTRA_SEASON_ID = "serial_id_extra"
        private const val SEASON_TITLE = "title_extra"
        private const val CHARACTER_NAME = "character_name"
        private const val EXTRA_TAGS = "extra_tags"

        fun showCharacterVideosActivity(context: Context, characterName: String) {
            val intent = Intent(context, VideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, VideoListType.CHARACTER.value)
            intent.putExtra(CHARACTER_NAME, characterName)
            context.startActivity(intent)
        }

        fun showSeasonActivity(context: Context, seasonId: Long, title: String) {
            val intent = Intent(context, VideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, VideoListType.SEASON.value)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            intent.putExtra(SEASON_TITLE, title)
            context.startActivity(intent)
        }

        fun showSeasonActivity(context: Context, seasonId: Long) {
            val intent = Intent(context, VideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, VideoListType.SEASON.value)
            intent.putExtra(EXTRA_SEASON_ID, seasonId)
            context.startActivity(intent)
        }

        fun showTagDataActivity(context: Context, tags: List<String>) {
            val intent = Intent(context, VideoListActivity::class.java)
            intent.putExtra(ACTIVITY_TYPE, VideoListType.TGA.value)
            intent.putStringArrayListExtra(EXTRA_TAGS, ArrayList(tags))
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideVidzyTheme {
                intent.apply {
                    getStringExtra(ACTIVITY_TYPE)?.let { type ->
                        VideoListScreenRoot(
                            type = type.toVideoListType(),
                            name = getStringExtra(SEASON_TITLE) ?: getStringExtra(CHARACTER_NAME),
                            id = getLongExtra(EXTRA_SEASON_ID, 0),
                            tags = getStringArrayListExtra(EXTRA_TAGS),
                            onNavigateBack = { finish() }
                        )
                    }
                }
            }
        }
    }
}