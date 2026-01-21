package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.MetaDataResponseDto
import ir.vidzy.data.model.response.UserResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET
import retrofit2.http.Header

interface ProfileApiService {

    /**
     * Get user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @GET("api/account/user-profile")
    suspend fun getUserMetaData(): GenericResponse<MetaDataResponseDto>

    @GET("api/account/authorized-children-based-on-token-type")
    suspend fun getAuthorizedChildren(
        @Header("accessToken") accessToken: String,
    ): GenericResponse<UserResponseDto>

}