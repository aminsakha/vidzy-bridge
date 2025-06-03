package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.BaseInfoResponseSimple
import ir.kidzyland.data.models.response.ContentItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BaseApiService {

    /**
     * get about us content
     */
    @GET("api/content/about-us")
    suspend fun getAboutContent(
        @Query("offset") offset: Int=0,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<ContentItem>

    /**
     * get privacy policy content
     */
    @GET("api/content/privacy-policy")
    suspend fun getPrivacyContent(
        @Query("offset") offset: Int = 0,
        @Query("size") size: Int = 10
    ): GenericResponse<ContentItem>

    @GET("/api/LoginReason/GetLoginReason")
    suspend fun getLoginReasonContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponseSimple>

}