package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.VideoItem
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface VideoApiService {

    @NeedAuthentication
    @GET("api/product/getRelatedProducts")
    suspend fun getRelatedVideos(
        @Query("entityId") videoId: Long,
    ) : GenericResponse<VideoItem>
}