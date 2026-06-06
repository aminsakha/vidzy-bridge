package ir.vidzy.tv.coreUi.util

import android.content.Context
import android.media.MediaPlayer
import ir.kidzy.logger.Logger
import ir.vidzy.app.tv.R

class MusicManager {
    private var clickMediaPlayer: MediaPlayer? = null
    private var backgroundMediaPlayer: MediaPlayer? = null

    var isMute: Boolean = false
        private set

    fun getMediaPlayer(): MediaPlayer? = backgroundMediaPlayer

    /**
     * Plays the sound with the given resource ID
     *
     * @param context a valid Context reference
     * @param soundResourceId the resource ID of the sound
     */
    @Synchronized
    fun play(context: Context, soundResourceId: Int, loop: Boolean) {
        stopMusic()

        backgroundMediaPlayer =
            MediaPlayer.create(context.applicationContext, soundResourceId)?.apply {
                isLooping = loop

                setOnCompletionListener {
                    try {
                        stopMusic()
                    } catch (e: Exception) {
                        Logger.e(e)
                    }
                }

                start()
            }

        isMute = false
    }

    fun stopMusic() {
        backgroundMediaPlayer?.let { mediaPlayer ->
            try {
                mediaPlayer.stop()
            } catch (e: Exception) {
                Logger.e(e)
            }

            mediaPlayer.release()
            backgroundMediaPlayer = null
            isMute = true
        }
    }

    fun pauseMusic() {
        try {
            backgroundMediaPlayer?.takeIf { it.isPlaying }?.pause()
        } catch (e: IllegalStateException) {
            Logger.e(e)
        }
    }

    fun resumeMusic() {
        backgroundMediaPlayer?.let { mediaPlayer ->
            if (!mediaPlayer.isPlaying && !isMute) {
                mediaPlayer.start()
            }
        }
    }

    fun muteMusic() {
        isMute = true

        backgroundMediaPlayer?.let { mediaPlayer ->
            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
            }
        }
    }

    fun unMuteMusic() {
        isMute = false

        backgroundMediaPlayer?.let { mediaPlayer ->
            if (!mediaPlayer.isPlaying) {
                mediaPlayer.start()
            }
        }
    }

    fun playClickSound(context: Context) {
        try {
            if (!backgroundMusicIsMute) {

                if (clickMediaPlayer == null) {
                    clickMediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.bloop)
                }

                clickMediaPlayer?.start()
            }
        } catch (e: IllegalStateException) {
            Logger.e(e)
        }
    }

    fun playSplashSound(context: Context) {
        try {
            backgroundMediaPlayer =
                MediaPlayer.create(context.applicationContext, R.raw.splash_audio)

            backgroundMediaPlayer?.start()
        } catch (e: IllegalStateException) {
            Logger.e(e)
        }
    }

    fun stopSplashSound() {
        backgroundMediaPlayer?.let { mediaPlayer ->
            mediaPlayer.stop()
            mediaPlayer.release()
            backgroundMediaPlayer = null
        }
    }

    fun initializeMediaPlayer(context: Context, soundResourceId: Int, loop: Boolean) {
        if (backgroundMediaPlayer == null) {
            backgroundMediaPlayer =
                MediaPlayer.create(context.applicationContext, soundResourceId)?.apply {
                    isLooping = loop
                }
        }
    }

    companion object {

        var backgroundMusicIsMute: Boolean = true

        @Volatile private var instance: MusicManager? = null

        fun getInstance(): MusicManager {
            return instance
                ?: synchronized(this) { instance ?: MusicManager().also { instance = it } }
        }
    }
}
