package ir.kidzyland.data.api

import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.response.RefreshTokenResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshTokenApiService {

    /**
     * Send refreshToken to server and get a new accessToken
     * @param
     * @return Access token
     */
    @POST("/api/Account/RefreshToken")
    fun refreshToken(@Body refreshTokenBody: RefreshTokenBody): Call<RefreshTokenResponse>

}