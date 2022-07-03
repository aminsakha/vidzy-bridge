package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.AuthDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.DependentUser
import ir.kidzyland.domain.models.ParentTokens
import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authDataSource: AuthDataSource) :
    IAuthRepository {
    override suspend fun getSavesMobileNumber(): String? = authDataSource.getSavedMobileNumber()

    override suspend fun getSavesUserName(): String? = authDataSource.getSavedUserName()

    override suspend fun requestOTPForParent(mobileNumber: String): Result<Unit> {
        return authDataSource.requestOTPForParent(mobileNumber)
    }

    override suspend fun requestOTP(childName: String, mobileNumber: String): Result<Unit> {
        return authDataSource.requestOTP(childName, mobileNumber)
    }


    override suspend fun verifyOtpForParent(
        code: String,
        mobileNumber: String
    ): Result<ParentTokens> {
        return authDataSource.verifyOtpForParent(code, mobileNumber)
    }

    override suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ): Result<Unit> {
        return authDataSource.confirmOTP(code, mobileNumber, name, age, avatar, deviceId, isNewUser)
    }

    override suspend fun createChild(parentToken: String, nickname: String): Result<Long> {
        return authDataSource.createChild(parentToken, nickname)
    }

    override suspend fun childLogin(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        ssoId: Long,
        nickname: String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ): Result<Unit> {
        return authDataSource.childLogin(
            parentToken,
            mobileNumber,
            idToken,
            ssoId,
            nickname,
            age,
            avatar,
            deviceId,
            isNewUser
        )
    }

    override suspend fun getMyChildren(
        parentToken: String,
        mobileNumber: String
    ): Result<List<Child>> {
        return authDataSource.getMyChildren(parentToken, mobileNumber = mobileNumber)
    }

    override suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>> {
        return authDataSource.getDependentUsers(mobileNumber = mobileNumber)
    }

    override suspend fun revokeAccessToken(refreshToken: String): Result<Unit> {
        return authDataSource.revokeToken(refreshToken)
    }


}