package ir.kidzyland.data.api

import ir.kidzyland.data.models.body.ClientMessageBody
import ir.kidzyland.data.models.response.*
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.*

interface BaseApiService {

    /** get about us content */
    @GET("api/content/about-us")
    suspend fun getAboutContent(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<ContentDTO>

    /** get privacy policy content */
    @GET("api/content/privacy-policy")
    suspend fun getPrivacyContent(
        @Query("offset") offset: Int = 0,
        @Query("size") size: Int = 10,
    ): GenericResponse<ContentDTO>

    @GET("api/content/banners")
    suspend fun getAllBanners(
        @Query("offset") page: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<BannerDTO>

    @POST("api/client-message")
    suspend fun reportClientMessage(
        @Body clientMessageBody: ClientMessageBody,
    ): GenericResponse<Unit>

    @GET("api/content/remote-config")
    suspend fun getRemoteConfig(
        @Query("appType") appType: String = "mobile"
    ): GenericResponse<RemoteConfigDTO>
}
