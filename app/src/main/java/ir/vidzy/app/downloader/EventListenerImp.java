package ir.vidzy.app.downloader;

import com.google.android.exoplayer2.source.MediaSource;

public interface EventListenerImp {
    default void onMediaSourcePrepared(MediaSource mediaSource) {
    }

    default void onError(ErrorOutPut error) {
    }

    default void onLog(String logMessage) {

    }

    default void onRegister(String progressiveLink) {
    }
}
