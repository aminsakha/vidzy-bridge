package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.Version11
import ir.kidzyland.data.models.response.BaseInfoResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BaseApiService {

    /**
     * get about us content
     */
    @Version11
    @GET("/api/AboutUs/GetAll")
    suspend fun getAboutContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponse>

    /**
     * get privacy policy content
     */
    @Version11
    @GET("/api/PrivacyPolicy/GetAll")
    suspend fun getPrivacyContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponse>

}