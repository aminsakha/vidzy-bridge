package ir.kidzyland.story.util.downloader;

import io.reactivex.Observable;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Url;

public interface AppApi {

    @GET
    Observable<ResponseBody> progressive(@Url String url, @Header("Range") String range, @Header("_token_") String token);
}
