package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.body.ConfirmOTPBody
import ir.kidzyland.data.models.body.RefreshTokenBody
import ir.kidzyland.data.models.body.RequestOTPBody
import ir.kidzyland.data.models.body.RevokeTokenBody
import ir.kidzyland.data.models.response.ConfirmOTPResponse
import ir.kidzyland.data.models.response.DependentUsersResponse
import ir.kidzyland.data.models.response.RefreshTokenResponse
import ir.kidzyland.data.models.response.RequestOTPResponse
import retrofit2.http.*

interface AuthApiService {


    @GET("/api/Account/GetDependentUsers")
    suspend fun getDependentUsers(
        @Query("mobileNumber") mobileNumber: String
    ): GenericResponse<DependentUsersResponse>


    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBody  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with confirm otp api
     */
    @POST("/api/Account/HandShake")
    suspend fun requestOTP(@Body requestOTPBody: RequestOTPBody): GenericResponse<RequestOTPResponse>


    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("/api/Account/AuthenticateHandShake")
    suspend fun confirmOTP(@Body confirmOTPBody: ConfirmOTPBody): GenericResponse<ConfirmOTPResponse>

    /**
     * Revoke user refresh token, AKA logout
     * @param revokeTokenBody must contain refresh token
     */
    @NeedAuthentication
    @POST("/api/Account/RevokeToken")
    suspend fun revokeToken(@Body revokeTokenBody: RevokeTokenBody): GenericResponse<Unit>


    /**
     * Update token for single story page
     */
    @POST("/api/Account/RefreshToken")
    suspend fun refreshToken(@Body refreshTokenBody: RefreshTokenBody): GenericResponse<RefreshTokenResponse>


}