package ir.kidzyland.story.util.downloader;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit ourInstance;

    public static Retrofit getInstance(String url) {
        if (ourInstance == null) {
            OkHttpClient client = (new OkHttpClient.Builder()).readTimeout(DownloadConstants.DOWNLOAD_TIME_OUT, TimeUnit.SECONDS).build();
            ourInstance = (new retrofit2.Retrofit.Builder()).baseUrl(url).client(client).addConverterFactory(GsonConverterFactory.create()).addCallAdapterFactory(RxJava2CallAdapterFactory.create()).build();
        }

        return ourInstance;
    }

    private RetrofitClient() {
    }
}

