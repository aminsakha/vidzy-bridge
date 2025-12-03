package ir.vidzy.data.api

import ir.vidzy.data.api.middleware.NeedAuthentication
import ir.vidzy.data.model.body.*
import ir.vidzy.data.model.response.*
import ir.vidzy.data.model.response.adapter.GenericResponse
import retrofit2.http.*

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


    @GET("api/account/authorized-children-based-on-token-type")
    suspend fun getAuthorizedChildren(
        @Header("accessToken") accessToken: String,
    ): GenericResponse<UserResponseDto>

    @POST("api/account/login-authorized-child")
    suspend fun loginAuthorizedChild(@Body childLoginBody: ChildLoginBodyDto): GenericResponse<ChildLoginResponseDto>

}
