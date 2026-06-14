package ir.vidzy.app.util;

import android.content.Context;
import android.media.MediaPlayer;

import org.jetbrains.annotations.NotNull;


import ir.vidzy.data.util.Logger;
import ir.vidzy.app.R;

/**
 * Plays music and one-off sound files while managing the resources efficiently
 */
public class MusicManager {

    public static Boolean backgroundMusicIsMute = true;

    private static MusicManager mInstance;
    private MediaPlayer clickMediaPlayer;
    private MediaPlayer backgroundMediaPlayer;
    private boolean isMute = false;

    private MusicManager() {
    }

    /**
     * Returns the single instance of this class
     *
     * @return the instance
     */
    public static MusicManager getInstance() {
        if (mInstance == null) {
            mInstance = new MusicManager();
        }

        return mInstance;
    }

    public boolean isMute() {
        return isMute;
    }

    public MediaPlayer getMediaPlayer() {
        return backgroundMediaPlayer;
    }

    /**
     * Plays the sound with the given resource ID
     *
     * @param context         a valid `Context` reference
     * @param soundResourceId the resource ID of the sound (e.g. `R.raw.my_sound`)
     */
    public synchronized void play(final Context context, final int soundResourceId, boolean loop) {
        stopMusic();

        // create a new stream for the sound to play
        backgroundMediaPlayer = MediaPlayer.create(context.getApplicationContext(), soundResourceId);
        backgroundMediaPlayer.setLooping(loop);

        // if the instance could be created
        if (backgroundMediaPlayer != null) {
            // set a listener that is called when playback has been finished
            backgroundMediaPlayer.setOnCompletionListener(mp -> {
                try {
                    stopMusic();
                } catch (Exception e) {
                    Logger.INSTANCE.e(e);
                }
            });
            // start playback
            backgroundMediaPlayer.start();
            isMute = false;
        }
    }

    public void stopMusic() {
        // if there's an existing stream playing already
        if (backgroundMediaPlayer != null) {
            // stop the stream in case it's still playing
            try {
                backgroundMediaPlayer.stop();
            } catch (Exception e) {
                Logger.INSTANCE.e(e);
            }

            // release the resources
            backgroundMediaPlayer.release();
            // unset the reference
            backgroundMediaPlayer = null;
            isMute = true;
        }
    }

    public void pauseMusic() {
        if (backgroundMediaPlayer != null && backgroundMediaPlayer.isPlaying()) {
            try {
                backgroundMediaPlayer.pause();
            } catch (IllegalStateException e) {
                Logger.INSTANCE.e(e);
            }
        }
    }

    public void resumeMusic() {
        if (backgroundMediaPlayer != null && !backgroundMediaPlayer.isPlaying() && !isMute) {
            backgroundMediaPlayer.start();
        }
    }

    public void muteMusic() {
        isMute = true;
        if (backgroundMediaPlayer != null && backgroundMediaPlayer.isPlaying()) {
            backgroundMediaPlayer.pause();
        }
    }

    public void unMuteMusic() {
        isMute = false;
        if (backgroundMediaPlayer != null && !backgroundMediaPlayer.isPlaying()) {
            backgroundMediaPlayer.start();
        }
    }

    public void playClickSound(final Context context) {
        try {
            if (!backgroundMusicIsMute) {
                // if there's an existing stream playing already
                if (clickMediaPlayer == null) {
                    // create a new stream for the sound to play
                    clickMediaPlayer = MediaPlayer.create(context.getApplicationContext(), R.raw.bloop);
                }
                clickMediaPlayer.start();
            }
        } catch (IllegalStateException e) {
            Logger.INSTANCE.e(e);
        }
    }

    public void playSplashSound(final Context context) {
        try {
            // if there's an existing stream playing already
            // create a new stream for the sound to play
            backgroundMediaPlayer = MediaPlayer.create(context.getApplicationContext(), R.raw.splash_audio);
            backgroundMediaPlayer.start();
        } catch (IllegalStateException e) {
            Logger.INSTANCE.e(e);
        }
    }

    public void stopSplashSound() {
        if (backgroundMediaPlayer != null) {
            backgroundMediaPlayer.stop();
            backgroundMediaPlayer = null;
        }
    }

    public void initializeMediaPlayer(@NotNull Context context, int soundResourceId, boolean loop) {
        if (backgroundMediaPlayer == null) {
            backgroundMediaPlayer = MediaPlayer.create(context.getApplicationContext(), soundResourceId);
            backgroundMediaPlayer.setLooping(loop);
        }
    }
}