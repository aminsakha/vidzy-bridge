package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.HLSItemResponse
import ir.kidzyland.data.models.response.RateStoryResponse
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface StoryApiService {

    @NeedAuthentication
    @GET("api/product/story-details")
    suspend fun getSingleStory(
        @Query("entityId") entityId: Long
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("api/product/user-product-favorites")
    suspend fun getMyFavoriteStories(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryItem>



    @NeedAuthentication
    @GET("api/stream/register-hls")
    suspend fun registerStoryHLS(
        @Query("entityId") entityId: Long
    ): GenericResponse<HLSItemResponse>


    @GET("api/product/suggested-stories")
    suspend fun getSuggestedStories(
        @Query("storyId") storyId: Long
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("api/product/all-products")
    suspend fun getAllProducts(
        @Query("name") name: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("tagTrees") tagTrees: List<String>? = null
    ): GenericResponse<StoryItem>


    @GET("api/product/most-favorite-stories")
    suspend fun mostFavoritesStories(
        @Query("offset") offset: Int ,
        @Query("size") size: Int
    ): GenericResponse<StoryItem>


    @GET("api/product/products-of-category")
    suspend fun getAllProductsOfCategory(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("id") id: Long
    ): GenericResponse<StoryItem>


    @NeedAuthentication
    @POST("api/product/rate")
    suspend fun rateStory(
        @Query("postId") postId: Int,
        @Query("rate") rate: Int
    ): GenericResponse<RateStoryResponse>


}
