package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.ChildLoginBody
import ir.vidzy.data.model.body.ConfirmOtpForParentBody
import ir.vidzy.data.model.body.RequestOtpParentBody
import ir.vidzy.data.model.response.ChildLoginDto
import ir.vidzy.data.model.response.ConfirmOtpForParentDto
import ir.vidzy.data.model.response.RefreshTokenDto
import ir.vidzy.data.model.response.RequestOTPDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {
    @NeedAuthentication
    @POST("api/account/logout")
    suspend fun revokeToken(@Header("refreshToken") refreshToken: String): GenericResponse<String>

    @POST("api/account/refreshToken")
    suspend fun refreshToken(
        @Header("refreshToken") refreshToken: String
    ): GenericResponse<RefreshTokenDto>

    @POST("api/account/requestForOTPParent")
    suspend fun requestOTPForParent(
        @Body requestOTPBody: RequestOtpParentBody
    ): GenericResponse<RequestOTPDto>

    @POST("api/account/loginParent")
    suspend fun confirmParentOtpCode(
        @Body confirmOtpForParentBody: ConfirmOtpForParentBody
    ): GenericResponse<ConfirmOtpForParentDto>

    @POST("api/account/login-authorized-child")
    suspend fun loginAuthorizedChild(
        @Body childLoginBody: ChildLoginBody
    ): GenericResponse<ChildLoginDto>
}
