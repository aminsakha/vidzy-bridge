package ir.vidzy.app.downloader;

import android.app.Activity;
import android.net.Uri;

import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.upstream.DataSource;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.schedulers.Schedulers;
import retrofit2.HttpException;

public class ProgressiveSourceHelper  implements BaseCustomDataSource.DataSourceListener {
    private AppApi api;
    public String token;
    private EventListenerImp listener;
    private String serverAddress = null;
    private boolean showLog = false;
    public String progressiveLink;
    CompositeDisposable disposables;
    boolean isTimeOut = false;
    long currentTime;
    FileSetup currentFile = null;
    boolean isHash = false;
    public Activity activity;
    CustomProgressiveDataSource.Factory dataSourceFactory;

    public ProgressiveSourceHelper(String serverAddress, CompositeDisposable disposables, EventListenerImp listener, AppApi api, String token) {
        this.serverAddress = serverAddress;
        this.disposables = disposables;
        this.listener = listener;
        this.api = api;
        this.token = token;
    }

    public ProgressiveSourceHelper(String serverAddress, CompositeDisposable disposables, EventListenerImp listener, String token, Activity activity) {
        this.serverAddress = serverAddress;
        this.disposables = disposables;
        this.listener = listener;
        this.token = token;
        this.activity = activity;
    }

    public ProgressiveSourceHelper setHttpReadTimeOut(int httpReadTimeOut) {
        Constants.DEFAULT_HTTP_READ_TIMEOUT = httpReadTimeOut;
        return this;
    }

