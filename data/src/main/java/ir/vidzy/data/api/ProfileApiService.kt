package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.response.MetaDataResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.GET

interface ProfileApiService {

    /**
     * Get user meta data
     * @return user profile data
     */
    @NeedAuthentication
    @GET("api/account/user-profile")
    suspend fun getUserMetaData(): GenericResponse<MetaDataResponseDto>


}