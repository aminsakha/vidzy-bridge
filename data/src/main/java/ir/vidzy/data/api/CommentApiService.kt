package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.CommentBody
import ir.vidzy.data.model.response.CommentResponse
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommentApiService {

    /**
     * Comment Functions
     */

    @NeedAuthentication
    @GET("api/product/comments/{entityId}")
    suspend fun getAllComments(
        @Path("entityId") entityId: Long,
        @Query("offset") offset: Int,
        @Query("size") pageSize: Int = 50,
    ): GenericResponse<CommentResponse>

    @NeedAuthentication
    @POST("api/product/user/comment")
    suspend fun comment(@Body commentBody: CommentBody): GenericResponse<String>

    @NeedAuthentication
    @DELETE("api/product/user/comment/{commentId}")
    suspend fun deleteComment(@Path("commentId")commentId: Long): GenericResponse<String>

    @NeedAuthentication
    @DELETE("api/product/user/comment/dislike/{commentId}")
    suspend fun removeDisLikeComment(@Path("commentId")commentId: Long): GenericResponse<String>

    @NeedAuthentication
    @POST("api/product/user/comment/dislike/{commentId}")
    suspend fun disLikeComment(@Path("commentId")commentId: Long): GenericResponse<String>

    @NeedAuthentication
    @POST("api/product/user/comment/like/{commentId}")
    suspend fun likeComment(@Path("commentId")commentId: Long): GenericResponse<String>

    @NeedAuthentication
    @DELETE("api/product/user/comment/like/{commentId}")
    suspend fun removeLikeComment(@Path("commentId") commentId: Long): GenericResponse<String>


}