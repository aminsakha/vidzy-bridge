package ir.kidzyland.data.api

import ir.kidzyland.data.api.middleware.NeedAuthentication
import ir.kidzyland.data.models.body.*
import ir.kidzyland.data.models.response.*
import ir.kidzyland.data.models.response.adapter.GenericResponse
import retrofit2.http.*

interface AuthApiService {

    @GET("/api/Child/GetMyChildren")
    suspend fun getMyChildren(@Header("Authorization") parentToken: String): GenericResponse<ChildResponse>


    @GET("api/Account/GetDependentUsers")
    suspend fun getDependentUsers(
        @Query("mobileNumber") mobileNumber: String
    ): GenericResponse<DependentUsersResponse>



    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBodyForParent  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with verifyOtpForParent api
     */
    @POST("/api/Account/RequestOtpForParent")
    suspend fun requestOTPForParent(@Body requestOTPBodyForParent: RequestOTPBodyForParent): GenericResponse<RequestOTPResponse>

    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBody  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with confirm otp api
     */
    @POST("/api/Account/HandShake")
    suspend fun requestOTP(@Body requestOTPBody: RequestOTPBody): GenericResponse<RequestOTPResponse>


    /**
     * Request to verify an OTP code
     * @param verifyOtpForParentBody  Must contain code, keyId and mobileNumber
     * @return return parent token and idToken, idToken must be sent with child login api
     */
    @POST("/api/Account/VerifyOtpForParent")
    suspend fun verifyOtpForParent(@Body verifyOtpForParentBody: VerifyOtpForParentBody): GenericResponse<VerifyOtpForParentResponse>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/Account/AuthenticateHandShake")
    suspend fun confirmOTP(@Body confirmOTPBody: ConfirmOTPBody): GenericResponse<ConfirmOTPResponse>


    /**
     * Request to create new child
     * @param createChildBody  Must nickname
     * @return return ssoId and userName , we use userName in childLogin api for login new child
     */
    @POST("api/Child/Create")
    suspend fun createChild(
        @Header("Authorization") parentToken: String,
        @Body createChildBody: CreateChildBody
    ): GenericResponse<CreateChildResponse>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/Account/ChildLogin")
    suspend fun childLogin(
        @Header("Authorization") parentToken: String,
        @Body childLoginBody: ChildLoginBody
    ): GenericResponse<ChildLoginResponse>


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