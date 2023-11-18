package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.BaseInfoResponse
import ir.kidzyland.data.models.response.BaseInfoResponseSimple
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BaseApiService {

    /**
     * get about us content
     */
    @GET("/api/AboutUs/GetAll")
    suspend fun getAboutContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponse>

    /**
     * get privacy policy content
     */
    @GET("/api/PrivacyPolicy/GetAll")
    suspend fun getPrivacyContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponse>

    @GET("/api/LoginReason/GetLoginReason")
    suspend fun getLoginReasonContent(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 1
    ): GenericResponse<BaseInfoResponseSimple>

}