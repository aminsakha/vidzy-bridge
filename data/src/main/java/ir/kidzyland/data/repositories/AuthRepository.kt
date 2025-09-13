package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.ParentTokens
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authDataSource: AuthDataSource) :
    IAuthRepository {
    override suspend fun getSavesMobileNumber(): String? = authDataSource.getSavedMobileNumber()

    override suspend fun requestOTPForParent(mobileNumber: String): Result<Unit> {
        return authDataSource.requestOTPForParent(mobileNumber)
    }


    override suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String
    ): Result<ParentTokens> {
        return authDataSource.verifyOtpForParent(code, mobileNumber)
    }

    override suspend fun createChild(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        deviceId: String,
        nickname: String,
        avatar: String?,
        age: Int
    ): Result<Unit> {
        return authDataSource.createChild(parentToken, mobileNumber, idToken, deviceId, nickname, avatar, age)
    }

    override suspend fun childLogin(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        ssoId: Long,
        deviceId: String
    ): Result<Unit> {
        return authDataSource.childLogin(
            parentToken,
            mobileNumber,
            idToken,
            ssoId,
            deviceId
        )
    }

    override suspend fun getMyChildren(
        parentToken: String,
        mobileNumber: String
    ): Result<List<Child>> {
        return authDataSource.getMyChildren(parentToken, mobileNumber = mobileNumber)
    }
}