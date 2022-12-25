package ir.vidzy.app.downloader;

import android.net.Uri;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.upstream.BaseDataSource;
import com.google.android.exoplayer2.upstream.DataSpec;


public class BaseCustomDataSource extends BaseDataSource {
    public interface DataSourceListener extends BaseListener {
        void onTimeOut();

        void onCancelTimeOut();

        void onContinueWithDelay();
    }

    private Uri uri;
    private long bytesRemaining;
    long fileSize;
    private long readPosition;
    boolean showLog = true;
    DataSourceListener listener;
   boolean isPlaying = false;
    byte[] mainBuffer;
    long startBuffer = 0;
    long endBuffer = 0;

    protected BaseCustomDataSource(long fileSize, DataSourceListener listener) {
        super(false);
        this.fileSize = fileSize;
        this.listener = listener;
    }

    @Override
    public long open(DataSpec dataSpec) {
        isPlaying = true;
        uri = dataSpec.uri;
        readPosition = ((int) dataSpec.position);
        bytesRemaining = (int) (fileSize - (dataSpec.position));//2781222l
        if (bytesRemaining <= 0 || readPosition + bytesRemaining > fileSize) {

        }

        return bytesRemaining;
    }

    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    public int read(@NonNull byte[] buffer, int offset, int readLength) {
        if (readLength == 0) {
            return 0;
        } else if (bytesRemaining == 0) {
            return C.RESULT_END_OF_INPUT;
        }
        readLength = (int) Math.min(readLength, bytesRemaining);
        try {
            if (rangeNotExistInBuffer(readPosition, readLength)) {
                long readLengthBuffer = Math.max(readLength, Constants.DefaultLengthValue);
                listener.onLog("updateBuffer called ");
                updateBuffer(readPosition, readLengthBuffer);
            }else {
                listener.onLog("range  Not Exist In Buffer ");
            }
//            listener.onLog("stream provider player requested for --> offset : " + offset + " length : " + readLength + " startbuffer : " + startBuffer + " endBuffer : " + endBuffer);
            System.arraycopy(mainBuffer, (int) (readPosition - startBuffer), buffer, offset, readLength);
        } catch (Exception e) {
            // TODO needs check
        }
        readPosition += readLength;
        bytesRemaining -= readLength;

        return readLength;
    }

    public boolean rangeNotExistInBuffer(long offset, long length) {
        return offset >= endBuffer || offset < startBuffer || (offset + length) > endBuffer;
    }

    @NonNull
    @Override
    public Uri getUri() {
        return uri;
    }


    @Override
    public void close() {
        uri = null;
        transferEnded();
        startBuffer = 0;
        endBuffer = 0;
        isPlaying = false;
    }

    public void updateBuffer(long offset, long length) {
    }


}
