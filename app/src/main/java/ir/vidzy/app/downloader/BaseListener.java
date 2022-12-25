package ir.vidzy.app.downloader;

public interface BaseListener {
    default void onError(int code, String message) {
    }

    default void onLog(String logMessage) {
    }
}
