package ir.vidzy.data.api

import ir.vidzy.data.model.response.CharacterItemDto
import ir.vidzy.data.model.response.VideoItemDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CharacterApiService {

    /**
     * Get collection character
     */
    @GET("api/content/getAllCharacters")
    suspend fun getCollectionCharacter(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<CharacterItemDto>


    @GET("api/product/getAllProductsByCharacter")
    suspend fun getCharacterDataList(
        @Query("characterName") characterName: String,
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        ) : GenericResponse<VideoItemDto>
}