package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.VideoItemResponseDto
import ir.vidzy.data.model.response.SeasonItemResponseDto
import ir.vidzy.data.model.response.SerialItemResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SerialApiService {

    @GET("api/product/getAllSerial")
    suspend fun getAllSerials(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
    ) : GenericResponse<SerialItemResponseDto>

    @GET("api/product/getSeasonsOfSerial")
    suspend fun getSeasonsOfSerial(
        @Query("serialEntityId") serialId: Long,
    ) : GenericResponse<SeasonItemResponseDto>

    @NeedAuthentication
    @GET("api/product/getEpisodesOfSeason")
    suspend fun getEpisodesOfSeason(
        @Query("entityId") seasonId: Long,
    ) : GenericResponse<VideoItemResponseDto>

    @GET("api/product/search-serial")
    suspend fun searchSerial(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<SerialItemResponseDto>

}