package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.*
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.*

interface AuthApiService {


    /**
     * Revoke user refresh token, AKA logout
     * @param refreshToken must contain refresh token
     */
    @NeedAuthentication
    @POST("api/account/logout")
    suspend fun revokeToken(@Header("refreshToken") refreshToken: String): GenericResponse<String>


    /**
     * Update token for single video page
     */
    @POST("api/account/refreshToken")
    suspend fun refreshToken(@Header("refreshToken") refreshToken: String): GenericResponse<RefreshTokenResponse>

    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBody  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with verifyOtpForParent api
     */
    @POST("api/account/requestForOTPParent")
    suspend fun requestOTPForParent(@Body requestOTPBody: RequestOTPParenBody): GenericResponse<RequestOTPResponse>


    /**
     * Request to verify an OTP code
     * @param verifyOtpForParentBody  Must contain code, keyId and mobileNumber
     * @return return parent token and idToken, idToken must be sent with child login api
     */
    @POST("api/account/loginParent")
    suspend fun confirmParentOtpCode(@Body confirmOtpForParentBody: ConformOtpForParentBody): GenericResponse<ConfirmOtpForParentResponse>


    @GET("api/account/authorized-children-based-on-token-type")
    suspend fun getAuthorizedChildren(
        @Header("accessToken") accessToken: String,
    ): GenericResponse<UserResponse>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/account/login-authorized-child")
    suspend fun loginAuthorizedChild(@Body childLoginBody: ChildLoginBody): GenericResponse<ChildLoginResponse>

}