    public ProgressiveSourceHelper setApi(String serverAddress) {
        this.api = AppFactory.getApi(serverAddress);
        return this;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public void onTimeOut() {
        this.scheduleTimeOut();
    }

    public void onCancelTimeOut() {
        this.isTimeOut = false;
    }

    public void onContinueWithDelay() {
        this.ShowLog("Continue with delay");
    }

    private void scheduleTimeOut() {
        if (!this.isTimeOut) {
            this.isTimeOut = true;
            ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
            Runnable task = () -> {
                if (this.isTimeOut) {
                    this.ShowLog("timeOut");
                    this.errorHandle(408, "timeOut");
                }

            };
            executor.schedule(task, 60L, TimeUnit.SECONDS);
            executor.shutdown();
        }

    }

    public void activeLog() {
        this.showLog = true;
    }

    public void setToken(String token) {
        this.token = token;
        if (this.dataSourceFactory != null) {
            this.dataSourceFactory.getDataSource().setToken(token);
        }

    }

    public void updateTokenAndContinue(String token) {
        this.token = token;
        if (this.dataSourceFactory != null) {
            this.dataSourceFactory.getDataSource().setTokenAndContinue(token);
        }

    }

    public void cancelTimeOutAndContinue() {
        this.isTimeOut = false;
        this.dataSourceFactory.getDataSource().cancelTimeOut();
    }

    public void updateProgressiveLinkAndContinue(String progressiveLink) {
        this.progressiveLink = progressiveLink;
        this.dataSourceFactory.getDataSource().setProgressiveLink(progressiveLink);
    }

    public void updateProgressive(String progressiveLink) {
        this.progressiveLink = progressiveLink;
        this.dataSourceFactory.getDataSource().setProgressive(progressiveLink);
    }

    private void ShowLog(String message) {
        if (this.showLog) {
            this.listener.onLog(message);
        }

    }

    private void errorHandle(int errorCode, String ErrorMesssage) {
        switch(errorCode) {
            case 404:
                if (this.isHash) {
                    this.refreshProgressiveLinkAndContinue(this.currentFile);
                    return;
                }
            default:
                ErrorOutPut error = new ErrorOutPut(true, ErrorMesssage, (long)errorCode);
                this.listener.onError(error);
        }
    }

    public void prepareStreaming(FileSetup file) {
        this.ShowLog("stream helper start to stream file");
        this.prepareRestProgressiveStreming(file);
    }

    private void prepareRestProgressiveStreming(FileSetup file) {
        if (file.getProgressiveLink() != null) {
            this.currentFile = null;
            this.isHash = false;
            this.ShowLog("stream helper start to stream via progressiveLink directly" + file.getProgressiveLink());
            this.progressiveLink = file.getProgressiveLink();
            this.onFileReady(file.getSize());
        } else {
            this.currentFile = file;
            this.isHash = true;
            this.ShowLog("stream helper call register for hashfile -> " + file.getVideoAddress());
            this.disposables.add(this.api.getDashManifest(file.getUrl(this.serverAddress, this.token)).subscribeOn(Schedulers.io()).observeOn(Schedulers.io()).subscribe((response) -> {
                this.ShowLog("stream helper start to stream via progressiveLink after register" + response.getProgressiveLink());
                this.progressiveLink = response.getProgressiveLink();
                this.listener.onRegister(this.progressiveLink);
                this.onFileReady(response.getSize());
            }, (throwable) -> {
                this.ShowLog("stream helper error was happend in register error -> " + throwable.getMessage());
                if (throwable instanceof HttpException) {
                    HttpException exception = (HttpException)throwable;
                    switch(exception.code()) {
                        case 400:
                        case 500:
                        default:
                            break;
                        case 401:
                            this.errorHandle(401, throwable.getMessage());
                    }
                }

            }));
        }

    }

    private void refreshProgressiveLinkAndContinue(FileSetup file) {
        this.currentFile = file;
        this.disposables.add(this.api.getDashManifest(file.getUrl(this.serverAddress, this.token)).subscribeOn(Schedulers.io()).observeOn(Schedulers.io()).subscribe((response) -> {
            this.progressiveLink = response.getProgressiveLink();
            this.listener.onRegister(this.progressiveLink);
            this.dataSourceFactory.getDataSource().setProgressiveLink(this.progressiveLink);
        }, (throwable) -> {
            this.ShowLog("stream helper error was happend in register error -> " + throwable.getMessage());
            if (throwable instanceof HttpException) {
                HttpException exception = (HttpException)throwable;
                switch(exception.code()) {
                    case 400:
                    case 500:
                    default:
                        break;
                    case 401:
                        this.errorHandle(401, throwable.getMessage());
                }
            }

        }));
    }

    private void onFileReady(long fileSize) {
        this.ShowLog("stream helper file size recieved in " + (System.currentTimeMillis() - this.currentTime) + "ms and mediaSource prepared. file size -> " + fileSize);
        MediaSource mediaSource = this.buildMediaSource(fileSize);
        this.activity.runOnUiThread(() -> {
            this.listener.onMediaSourcePrepared(mediaSource);
        });
    }

    public void onError(int code, String message) {
        this.errorHandle(code, message);
    }

    public void onLog(String logMessage) {
        this.ShowLog(logMessage);
    }

    public CustomProgressiveDataSource.Factory buildDataSourceFactory(long fileSize) {
        return this.showLog ? new CustomProgressiveDataSource.Factory(this.token, this.progressiveLink, fileSize, this) : new CustomProgressiveDataSource.Factory(this.token, this.progressiveLink, fileSize, this);
    }

    private MediaSource buildMediaSource(long fileSize) {
        this.dataSourceFactory = this.buildDataSourceFactory(fileSize);
        MediaItem mediaItem = (new MediaItem.Builder()).setUri(Uri.EMPTY).build();
        return (new com.google.android.exoplayer2.source.ProgressiveMediaSource.Factory(this.dataSourceFactory, new DefaultExtractorsFactory())).createMediaSource(mediaItem);
    }

    public void release() {
        this.isHash = false;
        this.isTimeOut = false;
        this.activity = null;
        if (this.dataSourceFactory != null) {
            this.dataSourceFactory.getDataSource().clean();
        }

    }

    public static final class Factory  {
        String serverAddress;
        EventListenerImp listenerImp;
        public String token;
        public Activity activity;
        public int httpReadTimeOut = 10;

        public Factory(String serverAddress) {
            this.serverAddress = serverAddress;
        }

        public Factory(String serverAddress, Activity activity) {
            this.serverAddress = serverAddress;
            this.activity = activity;
        }

        public ProgressiveSourceHelper.Factory setActivity(Activity activity) {
            this.activity = activity;
            return this;
        }

        public void setHttpReadTimeOut(int httpReadTimeOut) {
            this.httpReadTimeOut = httpReadTimeOut;
        }

        public ProgressiveSourceHelper.Factory setListener(EventListenerImp listenerImp) {
            this.listenerImp = listenerImp;
            return this;
        }

        public ProgressiveSourceHelper.Factory setToken(String token) {
            this.token = token;
            return this;
        }

        public ProgressiveSourceHelper createProgressiveDataSource() {
            return (new ProgressiveSourceHelper(this.serverAddress, new CompositeDisposable(),
                    this.listenerImp, this.token, this.activity)).setHttpReadTimeOut(this.httpReadTimeOut).setApi(this.serverAddress);
        }
    }
}
