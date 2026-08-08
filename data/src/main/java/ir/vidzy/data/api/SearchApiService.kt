package ir.vidzy.data.api

import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.data.model.response.search.SearchResultDto
import retrofit2.http.GET
import retrofit2.http.Query

interface SearchApiService {
    @GET("api/product/search")
    suspend fun search(
        @Query("offset") offset: Int,
        @Query("size") size: Int = 50,
        @Query("name") name: String,
        @Query("productType") productType: String? = null,
    ): GenericResponse<SearchResultDto>
}
