package ir.kidzyland.story.util;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;

import ir.kidzyland.story.BuildConfig;
import ir.kidzyland.story.R;


/**
 * Plays music and one-off sound files while managing the resources efficiently
 */
public class MusicManager {

    private static MusicManager mInstance;
    private MediaPlayer mMediaPlayer;
    private MediaPlayer clickMediaPlayer;
    private MediaPlayer audioTitlePlayer;
    private MediaPlayer splashMediaPlayer;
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
        return mMediaPlayer;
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
        mMediaPlayer = MediaPlayer.create(context.getApplicationContext(), soundResourceId);
        mMediaPlayer.setLooping(loop);

        // if the instance could be created
        if (mMediaPlayer != null) {
            // set a listener that is called when playback has been finished
            mMediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {

                @Override
                public void onCompletion(final MediaPlayer mp) {
                    try {
                        stopMusic();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

            });
            // start playback
            mMediaPlayer.start();
            isMute = false;
        }
    }

    private String createStoryUrlFromHash(String storyHash) {
        return BuildConfig.STORY_BASE_URL + storyHash;
    }

    public void playStoryTitle(Context context, String storyTitleHash, boolean isDownloaded) {
        if (isDownloaded)
            playFromFile(context, storyTitleHash);
        else
            playFromUrl(storyTitleHash);
    }

    private void playFromUrl(String storyTitleHash) {

        String audioUrl = createStoryUrlFromHash(storyTitleHash);

        // initializing media player
        pauseMusic();
        if (audioTitlePlayer == null)
            audioTitlePlayer = new MediaPlayer();

        // below line is use to set the audio
        // stream type for our media player.
        audioTitlePlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

        // below line is use to set our
        // url to our media player.
        try {
            audioTitlePlayer.setDataSource(audioUrl);
            // below line is use to prepare
            // and start our media player.
            audioTitlePlayer.prepare();
            audioTitlePlayer.start();
            audioTitlePlayer.setOnCompletionListener(mediaPlayer -> resumeMusic());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playFromFile(Context context, String storyTitleHash) {
        stop();

        audioTitlePlayer = new MediaPlayer();
        try {
            audioTitlePlayer.setDataSource(context.getFilesDir() + "/" + storyTitleHash);
            audioTitlePlayer.prepare();
            audioTitlePlayer.setOnCompletionListener(mp -> stop());

            audioTitlePlayer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (audioTitlePlayer != null) {
            audioTitlePlayer.release();
            audioTitlePlayer = null;
        }
    }

    public void stopStoryTitleSound(Boolean allowBackgroundMusic) {
        // if there's an existing stream playing already
        if (audioTitlePlayer != null) {
            // stop the stream in case it's still playing
            try {
                audioTitlePlayer.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // release the resources
            audioTitlePlayer.release();
            // unset the reference
            audioTitlePlayer = null;
        }

        if (allowBackgroundMusic) {
            resumeMusic();
        }
    }

    public void stopMusic() {
        // if there's an existing stream playing already
        if (mMediaPlayer != null) {
            // stop the stream in case it's still playing
            try {
                mMediaPlayer.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // release the resources
            mMediaPlayer.release();
            // unset the reference
            mMediaPlayer = null;
            isMute = true;
        }
    }

    public void pauseMusic() {
        if (mMediaPlayer != null && mMediaPlayer.isPlaying()) {
            mMediaPlayer.pause();
        }
    }

    public void resumeMusic() {
        if (mMediaPlayer != null && !mMediaPlayer.isPlaying() && !isMute) {
            mMediaPlayer.start();
        }
    }

    public void muteMusic() {
        if (mMediaPlayer != null && mMediaPlayer.isPlaying()) {
            mMediaPlayer.pause();
            isMute = true;
        }
    }

    public void unMuteMusic() {
        if (mMediaPlayer != null && !mMediaPlayer.isPlaying()) {
            mMediaPlayer.start();
            isMute = false;
        }
    }

    public void playClickSound(final Context context) {
        try {
            // if there's an existing stream playing already
            if (clickMediaPlayer == null) {
                // create a new stream for the sound to play
                clickMediaPlayer = MediaPlayer.create(context.getApplicationContext(), R.raw.bloop);
            }
            clickMediaPlayer.start();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    public void playSplashSound(final Context context) {
        try {
            // if there's an existing stream playing already
            if (splashMediaPlayer == null) {
                // create a new stream for the sound to play
                splashMediaPlayer = MediaPlayer.create(context.getApplicationContext(), R.raw.splash_audio);
            }
            splashMediaPlayer.start();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    public void stopSplashSound() {
        // if there's an existing stream playing already
        if (splashMediaPlayer != null) {
            // stop the stream in case it's still playing
            try {
                splashMediaPlayer.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // release the resources
            splashMediaPlayer.release();
            // unset the reference
            splashMediaPlayer = null;
        }
    }
}