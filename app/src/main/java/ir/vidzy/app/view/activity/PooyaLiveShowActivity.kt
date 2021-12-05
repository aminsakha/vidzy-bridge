package ir.vidzy.app.view.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.util.Util
import ir.vidzy.app.R
import kotlinx.android.synthetic.main.activity_pooya_live_show_ativity.*

class PooyaLiveShowActivity : AppCompatActivity() {


    private var playWhenReady = true
    private var currentWindow = 0
    private var playbackPosition = 0L


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pooya_live_show_ativity)


    }

    public override fun onStart() {
        super.onStart()
        if (Util.SDK_INT >= 24) {
            initializePlayer()
        }
    }

    public override fun onResume() {
        super.onResume()
        hideSystemUi()
        if ((Util.SDK_INT < 24 || pooyaPlayer.player == null)) {
            initializePlayer()
        }
    }

    public override fun onPause() {
        super.onPause()
        if (Util.SDK_INT < 24) {
            releasePlayer()
        }
    }


    public override fun onStop() {
        super.onStop()
        if (Util.SDK_INT >= 24) {
            releasePlayer()
        }
    }

    private fun initializePlayer() {
        pooyaPlayer.player = SimpleExoPlayer.Builder(this)
            .build()
            .also { exoPlayer ->
                pooyaPlayer.player = exoPlayer
                val mediaItem = MediaItem.fromUri("https://sepehr.irib.ir/frame/t/pouya")
                exoPlayer.setMediaItem(mediaItem)
            }

        pooyaPlayer.player?.playWhenReady = playWhenReady
        pooyaPlayer.player?.seekTo(currentWindow, playbackPosition)
        pooyaPlayer.player?.prepare()

    }


    private fun releasePlayer() {
        pooyaPlayer.player?.run {
            playbackPosition = this.currentPosition
            currentWindow = this.currentWindowIndex
            playWhenReady = this.playWhenReady
            release()
        }
        pooyaPlayer.player = null
    }

    @SuppressLint("InlinedApi")
    private fun hideSystemUi() {
        pooyaPlayer.systemUiVisibility = (View.SYSTEM_UI_FLAG_LOW_PROFILE
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)
    }


}