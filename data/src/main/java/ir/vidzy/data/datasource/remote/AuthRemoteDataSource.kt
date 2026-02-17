package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.model.body.ChildLoginBodyDto
import ir.vidzy.data.model.body.ConfirmOtpForParentBodyDto
import ir.vidzy.data.model.body.RequestOtpParentBodyDto
import ir.vidzy.data.model.response.ChildLoginResponseDto
import ir.vidzy.data.model.response.ConfirmOtpForParentResponseDto
import ir.vidzy.data.model.response.MetaDataResponseDto
import ir.vidzy.data.model.response.RefreshTokenResponseDto
import ir.vidzy.data.model.response.RequestOTPResponseDto
import ir.vidzy.data.runtime.RuntimeConfig
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRemoteDataSource @Inject constructor(
    private val profileApiService: ProfileApiService,
    private val eventManager: EventManager
) : BaseDataSource() {

    suspend fun requestOTPForParent(parentPhoneNumber: String): Result<RequestOTPResponseDto> {
        return authApiService.requestOTPForParent(RequestOtpParentBodyDto(mobileNumber = parentPhoneNumber))
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )
    }

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String,
        keyId: String,
    ): Result<ConfirmOtpForParentResponseDto> {
        return authApiService.confirmParentOtpCode(
            ConfirmOtpForParentBodyDto(
                code = otpCode,
                keyId = keyId,
                mobileNumber = phoneNumber
            )
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        )
    }

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<RefreshTokenResponseDto> =
        authApiService.refreshToken(refreshToken)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.Unknown
            )

    suspend fun getUserMetaData(): Result<MetaDataResponseDto> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )
    }

    suspend fun loginWithTestNumber(): Result<RefreshTokenResponseDto> =
        authApiService.refreshToken(RuntimeConfig.testerRefreshToken)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.TestUser
            )

    /**
     * New Login Flow
     */
    suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?,
        keyId: String,
        parentIdToken: String,
        phoneNumber: String,
    ): Result<ChildLoginResponseDto> =
        authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it },
            nullError = Error.Unknown
        )

    suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?,
        keyId: String,
        phoneNumber: String
    ): Result<ChildLoginResponseDto> {
        // get idToken from  server , if it faced network error , return it to user
        val parentIdToken = getParentTokenData()?.idToken
            ?: return Result.Error(Error.NotLoggedIn)
        return authApiService.loginAuthorizedChild(
            ChildLoginBodyDto(
                mobile = phoneNumber,
                parentIdToken = parentIdToken,
                keyId = keyId,
                childSSOId = childSSOId,
                deviceId = deviceId
            )
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it },
            nullError = Error.Unknown
        )
    }

    /**
     * Get and Update profile
     */
    suspend fun getProfile(): Result<MetaDataResponseDto> =
        profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = {
                    eventManager.loginAsDependentUser()
                    it.singleResult
                },
                mapOne = { it }
            )

    /**
     * LogOut
     */
    suspend fun revokeToken(refreshToken: String): Result<Unit> =
        authApiService.revokeToken(refreshToken).mapSuccessOrError()

}