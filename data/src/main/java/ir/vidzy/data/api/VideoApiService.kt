package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.MainPageListResponse
import ir.vidzy.data.model.response.TagTreeResponse
import ir.vidzy.data.model.response.VideoItem
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface VideoApiService {

    @NeedAuthentication
    @GET("api/product/getRelatedProducts")
    suspend fun getRelatedVideos(
        @Query("entityId") videoId: Long,
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("enableAI") enableAI: Boolean = false,
    ) : GenericResponse<VideoItem>

    /**
     * Get a list of titles that must be loaded in the main page
     */
    @GET("api/content/getAllQueryNamesForMainPage")
    suspend fun getMainPageLists() : GenericResponse<MainPageListResponse>

    /**
     * Get a list of tag trees that must be loaded in the main page
     */
    @GET("api/tagtree/getAllTagBasedListNamesForMainPage")
    suspend fun getMainPageTags() : GenericResponse<TagTreeResponse>

    /**
     * Get a videos of a 'query' that must be loaded in the main page
     */
    @NeedAuthentication
    @GET("api/product/getAllProductsByQueryName")
    suspend fun getMainPageListsItems(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("listCode") queryName: String,
    ) : GenericResponse<VideoItem>

    /**
     * Get a videos of a 'query' that must be loaded in the main page
     */
    @NeedAuthentication
    @GET("api/product/getAllProducts")
    suspend fun getAllProductsByTagTree(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("randomOrder") shuffle: Boolean = false,
        @Query("tags", encoded = true) tagTree: String,
    ) : GenericResponse<VideoItem>


    /**
     * Get video's hash
     */
    @NeedAuthentication
    @GET("api/product/getProductByEntityId")
    suspend fun getVideoHash(
        @Query("entityId") entityId: Long,
    ) : GenericResponse<VideoItem>

    /**
     * Create video played event
     */
    @NeedAuthentication
    @POST("api/product/publishViewEvent")
    suspend fun createPlayEvent(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ) : GenericResponse<Unit>

    /**
     * Search for videos by a name
     */
    @NeedAuthentication
    @GET("api/product/getAllProducts")
    suspend fun searchForVideo(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
        @Query("name") name: String,
    ) : GenericResponse<VideoItem>

    /**
     * Fav & unFav
     */
    @NeedAuthentication
    @GET("api/product/getUserProductFavoriteList")
    suspend fun getFavourites(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int,
    ) : GenericResponse<VideoItem>

    @NeedAuthentication
    @GET("api/product/addProductToUserFavoriteList")
    suspend fun addToFavourites(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ) : GenericResponse<Unit>


    @NeedAuthentication
    @GET("api/product/removeProductFromUserFavoriteList")
    suspend fun removeFromFavourites(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ) : GenericResponse<Unit>


}