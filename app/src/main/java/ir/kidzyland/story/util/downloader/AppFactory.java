package ir.kidzyland.story.util.downloader;

public class AppFactory {

    public AppFactory() {
    }

    public static AppApi getApi(String serverAddress) {
        return RetrofitClient.getInstance(serverAddress).create(AppApi.class);
    }
}
