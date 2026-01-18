package ir.vidzy.data.repository

import ir.vidzy.data.source.AuthDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authDataSource: AuthDataSource) :
    IAuthRepository {

    override suspend fun getSavesMobileNumber(): String? {
        return authDataSource.getSavedMobileNumber()
    }

    override suspend fun getSavesUserName(): String? {
        return authDataSource.getSavedUserName()
    }

    override suspend fun revokeToken(): Result<Unit> {
        return authDataSource.revokeToken()
    }

    override suspend fun loginUserWithManualRefreshToken(refreshToken: String): Result<String> {
        return authDataSource.loginWithTestRefreshToken(refreshToken)
    }

    override suspend fun requestOtpForParent(parentPhoneNumber: String): Result<Unit> {
        return authDataSource.requestOTPForParent(parentPhoneNumber)
    }

    override suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String
    ): Result<ConfirmOtpForParent> {
        return authDataSource.confirmParentOtpCode(otpCode, phoneNumber)
    }

    override suspend fun getAuthorizedChildren(): Result<List<User>> {
        return authDataSource.getAuthorizedChildren()
    }

    override suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> {
        return authDataSource.loginAuthorizedChild(childSSOId, deviceId)
    }

    override suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<String> {
        return authDataSource.switchAuthorizedChild(childSSOId, deviceId)
    }
}