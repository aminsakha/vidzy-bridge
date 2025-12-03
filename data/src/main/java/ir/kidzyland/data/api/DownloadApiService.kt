package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface DownloadApiService {


    @NeedAuthentication
    @GET("api/stream/download-request")
    suspend fun downloadRequest(
        @Query("entityId") entityId: Long,
    ): GenericResponse<Boolean>

}
