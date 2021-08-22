package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.ConfirmOTPBody
import ir.vidzy.data.model.body.RequestOTPBody
import ir.vidzy.data.model.body.RevokeTokenBody
import ir.vidzy.data.model.response.ConfirmOTPResponse
import ir.vidzy.data.model.response.RequestOTPResponse
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {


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
    suspend fun revokeToken(@Header("refreshToken") refreshToken: String): GenericResponse<Unit>


}