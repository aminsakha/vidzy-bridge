package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.UpdateMetaDataBody
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ProfileApiService {


    /**
     * Get All Avatars
     * @return List of avatar category
     */
    @NeedAuthentication
    @GET("api/account/getAllAvatars")
    suspend fun getAvatars(
        @Query("offset") offset: Int = 1,
        @Query("size") size: Int = 100,
    ): GenericResponse<AvatarCat>

    /**
     * Get user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @GET("api/account/child-profile")
    suspend fun getUserMetaData(): GenericResponse<MetaDataResponse>

    /**
     * Update user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @POST("api/account/updateUserInfo")
    suspend fun updateUserMetaData(
        @Body updateMetaDataBody: UpdateMetaDataBody
    ): GenericResponse<Unit>

}