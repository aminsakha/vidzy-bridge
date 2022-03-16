package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.FavPostBody
import ir.kidzyland.data.models.response.UserPostInfoItem
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface PostApiService {

    /**
     * Add a post to favourites
     * @param body post id
     */
    @NeedAuthentication
    @POST("/api/Story/Favorite")
    suspend fun favPost(@Body body: FavPostBody): GenericResponse<UserPostInfoItem>


}