package ir.vidzy.app.util.downloader;

import io.reactivex.Observable;
import okhttp3.ResponseBody;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Url;

public interface AppApi {

    @GET
    Observable<ResponseBody> progressive(@Url String var1, @Header("Range") String var2, @Header("_token_") String var3);
}
