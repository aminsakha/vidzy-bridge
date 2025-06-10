package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.api.middleware.UseGuestToken
import ir.kidzyland.data.api.middleware.Version11
import ir.kidzyland.data.models.body.AddPlayingTimeBody
import ir.kidzyland.data.models.body.RateStoryBody
import ir.kidzyland.data.models.response.CollectionItem
import ir.kidzyland.data.models.response.CollectionListResponse
import ir.kidzyland.data.models.response.HLSItemResponse
import ir.kidzyland.data.models.response.RateReportResponse
import ir.kidzyland.data.models.response.RateStoryResponse
import ir.kidzyland.data.models.response.StoryItem
import ir.kidzyland.data.models.response.StreamItemResponse
import ir.kidzyland.data.models.response.UserStoryStaticsResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface StoryApiService {

    @NeedAuthentication
    @GET("api/product/all-audio-stories")
    suspend fun getAllAudioStories(
        @Query("name") query: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryItem>

    /**
     * Add user story playing time
     * @return Unit
     */
    @NeedAuthentication
    @POST("/api/Story/CreateUserStoryInfo")
    suspend fun createUserGameInfo(
        @Body body: AddPlayingTimeBody
    ): GenericResponse<Unit>

    @GET("/api/product/all-audio-stories-for-guest")
    suspend fun getAllAudioStoriesForGuest(
        @Query("name") query: String? = null,
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("api/product/story-details")
    suspend fun getSingleStory(
        @Query("entityId") entityId: Long
    ): GenericResponse<StoryItem>

    @GET("/api/Story/GetSingleStoryForGuest")
    suspend fun getSingleStoryForGuest(
        @Query("id") entityId: Long
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("api/product/user-product-favorites")
    suspend fun getMyFavoriteStories(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("/api/Story/GetUserStoryStatics")
    suspend fun getUserStoryStatics(
        @Query("tagTreeId") tagTreeId: String? = null,
    ): GenericResponse<UserStoryStaticsResponse>

    @NeedAuthentication
    @GET("/api/Stream/RegisterFile")
    suspend fun registerStory(
        @Query("storyId") entityId: Long
    ): GenericResponse<StreamItemResponse>

    @UseGuestToken
    @GET("/api/Stream/RegisterFile")
    suspend fun registerStoryForGuest(
        @Query("storyId") entityId: Long
    ): GenericResponse<StreamItemResponse>

    @NeedAuthentication
    @GET("api/stream/register-hls")
    suspend fun registerStoryHLS(
        @Query("entityId") entityId: Long
    ): GenericResponse<HLSItemResponse>

    @UseGuestToken
    @GET("/api/Stream/HLSRegisterFile")
    suspend fun registerStoryHLSForGuest(
        @Query("storyId") entityId: Long
    ): GenericResponse<HLSItemResponse>

    @Version11
    @GET("/api/Story/GetSuggestedStoriesForGuest")
    suspend fun getSuggestedStoriesForGuest(
        @Query("storyId") storyId: Int
    ): GenericResponse<StoryItem>

    @Version11
    @NeedAuthentication
    @GET("/api/Story/GetSuggestedStories")
    suspend fun getSuggestedStories(
        @Query("storyId") storyId: Int
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("api/product/all-products")
    suspend fun getAllProducts(
        @Query("name") name: String? = null,
        @Query("offset") page: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("tagTrees") tagTrees: List<String>? = null
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("/api/Story/getQueryStories")
    suspend fun getQueryStories(
        @Query("code") code: String? = null
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("/api/Story/GetAllCollection")
    suspend fun getAllCollection(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): GenericResponse<CollectionItem>

    @GET("/api/Story/GetAllCollectionForGuest")
    suspend fun getAllCollectionForGuest(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): GenericResponse<CollectionItem>

    @NeedAuthentication
    @GET("/api/Story/GetAllCollectionAudioStories")
    suspend fun getAllCollectionAudioStories(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
        @Query("collectionId") collectionId: Long? = null
    ): GenericResponse<StoryItem>

    @GET("api/product/products-of-category")
    suspend fun getAllProductsOfCategory(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("tagTreeName") categoryName: String
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @GET("/api/Story/GetAllSubmittedStories")
    suspend fun getAllSubmittedStories(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): GenericResponse<StoryItem>

    @GET("/api/Story/GetAllSubmittedStoriesForGuest")
    suspend fun getAllSubmittedStoriesForGuest(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 20
    ): GenericResponse<StoryItem>

    @GET("/api/Story/GetAllCollectionAudioStoriesForGuest")
    suspend fun getAllCollectionAudioStoriesForGuest(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
        @Query("collectionId") collectionId: Long? = null
    ): GenericResponse<StoryItem>

    @NeedAuthentication
    @POST("/api/Story/RateStory")
    suspend fun rateStory(
        @Body rateStoryBody: RateStoryBody
    ): GenericResponse<RateStoryResponse>

    @NeedAuthentication
    @GET("/api/Story/GetRatingReportByStoryId")
    suspend fun getRatingReportByStoryId(
        @Query("storyId") storyId: Long,
    ): GenericResponse<RateReportResponse>

    @GET
    suspend fun progressive(
        @Url url: String?,
        @Header("Range") range: String?,
        @Header("_token_") token: String?
    ): ResponseBody
}
