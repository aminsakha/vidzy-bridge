package ir.vidzy.app.downloader;

import android.util.Log;

import com.google.android.exoplayer2.upstream.DataSource;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;
import retrofit2.HttpException;


public class CustomProgressiveDataSource extends BaseCustomDataSource {
    private AppApi api;
    String token;
    String progressiveLink;
    boolean timeOutScheduled = false;
    volatile boolean wait = false;
    PublishSubject<byte[]> tempSubject = null;
    long tempOffset = -1;
    long tempLength = -1;
    PublishSubject<byte[]> subject;
    Disposable activeDisposable;
    ScheduledExecutorService executor;

    public static final class Factory implements DataSource.Factory {
        String token;
        String progressiveLink;
        long fileSize;
        CustomProgressiveDataSource dataSource;
        DataSourceListener listener;

        public Factory(
                String token,
                String progressiveLink,
                long fileSize,
                DataSourceListener listener
        ) {
            this.token = token;
            this.progressiveLink = progressiveLink;
            this.fileSize = fileSize;
            this.listener = listener;

            AppApi api = AppFactory.getApi("http://offline-stream.pod.ir:80/");
            dataSource = new CustomProgressiveDataSource(fileSize, api, token, progressiveLink, listener);
        }

        public CustomProgressiveDataSource getDataSource() {
            return dataSource;
        }

        @Override
        public DataSource createDataSource() {
//            AppApi api = AppFactory.getApi("serverAddress");
            AppApi api = AppFactory.getApi("http://offline-stream.pod.ir:80/");
            dataSource = new CustomProgressiveDataSource(
                    fileSize,
                    api,
                    token,
                    progressiveLink,
                    listener);
            return dataSource;
        }
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setTokenAndContinue(String token) {
        this.token = token;
        continueToPlay();
    }

    public void setProgressiveLink(String progressiveLink) {
        this.progressiveLink = progressiveLink;
        continueToPlay();
    }

    public void setProgressive(String progressiveLink) {
        this.progressiveLink = progressiveLink;
    }

    public void cancelTimeOut() {
        timeOutScheduled = false;
    }

    public CustomProgressiveDataSource(long fileSize, AppApi api, String token, String progressiveLink, DataSourceListener listener) {
        super(fileSize, listener);
        this.api = api;
        this.token = token;
        this.progressiveLink = progressiveLink;
        subject = PublishSubject.create();
    }

    public void continueToPlay() {
        if (tempOffset != -1 && tempSubject != null && isPlaying)
            sendRequestForNewChunk(tempOffset, tempLength, tempSubject);
    }


    @Override
    public void updateBuffer(long offset, long length) {
        if (length > Constants.DefaultLengthValue) {
            getDataInMultiParts(offset, length);
        } else {
            wait = true;
            if ((offset + length) > fileSize)
                length = fileSize - offset;
            int total = (int) (offset + length);

            if (fileSize - total < 500) {
                length = fileSize - offset;
                endBuffer = fileSize;
            } else {
                endBuffer = (offset + length) - 1;
            }

            long finalLength = length;
            sendRequestForNewChunk(offset, finalLength, subject);

            activeDisposable = subject.subscribe(s -> {
                if (showLog)
                    listener.onLog("stream provider buffer manager response received from api for new chunk request range  : " + offset + "-" + finalLength + "response length : " + s.length);

                if (fileSize - total < 500) {
                    endBuffer = fileSize;
                } else {
                    endBuffer = (offset + finalLength) - 1;
                }
                startBuffer = offset;
                mainBuffer = s;
                wait = false;
            });

            while (wait && isPlaying) {
            }

            listener.onLog("activeDisposable is disposed ");
            activeDisposable.dispose();
        }
    }

