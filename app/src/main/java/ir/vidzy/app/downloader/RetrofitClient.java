package ir.vidzy.app.downloader;

import java.util.concurrent.TimeUnit;

import ir.vidzy.app.exoDownloader.DownloadConstants;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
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

    public static Retrofit getInstance2(String url) {
        OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder();
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        clientBuilder.addInterceptor(loggingInterceptor);
        return (new retrofit2.Retrofit.Builder()).baseUrl(url).client(clientBuilder.build()).addConverterFactory(GsonConverterFactory.create()).addCallAdapterFactory(RxJava2CallAdapterFactory.create()).build();
    }

    private RetrofitClient() {
    }
}

