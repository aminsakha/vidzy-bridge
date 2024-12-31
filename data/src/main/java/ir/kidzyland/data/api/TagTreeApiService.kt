package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.TagTreeResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TagTreeApiService {

    @GET("/api/TagTree/GetAllStoryDynamicTagTree")
    suspend fun getAllStoryDynamicTagTree(
        @Query("limitedCategories") limitedCategories: List<String>? = null
    ): GenericResponse<TagTreeResponse>
}