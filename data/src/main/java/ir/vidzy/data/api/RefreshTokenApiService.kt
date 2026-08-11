package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.ApiHeadersOnly
import ir.vidzy.data.model.response.RefreshTokenDto
import ir.vidzy.data.model.response.adapter.ResponseDto
import retrofit2.Call
import retrofit2.http.Header
import retrofit2.http.POST

interface RefreshTokenApiService {

    /**
     * Send refreshToken to server and get a new accessToken
     *
     * @param
     * @return Access token
    */
    @ApiHeadersOnly
    @POST("api/account/refreshToken")
    fun refreshToken(
        @Header("refreshToken") refreshToken: String
    ): Call<ResponseDto<RefreshTokenDto>>
}
