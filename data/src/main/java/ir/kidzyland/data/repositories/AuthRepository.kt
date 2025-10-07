package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.ParentTokens
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authDataSource: AuthDataSource) :
    IAuthRepository {
    override suspend fun getSavesMobileNumber(): String? = authDataSource.getSavedMobileNumber()

    override suspend fun requestOTPForParent(mobileNumber: String): Result<Int> {
        return authDataSource.requestOTPForParent(mobileNumber)
    }


    override suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String
    ): Result<ParentTokens> {
        return authDataSource.verifyOtpForParent(code, mobileNumber)
    }

    override suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String
    ): Result<Unit> {
        return authDataSource.loginAuthorizedChild(
            ssoId,
            deviceId
        )
    }

    override suspend fun switchAuthorizedChild(
        ssoId: Long,
        deviceId: String
    ): Result<String> {
        return authDataSource.switchAuthorizedChild(
            ssoId,
            deviceId
        )
    }

    override suspend fun getAuthorizedChildren(
        isLoginProcess: Boolean
    ): Result<List<User>> {
        return authDataSource.getAuthorizedChildren(isLoginProcess)
    }

    override fun getToken(): String? {
        return authDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return authDataSource.refreshToken()
    }
}