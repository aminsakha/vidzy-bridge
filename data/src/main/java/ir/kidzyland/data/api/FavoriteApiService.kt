package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.story.StoryDTO
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface FavoriteApiService {

    @NeedAuthentication
    @POST("api/product/add-product-to-user-favorites")
    suspend fun favPost(@Query("postId") postId: Long): GenericResponse<String>


    @NeedAuthentication
    @DELETE("api/product/remove-product-from-user-favorites")
    suspend fun unFavPost(@Query("postId") postId: Long): GenericResponse<String>

    @NeedAuthentication
    @GET("api/product/user-product-favorites")
    suspend fun getMyFavoriteStories(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<StoryDTO>

}