    public void sendRequestForNewChunk(long offset, long length, PublishSubject<byte[]> subject) {
        if (showLog)
            listener.onLog("sendRequestForNewChunk   ,  chunk range -->" + offset + "-" + length);
        api.progressive(progressiveLink, offset + "-" + length, token)
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.io())
                .subscribe(response -> {
                            if (!isPlaying) return;
                            if (timeOutScheduled) {
                                timeOutScheduled = false;
                                listener.onCancelTimeOut();
                            }

                            if (response.contentLength() > 0 && response.contentLength() != 1040) {
                                String res = response.string();
                                tempSubject = subject;
                                tempOffset = offset;
                                tempLength = length;
                                listener.onError(Constants.ERROR_CODE_UNAUTHORIZED, Constants.ERROR_UNAUTHORIZED);
                            } else {
                                subject.onNext(response.bytes());
                                tempLength = -1;
                                tempOffset = -1;
                            }

                        },
                        throwable -> {
                            if (!isPlaying) return;
                            tempSubject = subject;
                            tempOffset = offset;
                            tempLength = length;


                            if (throwable instanceof HttpException) {
                                Log.d("javad", throwable.getMessage());
                                HttpException exception = (HttpException) throwable;
                                switch (exception.code()) {
                                    case 401:
                                        listener.onError(Constants.ERROR_CODE_UNAUTHORIZED, Constants.ERROR_UNAUTHORIZED);
                                        break;
                                    case 404:
                                        listener.onError(Constants.ERROR_CODE_NOT_FOUND, Constants.ERROR_NOT_FOUND_LINK);
                                        break;
                                    case 410:
                                        listener.onError(Constants.ERROR_CODE_NOTING_FETCH, Constants.ERROR_NOTING_FETCH);
                                        checkTimeOutAndRetry();
                                        break;
                                    default:
                                        if (exception.code() == 500 && !rangeNotExistInBuffer(offset, length)) {
                                            return;
                                        }
                                        Log.d("javad", "throwable is :   " + throwable.getMessage());
                                        checkTimeOutAndRetry();

                                        break;
                                }
                            } else {
                                checkTimeOutAndRetry();
                            }
                        });
    }

    private void checkTimeOutAndRetry() {
        continuePlayWithDelay();
        if (!timeOutScheduled) {
            timeOutScheduled = true;
            listener.onTimeOut();
        }
    }

    private void continuePlayWithDelay() {
        listener.onContinueWithDelay();
        Runnable task = this::continueToPlay;
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.schedule(task, Constants.RETRY_DELAY_TIME, TimeUnit.SECONDS);
        executor.shutdown();
    }

    public void getDataInMultiParts(long offset, long length) {
        mainBuffer = new byte[(int) length];

        for (int i = 0; i < length; i += Constants.DefaultLengthValue) {
            wait = true;
            int newlength = Constants.DefaultLengthValue;
            if (i + newlength > length) {
                newlength = (int) length - i;
            }

            sendRequestForNewChunk(i + newlength, length, subject);
            int finalI = i;
            int finalNewlength = newlength;
            activeDisposable = subject.subscribe(s -> {
                listener.onLog("stream provider buffer manager response received from api for new chunk request range  : " + offset + "-" + finalNewlength + "response length : " + s.length);

                System.arraycopy(s, 0, mainBuffer, finalI, finalNewlength);
                wait = false;
            });

            while (wait && isPlaying) {
            }

            startBuffer = offset;
            endBuffer = (offset + length) - 1;
            activeDisposable.dispose();
        }
    }

    @Override
    public void close() {
        super.close();
        if (subject != null) {
            wait = false;
            if (timeOutScheduled) {
                timeOutScheduled = false;
                listener.onCancelTimeOut();
            }
            if (activeDisposable != null && !activeDisposable.isDisposed()) {
                activeDisposable.dispose();
                activeDisposable = null;
            }
            if (executor != null) {
                executor.shutdownNow();
                executor = null;
            }
        }
        tempLength = -1;
        tempOffset = -1;
    }

    public void clean() {
        if (subject != null) {
            subject.onComplete();
            subject = null;
            wait = false;
            isPlaying = false;
        }
    }
}
