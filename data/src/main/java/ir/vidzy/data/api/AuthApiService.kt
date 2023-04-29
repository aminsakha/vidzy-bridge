package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.*
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.*

interface AuthApiService {


    /**
     * Check username exists or not
     * @param mobileNumber  user mobileNumber
     * @param childName  child's name
     * @return return keyId, must be sent with confirm otp api
     */
    @GET("api/account/isUsernameExists")
    suspend fun userExists(
        @Query("mobile") mobileNumber: String,
        @Query("childName") childName: String
    ): GenericResponse<Boolean>

    /**
     * Get dependent users of a mobile number
     */
    @GET("api/account/getDependentUserListByMobileNumber")
    suspend fun getDependentUsers(
        @Query("offset") offset: Int = 0,
        @Query("size") pageSize: Int = 50,
        @Query("mobile") mobileNumber: String
    ): GenericResponse<DependentUsersResponse>

    /**
     * Get metadata of a dependent user by sso id
     * @param ssoId dependent user SSO ID
     */
    @GET("api/account/getUserInfoBySSOId")
    suspend fun getUserInfoBySSOId(
        @Query("ssoId") ssoId: Long
    ): GenericResponse<DependentUserMetaDataResponse>

    /**
     * Request to send an OTP code to entered mobileNumber
     * @param requestOTPBody  Must contain mobileNumber and UUID
     * @return return keyId, must be sent with confirm otp api
     */
    @POST("api/account/requestForOTP")
    suspend fun requestOTP(@Body requestOTPBody: RequestOTPBody): GenericResponse<RequestOTPResponse>


    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/account/login")
    suspend fun confirmOTP(@Body confirmOTPBody: ConfirmOTPBody): GenericResponse<ConfirmOTPResponse>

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


    @GET("api/account/getMyChildren")
    suspend fun getParentChildren(
        @Header("parentAccessToken") parentToken: String,
        @Query("isOwner") isOwner: Boolean = true
    ): GenericResponse<DependentUsersResponse>

    /**
     * Send otpCode and keyId(that received from request otp code api) and sign user in!
     * @param confirmOTPBody  Must contain mobileNumber, keyId and OTP code
     * @return user data
     */
    @POST("api/account/loginChild")
    suspend fun childLogin(@Body childLoginBody: ChildLoginBody): GenericResponse<ChildLoginResponse>

    /**
     * Request to create new child
     * @param createChildBody  Must nickname
     * @return return ssoId and userName , we use userName in childLogin api for login new child
     */
    @POST("api/account/createChild")
    suspend fun createChild(
        @Header("parentAccessToken") parentToken: String,
        @Body createChildBody: CreateChildBody
    ): GenericResponse<CreateChildResponse>

}