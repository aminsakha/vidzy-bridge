package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Query

interface PostApiService {

    /**
     * Add a post to favourites
     * @param body post id
     */
    @NeedAuthentication
    @POST("api/product/add-product-to-user-favorites")
    suspend fun favPost(@Query("postId") postId: Long): GenericResponse<String>


    @NeedAuthentication
    @DELETE("api/product/remove-product-from-user-favorites")
    suspend fun unFavPost(@Query("postId") postId: Long): GenericResponse<String>


}