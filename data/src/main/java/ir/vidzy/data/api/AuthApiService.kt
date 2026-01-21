package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.ChildLoginBodyDto
import ir.vidzy.data.model.body.ConfirmOtpForParentBodyDto
import ir.vidzy.data.model.body.RequestOtpParentBodyDto
import ir.vidzy.data.model.response.ChildLoginResponseDto
import ir.vidzy.data.model.response.ConfirmOtpForParentResponseDto
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.RequestOTPResponseDto
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApiService {
    @NeedAuthentication
    @POST("api/account/logout")
    suspend fun revokeToken(@Header("refreshToken") refreshToken: String): GenericResponse<String>

    @POST("api/account/refreshToken")
    suspend fun refreshToken(@Header("refreshToken") refreshToken: String): GenericResponse<RefreshTokenResponseDto>

    @POST("api/account/requestForOTPParent")
    suspend fun requestOTPForParent(@Body requestOTPBody: RequestOtpParentBodyDto): GenericResponse<RequestOTPResponseDto>

    @POST("api/account/loginParent")
    suspend fun confirmParentOtpCode(@Body confirmOtpForParentBody: ConfirmOtpForParentBodyDto): GenericResponse<ConfirmOtpForParentResponseDto>

    @POST("api/account/login-authorized-child")
    suspend fun loginAuthorizedChild(@Body childLoginBody: ChildLoginBodyDto): GenericResponse<ChildLoginResponseDto>

}
