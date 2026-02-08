package ir.vidzy.data.api

import ir.vidzy.data.model.response.SerialItemResponseDto
import ir.vidzy.data.model.response.VideoItemResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SearchApiService {


    @GET("api/product/search-serial")
    suspend fun searchSerial(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<SerialItemResponseDto>

    @GET("api/product/search")
    suspend fun searchForVideo(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItemResponseDto>

    @GET("api/product/search-film")
    suspend fun searchFilm(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItemResponseDto>

}