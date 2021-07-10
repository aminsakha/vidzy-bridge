package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.MainPageListResponse
import ir.vidzy.data.model.response.TagTreeResponse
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

    /**
     * Get a list of titles that must be loaded in the main page
     */
    @GET("api/baseinfo/getAllQueryNamesForMainPage")
    suspend fun getMainPageLists() : GenericResponse<MainPageListResponse>

    /**
     * Get a list of tag trees that must be loaded in the main page
     */
    @GET("api/tagtree/getAllTagTreesForMainPage")
    suspend fun getMainPageTags() : GenericResponse<TagTreeResponse>

    /**
     * Get a videos of a 'query' that must be loaded in the main page
     */
    @NeedAuthentication
    @GET("api/product/getAllProductsByQueryName")
    suspend fun getMainPageListsItems(
        @Query("listCode") queryName: String
    ) : GenericResponse<VideoItem>

    /**
     * Get a videos of a 'query' that must be loaded in the main page
     */
    @NeedAuthentication
    @GET("/api/product/getAllProducts")
    suspend fun getAllProductsByTagTree(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("tagTrees", encoded = true) tagTree: String,
    ) : GenericResponse<VideoItem>


}