package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.api.middleware.UseGuestToken
import ir.vidzy.data.model.response.DownloadItem
import ir.vidzy.data.model.response.adapter.GenericResponse
import kotlinx.coroutines.flow.Flow
import okhttp3.ResponseBody
import retrofit2.http.*

interface DownloadApiService {


    @GET
    suspend fun downloadNewChunk(
        @Url url: String, @Header("Range") range: String, @Header("_token_") token: String
    ):ResponseBody


    @NeedAuthentication
    @GET("api/stream/download-request")
    suspend fun downloadRequest(
        @Query("entityId") entityId: Long,
        @Query("videoQuality") videoQuality: Int
    ): GenericResponse<DownloadItem>

    @UseGuestToken
    @NeedAuthentication
    @POST("api/product/publishDownloadEvent")
    suspend fun publishDownloadEvent(
        @Query("entityId") entityId: Long,
    ): GenericResponse<Unit>
}