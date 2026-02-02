package ir.kidzyland.data.api

import ir.kidzyland.data.models.response.adapter.GenericResponse
import ir.kidzyland.data.models.response.auth.ChildLoginDTO
import ir.kidzyland.data.models.response.auth.OtpDTO
import ir.kidzyland.data.models.response.auth.RefreshTokenDTO
import ir.kidzyland.data.models.response.auth.UserItemDTO
import ir.kidzyland.data.models.response.auth.VerifyOtpForParentDTO
import ir.kidzyland.data.models.response.auth.body.ChildLoginBody
import ir.kidzyland.data.models.response.auth.body.OtpForParentBody
import ir.kidzyland.data.models.response.auth.body.VerifyOtpForParentBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {

    @GET("api/account/authorized-children-based-on-token-type")
    suspend fun getAuthorizedChildren(
        @Header("accessToken") accessToken: String
    ): GenericResponse<UserItemDTO>

    /**
     * Request to send an OTP code to entered mobileNumber
     * @param otpForParentBody  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with verifyOtpForParent api
     */
    @POST("api/account/request-for-otp-parent")
    suspend fun requestOTPForParent(
        @Body otpForParentBody: OtpForParentBody,
    ): GenericResponse<OtpDTO>

    /**
     * Request to verify an OTP code
     * @param verifyOtpForParentBody  Must contain code, keyId and mobileNumber
     * @return return parent token and idToken, idToken must be sent with child login api
     */
    @POST("api/account/login-parent")
    suspend fun verifyOtpForParent(
        @Body verifyOtpForParentBody: VerifyOtpForParentBody,
    ): GenericResponse<VerifyOtpForParentDTO>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/account/login-authorized-child")
    suspend fun loginAuthorizedChild(
        @Body childLoginBody: ChildLoginBody,
    ): GenericResponse<ChildLoginDTO>

    /**
     * Update token for single story page
     */
    @POST("api/account/refresh-token")
    suspend fun refreshToken(
        @Header("refreshToken") refreshToken: String
    ): GenericResponse<RefreshTokenDTO>
}
