package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.banner.BannerDTO
import ir.kidzyland.data.models.response.base_info.ContentDTO
import ir.kidzyland.data.models.response.crash.body.CrashReportBody
import ir.kidzyland.data.models.response.update.UpdateDTO
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface BaseApiService {

    /**
     * get about us content
     */
    @GET("api/content/about-us")
    suspend fun getAboutContent(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<ContentDTO>

    /**
     * get privacy policy content
     */
    @GET("api/content/privacy-policy")
    suspend fun getPrivacyContent(
        @Query("offset") offset: Int = 0,
        @Query("size") size: Int = 10
    ): GenericResponse<ContentDTO>


    @GET("api/content/banners")
    suspend fun getAllBanners(
        @Query("offset") page: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<BannerDTO>

    @POST("api/content/crash-report")
    suspend fun reportCrash(@Body crashReportBody: CrashReportBody): GenericResponse<Unit>

    @GET("api/content/application-info")
    suspend fun checkForUpdate(
        @Query("offset") offset: Int = 0,
        @Query("size") size: Int = 10,
        @Query("appType") appType: String = "MOBILE",
    ): GenericResponse<UpdateDTO>
}