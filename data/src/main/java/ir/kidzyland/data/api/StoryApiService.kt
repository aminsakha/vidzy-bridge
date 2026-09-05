package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.CategoryDto
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.story.HlsDTO
import ir.kidzyland.data.models.response.story.RateDTO
import ir.kidzyland.data.models.response.story.StoryDTO
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface StoryApiService {

    @NeedAuthentication
    @GET("api/product/story-details")
    suspend fun getSingleStory(@Query("entityId") entityId: Long): GenericResponse<StoryDTO>

    @NeedAuthentication
    @GET("api/stream/register-hls")
    suspend fun registerStoryHLS(@Query("entityId") entityId: Long): GenericResponse<HlsDTO>

    @GET("api/product/suggested-stories")
    suspend fun getSuggestedStories(@Query("storyId") storyId: Long): GenericResponse<StoryDTO>

    @GET("api/product/search")
    suspend fun searchStory(
        @Query("name") name: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryDTO>

    @GET("api/product/most-favorite-stories")
    suspend fun mostFavoritesStories(
        @Query("offset") offset: Int,
        @Query("size") size: Int,
    ): GenericResponse<StoryDTO>

    @GET("api/product/products-of-category")
    suspend fun getAllProductsOfCategory(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("id") id: Long,
    ): GenericResponse<StoryDTO>

    @NeedAuthentication
    @POST("api/product/rate")
    suspend fun rateStory(
        @Query("postId") postId: Int,
        @Query("rate") rate: Int,
    ): GenericResponse<RateDTO>

    @GET("api/product/all-story-categories")
    suspend fun getAllStoryCategories(): GenericResponse<CategoryDto>

    @NeedAuthentication
    @POST("api/product/listen-progress")
    suspend fun sendListenProgress(
        @Query("entityId") entityId: Long,
        @Query("listenDurationSeconds") listenDurationSeconds: Int,
        @Query("playbackPositionSeconds") playbackPositionSeconds: Int,
        @Query("totalDurationSeconds") totalDurationSeconds: Int,
    ): GenericResponse<Boolean>

    @NeedAuthentication
    @POST("api/product/downloaded")
    suspend fun sendDownloaded(
        @Query("entityId") entityId: Long,
    ): GenericResponse<Boolean>
}
