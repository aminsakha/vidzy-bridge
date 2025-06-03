package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.HomeTagTreeItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET

interface TagTreeApiService {

    @GET("api/product/all-story-dynamic-tag-tree")
    suspend fun getAllStoryDynamicTagTree(
    ): GenericResponse<HomeTagTreeItem>
}