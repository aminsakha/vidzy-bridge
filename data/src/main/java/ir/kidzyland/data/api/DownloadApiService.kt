package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.DownloadDetailItemResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Url

interface DownloadApiService {

    @NeedAuthentication
    @GET("api/stream/download")
    suspend fun getDownloadDetail(
        @Query("entityId") entityId: Long
    ): GenericResponse<DownloadDetailItemResponse>

    @GET
    suspend fun progressive(
        @Url url: String?,
        @Header("Range") range: String?,
        @Header("_token_") token: String?
    ): ResponseBody
}
