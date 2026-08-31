package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.ProfileMetaDataDTO
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ProfileApiService {

    /**
     * Get user meta data
     *
     * @return user profile data
     */
    @NeedAuthentication
    @GET("api/account/user-profile")
    suspend fun getUserMetaData(): GenericResponse<ProfileMetaDataDTO>

    /**
     * Revoke user refresh token, AKA logout
     *
     * @param revokeTokenBody must contain refresh token
     */
    @NeedAuthentication
    @POST("api/account/logout")
    suspend fun revokeToken(
        @Header("accessToken") accessToken: String,
        @Header("refreshToken") refreshToken: String,
    ): GenericResponse<String>
}
