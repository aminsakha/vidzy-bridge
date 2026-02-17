package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.extension.mapSuccessOrError
import ir.vidzy.data.firebase.EventManager
import ir.vidzy.data.model.body.ChildLoginBody
import ir.vidzy.data.model.body.ConfirmOtpForParentBody
import ir.vidzy.data.model.body.RequestOtpParentBody
import ir.vidzy.data.model.response.ChildLoginDto
import ir.vidzy.data.model.response.ConfirmOtpForParentDto
import ir.vidzy.data.model.response.MetaDataDto
import ir.vidzy.data.model.response.RefreshTokenDto
import ir.vidzy.data.model.response.RequestOTPDto
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRemoteDataSource @Inject constructor(
    private val profileApiService: ProfileApiService,
    private val eventManager: EventManager
) : BaseDataSource() {

    suspend fun requestOTPForParent(parentPhoneNumber: String): Result<RequestOTPDto> {
        return authApiService.requestOTPForParent(RequestOtpParentBody(mobileNumber = parentPhoneNumber))
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )
    }

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String,
        keyId: String,
    ): Result<ConfirmOtpForParentDto> {
        return authApiService.confirmParentOtpCode(
            ConfirmOtpForParentBody(
                code = otpCode,
                keyId = keyId,
                mobileNumber = phoneNumber
            )
        ).mapEntityOrError(
            getOne = { it.singleResult },
            mapOne = { it }
        )
    }

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<RefreshTokenDto> =
        authApiService.refreshToken(refreshToken)
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
                nullError = Error.Unknown
            )

    suspend fun getUserMetaData(): Result<MetaDataDto> {
        return profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it }
            )
    }

    /**
     * New Login Flow
     */
    suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?,
        keyId: String,
        parentIdToken: String,
        phoneNumber: String,
    ): Result<ChildLoginDto> =
        authApiService.loginAuthorizedChild(
            ChildLoginBody(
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
    ): Result<ChildLoginDto> {
        // get idToken from  server , if it faced network error , return it to user
        val parentIdToken = getParentTokenData()?.idToken
            ?: return Result.Error(Error.NotLoggedIn)
        return authApiService.loginAuthorizedChild(
            ChildLoginBody(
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
    suspend fun getProfile(): Result<MetaDataDto> =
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