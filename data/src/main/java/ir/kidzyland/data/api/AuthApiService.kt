package ir.kidzyland.data.api

import ir.kidzyland.data.models.body.*
import ir.kidzyland.data.models.response.*
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.*

interface AuthApiService {

    @GET("api/account/my-children")
    suspend fun getMyChildren(
        @Header("parentAccessToken") parentToken: String,
        @Query("isOwner") isOwner: Boolean
    ): GenericResponse<ChildrenItem>

    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBodyForParent  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with verifyOtpForParent api
     */
    @POST("api/account/request-for-otp-parent")
    suspend fun requestOTPForParent(
        @Body requestOTPBodyForParent: RequestOTPBodyForParent,
    ): GenericResponse<RequestOTPResponse>

    /**
     * Request to verify an OTP code
     * @param verifyOtpForParentBody  Must contain code, keyId and mobileNumber
     * @return return parent token and idToken, idToken must be sent with child login api
     */
    @POST("api/account/login-parent")
    suspend fun verifyOtpForParent(
        @Body verifyOtpForParentBody: VerifyOtpForParentBody,
    ): GenericResponse<VerifyOtpForParentResponse>

    /**
     * Request to create new child
     * @param createChildBody  Must nickname
     * @return return ssoId and userName , we use userName in childLogin api for login new child
     */
    @POST("api/account/create-child")
    suspend fun createChild(
        @Header("parentAccessToken") parentToken: String,
        @Body createChildBody: CreateChildBody,
    ): GenericResponse<CreateChildResponse>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/account/login-child")
    suspend fun childLogin(
        @Body childLoginBody: ChildLoginBody,
    ): GenericResponse<ChildLoginResponse>

    /**
     * Update token for single story page
     */
    @POST("api/account/refreshToken")
    suspend fun refreshToken(@Body refreshTokenBody: RefreshTokenBody): GenericResponse<RefreshTokenResponse>
}
