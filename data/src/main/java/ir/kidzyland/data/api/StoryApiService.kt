package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.InteractiveStoryProgressBody
import ir.kidzyland.data.models.response.CategoryByIdResponseDto
import ir.kidzyland.data.models.response.CategoryDto
import ir.kidzyland.data.models.response.CharactersResponseDto
import ir.kidzyland.data.models.response.InteractiveStoryDto
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.adapter.NetworkResponse
import ir.kidzyland.data.models.response.adapter.ResponseError
import ir.kidzyland.data.models.response.story.CategoryStoryDto
import ir.kidzyland.data.models.response.story.HlsDTO
import ir.kidzyland.data.models.response.story.LastListenedDto
import ir.kidzyland.data.models.response.story.RateDTO
import ir.kidzyland.data.models.response.story.StoryDTO
import retrofit2.http.Body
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
        @Query("size") pageSize: Int = 15,
        @Query("id") id: Long,
    ): GenericResponse<CategoryStoryDto>

    @GET("api/product/products-by-character")
    suspend fun getProductsByCharacter(
        @Query("offset") offset: String,
        @Query("size") size: String,
        @Query("characterEntityId") characterEntityId: Long,
    ): GenericResponse<CategoryStoryDto>

    @NeedAuthentication
    @POST("api/product/rate")
    suspend fun rateStory(
        @Query("postId") postId: Int,
        @Query("rate") rate: Int,
    ): GenericResponse<RateDTO>

    @GET("api/product/all-story-categories")
    suspend fun getAllStoryCategories(): GenericResponse<CategoryDto>

    @GET("api/content/characters")
    suspend fun getCharacters(): NetworkResponse<CharactersResponseDto, ResponseError>

    @GET("api/content/interactive-story")
    suspend fun getInteractiveStories(): GenericResponse<InteractiveStoryDto>

    @GET("api/product/category-by-id")
    suspend fun getCategoryById(
        @Query("id") categoryId: Long,
    ): NetworkResponse<CategoryByIdResponseDto, ResponseError>

    @NeedAuthentication
    @GET("api/product/in-progress")
    suspend fun getLastListened(
        @Query("offset") offset: Int,
        @Query("size") size: Int,
    ): GenericResponse<LastListenedDto>

    @NeedAuthentication
    @POST("api/product/listen-progress")
    suspend fun sendListenProgress(
        @Query("entityId") entityId: Long,
        @Query("listenDurationSeconds") listenDurationSeconds: Int,
        @Query("playbackPositionSeconds") playbackPositionSeconds: Int,
        @Query("totalDurationSeconds") totalDurationSeconds: Int,
    ): NetworkResponse<Unit, ResponseError>

    @NeedAuthentication
    @POST("api/content/interactive-story/interact-progress")
    suspend fun sendInteractiveStoryProgress(
        @Body body: InteractiveStoryProgressBody,
    ): NetworkResponse<Unit, ResponseError>

    @NeedAuthentication
    @POST("api/product/downloaded")
    suspend fun sendDownloaded(
        @Query("entityId") entityId: Long,
    ): GenericResponse<Boolean>
}
