package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.AuthApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.models.body.ChildLoginBody
import ir.kidzyland.data.models.body.RequestOTPBodyForParent
import ir.kidzyland.data.models.body.VerifyOtpForParentBody
import ir.kidzyland.data.models.response.toDomain
import ir.kidzyland.data.util.mapEntitiesOrError
import ir.kidzyland.data.util.mapEntityOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.ChildLogin
import ir.kidzyland.domain.models.OTPResponse
import ir.kidzyland.domain.models.RefreshToken
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.VerifyOtpForParent
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val authApiService: AuthApiService,
) {

    suspend fun requestOTPForParent(mobileNumber: String): Result<OTPResponse> {
        return authApiService.requestOTPForParent(RequestOTPBodyForParent(mobileNumber = mobileNumber))
            .mapEntityOrError(
                getOne = { otpResponse -> otpResponse.singleResult },
                mapOne = { response -> response.toDomain() },
                nullError = Error.Unknown,
            )
    }

    suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String,
        keyId: String,
    ): Result<VerifyOtpForParent> {
        val verifyOtpForParentRequestBody = VerifyOtpForParentBody(
            code = code,
            keyId = keyId,
            mobileNumber = mobileNumber,
        )
        return authApiService.verifyOtpForParent(verifyOtpForParentBody = verifyOtpForParentRequestBody)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it.toDomain() },
            )
    }

    suspend fun getAuthorizedChildren(parentAccessToken: String): Result<List<User>> {
        return authApiService.getAuthorizedChildren(
            accessToken = parentAccessToken
        ).mapEntitiesOrError(
            getList = { it.result },
            mapItem = { it.toDomain(false) },
            emptyError = Error.EmptyResult,
        )
    }

    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
        keyId: String,
        parentIdToken: String,
        phoneNumber: String,
    ): Result<ChildLogin> {
        return authApiService.loginAuthorizedChild(
            ChildLoginBody(
                mobile = phoneNumber,
                keyId = keyId,
                childSSOId = ssoId,
                deviceId = deviceId,
                parentIdToken = parentIdToken,
            )
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it.toDomain() }
        )
    }


    suspend fun refreshExpiredToken(refreshToken: String): Result<RefreshToken> {
        return authApiService.refreshToken(refreshToken)
            .mapEntityOrError(
                getOne = { response -> response.singleResult },
                mapOne = { it.toDomain() },
                nullError = Error.EmptyResult,
            )
    }


}