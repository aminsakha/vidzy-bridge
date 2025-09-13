package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.GuestPlayBody
import ir.kidzyland.data.models.body.RevokeTokenBody
import ir.kidzyland.data.models.body.UpdateMetaDataBody
import ir.kidzyland.data.models.response.AnotherUserMetadata
import ir.kidzyland.data.models.response.AvatarResponse
import ir.kidzyland.data.models.response.CreateGuestResponse
import ir.kidzyland.data.models.response.GuestCreditResponse
import ir.kidzyland.data.models.response.MetaDataResponse
import ir.kidzyland.data.models.response.ProfileResponse
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ProfileApiService {


    /**
     * Get profile data with access token
     * @return user profile data
     */
    @NeedAuthentication
    @GET("/api/Account/GetProfile")
    suspend fun getUserProfile(): GenericResponse<ProfileResponse>

    /**
     * Get All Avatars
     * @return List of avatar category
     */
    @NeedAuthentication
    @GET("/api/Avatar/GetAll")
    suspend fun getAvatars(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
    ): GenericResponse<AvatarResponse>

    /**
     * Get Avatars for guest
     * @return List of avatars
     */
    @GET("/api/Avatar/GetAllForGuest")
    suspend fun getAvatarsForGuest(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100,
    ): GenericResponse<AvatarResponse>

    /**
     * Get user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @GET("/api/UserMetadata/GetMetaData")
    suspend fun getUserMetaData(): GenericResponse<MetaDataResponse>

    @NeedAuthentication
    @GET("/api/UserMetadata/GetOtherUserMetadata")
    suspend fun getOtherUserMetaData(
        @Query("username") username: String
    ): GenericResponse<AnotherUserMetadata>


    /**
     * Update user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @POST("/api/UserMetadata/Update")
    suspend fun updateUserMetaData(
        @Body updateMetaDataBody: UpdateMetaDataBody
    ): GenericResponse<Unit>

    @POST("/api/Story/CreateGustUserStory")
    suspend fun addGuestPlayedStory(
        @Body guestPlayBody: GuestPlayBody
    ): GenericResponse<CreateGuestResponse>

    @GET("/api/Story/CanListen")
    suspend fun askForGuestCredit(
        @Query("deviceId") deviceId: String
    ): GenericResponse<GuestCreditResponse>

    /**
     * Revoke user refresh token, AKA logout
     * @param revokeTokenBody must contain refresh token
     */
    @NeedAuthentication
    @POST("/api/Account/RevokeToken")
    suspend fun revokeToken(@Body revokeTokenBody: RevokeTokenBody): GenericResponse<Unit>
}