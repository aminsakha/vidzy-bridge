package ir.vidzy.app.downloader;

public class AppFactory {

    public AppFactory() {
    }

    public static AppApi getApi(String serverAddress) {
        return (AppApi)RetrofitClient.getInstance(serverAddress).create(AppApi.class);
    }
}
