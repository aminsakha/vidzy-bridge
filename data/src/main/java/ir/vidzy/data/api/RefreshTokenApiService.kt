package ir.vidzy.data.api

import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import ir.vidzy.data.model.response.adapter.ResponseDto
import retrofit2.Call
import retrofit2.http.Header
import retrofit2.http.POST

interface RefreshTokenApiService {

    /**
     * Send refreshToken to server and get a new accessToken
     * @param
     * @return Access token
     */
    @POST("api/account/refreshToken")
    fun refreshToken(
        @Header("refreshToken") refreshToken: String ,
        @Header("ssoId") ssoId: String?  ,
        @Header("mobile") mobile: String? ,
        @Header("versionName") versionName: String? ,
        @Header("appVersion") appVersion: String? ,
    ): Call<ResponseDto<RefreshTokenResponseDto>>

}
