package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.ActivityInfoResponseDto
import ir.vidzy.data.model.response.FilmBannerItemResponseDto
import ir.vidzy.data.model.response.HomePageItemResponseDto
import ir.vidzy.data.model.response.StreamItemResponseDto
import ir.vidzy.data.model.response.VideoItemResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface VideoApiService {

    /**
     * Get the home page's videos
     */

    @NeedAuthentication
    @GET("api/product/getAggregatedHomePageData/v2")
    suspend fun getHomePageData(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50
    ): GenericResponse<HomePageItemResponseDto>


    /**
     * Get video's hash
     */
    @NeedAuthentication
    @GET("api/product/getProductByEntityId")
    suspend fun getVideoHash(
        @Query("entityId") entityId: Long,
    ): GenericResponse<VideoItemResponseDto>


    /**
     * Get next video
     */
    @NeedAuthentication
    @GET("api/product/getNextVideoByEntityId")
    suspend fun getNextVideo(
        @Query("entityId") entityId: Long,
    ): GenericResponse<VideoItemResponseDto>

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
    ): GenericResponse<VideoItemResponseDto>

    /**
     * Create video played event
     */
    @NeedAuthentication
    @POST("api/product/publishViewEvent")
    suspend fun createPlayEvent(
        @Query("entityId") entityId: Long,
        @Query("postId") postId: Long,
    ): GenericResponse<Unit>


    /**
     * Search for videos by a name
     */
    @GET("api/product/search")
    suspend fun searchForVideo(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItemResponseDto>

    @GET("api/product/search-film")
    suspend fun searchFilm(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("name") name: String,
    ): GenericResponse<VideoItemResponseDto>


    /**
     * Fav & unFav
     */
    @NeedAuthentication
    @GET("api/product/getUserProductFavoriteList")
    suspend fun getFavourites(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<VideoItemResponseDto>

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
    @NeedAuthentication
    @GET("api/stream/registerHLS/v5")
    suspend fun registerHlsVideoV5(
        @Query("entityId") entityId: Long,
        @Query("videoQuality") quality: String,
        @Query("marketType") marketType: String,
        @Query("progressive") progressive: Boolean = false,
        @Query("security") security: Boolean = false,
    ): GenericResponse<StreamItemResponseDto>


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
    ): GenericResponse<VideoItemResponseDto>

    @GET("api/product/getAllProducts")
    suspend fun getTagDataList(
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
        @Query("tags") tags: List<String>
    ): GenericResponse<VideoItemResponseDto>

    @GET("api/content/getFilmBanners")
    suspend fun getFilmsBanners(): GenericResponse<FilmBannerItemResponseDto>


    /**
     * watch time
     */

    @NeedAuthentication
    @POST("api/product/save-film-and-episode-watchtime-and-check-is-user-allowed-to-continue-watching")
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
    ): GenericResponse<ActivityInfoResponseDto>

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


    /**
     * user can watch
     */
    @NeedAuthentication
    @GET("api/stream/user-can-watch")
    suspend fun userCanWatch(
        @Query("entityId") entityId: Long,
        @Query("marketType") marketType: String
    ): GenericResponse<Boolean>

}
