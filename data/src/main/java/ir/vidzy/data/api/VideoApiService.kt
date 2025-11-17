package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.api.middleware.UseGuestToken
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.*

interface VideoApiService {

    /**
     * Get the home page's videos
     */
    @NeedAuthentication
    @GET("api/product/getAggregatedHomePageData")
    suspend fun getHomePageVideos(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<HomePageListItem>


    @NeedAuthentication
    @GET("api/product/getAggregatedHomePageData/v2")
    suspend fun getHomePageData(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<HomePageItem>

    /**
     * Get a videos of a 'query' that must be loaded in the main page
     */
    @NeedAuthentication
    @GET("api/product/getAllProducts")
    suspend fun getAllProductsByTagTree(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("randomOrder") shuffle: Boolean = false,
        @Query("tags", encoded = true) tagTree: String,
    ): GenericResponse<VideoItem>


    /**
     * Get video's hash
     */
    @NeedAuthentication
    @GET("api/product/getProductByEntityId")
    suspend fun getVideoHash(
        @Query("entityId") entityId: Long,
    ): GenericResponse<VideoItem>


    /**
     * Get next video
     */
    @NeedAuthentication
    @GET("api/product/getNextVideoByEntityId")
    suspend fun getNextVideo(
        @Query("entityId") entityId: Long,
    ): GenericResponse<VideoItem>

    /**
     * Related videos
     */
    @NeedAuthentication
    @GET("api/product/getRelatedProducts")
    suspend fun getRelatedVideos(
        @Query("entityId") videoId: Long,
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("enableAI") enableAI: Boolean = false,
    ): GenericResponse<VideoItem>

    /**
     * Create video played event
     */
    @UseGuestToken
    @NeedAuthentication
    @POST("api/product/publishViewEvent")
    suspend fun createPlayEvent(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ): GenericResponse<Unit>

    @UseGuestToken
    @NeedAuthentication
    @POST("api/product/publishMiddleViewEvent")
    suspend fun publishMiddleViewEvent(
        @Query("entityId") entityId: Long,
    ): GenericResponse<Unit>


    /**
     * Search for videos by a name
     */
    @GET("api/product/search")
    suspend fun searchForVideo(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItem>

    @GET("api/product/search-film")
    suspend fun searchFilm(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItem>


    /**
     * get free videos
     */
    @GET("api/product/getAllProducts")
    suspend fun getFreeVideos(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("priceFrom") priceFrom: Int,
        @Query("priceTo") priceTo: Int
    ): GenericResponse<VideoItem>

    /**
     * Fav & unFav
     */
    @NeedAuthentication
    @GET("api/product/getUserProductFavoriteList")
    suspend fun getFavourites(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<VideoItem>

    @NeedAuthentication
    @GET("api/product/addProductToUserFavoriteList")
    suspend fun addToFavourites(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ): GenericResponse<Unit>


    @NeedAuthentication
    @GET("api/product/removeProductFromUserFavoriteList")
    suspend fun removeFromFavourites(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ): GenericResponse<Unit>


    /**
     * Stream
     */

    @UseGuestToken
    @NeedAuthentication
    @GET("api/stream/register")
    suspend fun registerMpegVideo(
        @Query("entityId") entityId: Long,
        @Query("videoQuality") quality: String,
        @Query("marketType") flavor: String,
        @Query("progressive") progressive: Boolean = false,
        @Query("security") security: Boolean = false,
    ): GenericResponse<StreamItem>

    @UseGuestToken
    @NeedAuthentication
    @GET("api/stream/registerHLS/v2")
    suspend fun registerHlsVideo(
        @Query("entityId") entityId: Long,
        @Query("videoQuality") quality: String,
        @Query("marketType") marketType: String,
        @Query("progressive") progressive: Boolean = false,
        @Query("security") security: Boolean = false,
    ): GenericResponse<StreamItem>

    @UseGuestToken
    @NeedAuthentication
    @GET("api/stream/registerHLS/v5")
    suspend fun registerHlsVideoV5(
        @Query("entityId") entityId: Long,
        @Query("videoQuality") quality: String,
        @Query("marketType") marketType: String,
        @Query("progressive") progressive: Boolean = false,
        @Query("security") security: Boolean = false,
    ): GenericResponse<StreamItem>


    @UseGuestToken
    @NeedAuthentication
    @GET("api/stream/changeFile")
    suspend fun changeVideo(
        @Query("produceLink") produceLink: String,
        @Query("entityId") entityId: Long,
        @Query("videoQuality") quality: String,
    ): GenericResponse<StreamItem>

    @GET("api/stream/preparation-state")
    suspend fun getVideoStreamState(
        @Query("videoHash") videoHash: String
    ): GenericResponse<StreamStateItem>

    /**
     * Download
     */

    @NeedAuthentication
    @GET("api/stream/download-request/V2")
    suspend fun downloadRequest(
        @Query("entityId") entityId: Long,
        @Query("marketType") marketType: String
    ): GenericResponse<Boolean>

    @NeedAuthentication
    @POST("api/product/publishDownloadEvent")
    suspend fun publishDownloadEvent(
        @Query("entityId") entityId: Long,
    ): GenericResponse<String>


    /**
     * Films
     */

    @GET("api/product/getAllFilm")
    suspend fun getAllFilms(
        @Query("name") filmName: String,
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<VideoItem>

    @GET("api/product/getAllProducts")
    suspend fun getTagDataList(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("tags") tags: List<String>
    ): GenericResponse<VideoItem>


    @GET("api/content/getFilmBanners")
    suspend fun getFilmsBanners(): GenericResponse<FilmBannerItem>


    /**
     * watch time
     */

    @NeedAuthentication
    @POST("api/product/save-film-watchtime-and-check-is-user-allowed-to-continue-watching")
    suspend fun saveWatchTime(
        @Query("entityId") entityId: Long,
        @Query("watchTime") watchTime: Long,
        @Query("marketType") marketType: String,
    ): GenericResponse<Boolean>


    /**
     * activity info
     */

    @NeedAuthentication
    @GET("api/product/user/activityInfo")
    suspend fun getUserActivityInfo(
        @Query("entityId") entityId: Long,
    ): GenericResponse<ActivityInfoResponse>

    @NeedAuthentication
    @POST("api/product/user/like/{postId}")
    suspend fun likeProduct(
        @Path("postId") postId: Long
    ): GenericResponse<String>

    @NeedAuthentication
    @DELETE("api/product/user/like/{postId}")
    suspend fun removeLikeProduct(
        @Path("postId") postId: Long
    ): GenericResponse<String>

    @NeedAuthentication
    @POST("api/product/user/dislike/{postId}")
    suspend fun dislikeProduct(
        @Path("postId") postId: Long
    ): GenericResponse<String>


    @NeedAuthentication
    @DELETE("api/product/user/dislike/{postId}")
    suspend fun removeDislikeProduct(
        @Path("postId") postId: Long
    ): GenericResponse<String>

}