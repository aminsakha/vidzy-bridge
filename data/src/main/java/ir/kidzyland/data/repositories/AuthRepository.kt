package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.AuthRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authRemoteDataSource: AuthRemoteDataSource) :
    IAuthRepository {
    override suspend fun getSavesMobileNumber(): String? = authRemoteDataSource.getSavedMobileNumber()

    override suspend fun requestOTPForParent(mobileNumber: String): Result<Int> {
        return authRemoteDataSource.requestOTPForParent(mobileNumber)
    }


    override suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String
    ): Result<Unit> {
        return authRemoteDataSource.verifyOtpForParent(code, mobileNumber)
    }

    override suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String
    ): Result<Unit> {
        return authRemoteDataSource.loginAuthorizedChild(
            ssoId,
            deviceId
        )
    }

    override suspend fun getAuthorizedChildren(
        isLoginProcess: Boolean
    ): Result<List<User>> {
        return authRemoteDataSource.getAuthorizedChildren(isLoginProcess)
    }

    override fun getToken(): String? {
        return authRemoteDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return authRemoteDataSource.refreshToken()
    }
}