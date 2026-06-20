package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.auth.RefreshTokenItemDTO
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
    @POST("api/account/refresh-token")
    fun refreshToken(@Header("refreshToken") refreshToken: String): Call<RefreshTokenItemDTO>
}
