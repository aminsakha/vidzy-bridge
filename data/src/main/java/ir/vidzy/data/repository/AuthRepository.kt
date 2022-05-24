package ir.vidzy.data.repository

import ir.vidzy.data.source.AuthDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DependentUser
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

    override suspend fun isUserExists(mobileNumber: String, childName: String): Boolean {
        return authDataSource.isUserExists(mobileNumber, childName)
    }

    override suspend fun requestOTP(mobileNumber: String, childName: String): Result<Unit> {
        return authDataSource.requestOTP(mobileNumber, childName)
    }

    override suspend fun confirmOTP(
        code: String,
        mobileNumber: String, name: String, age: Int, avatar: String?, isNewUser: Boolean, deviceID: String?
    ): Result<Boolean> {
        return authDataSource.confirmOTP(code, mobileNumber, name, age, avatar, isNewUser, deviceID)
    }

    override suspend fun revokeToken(): Result<Unit> {
        return authDataSource.revokeToken()
    }

    override suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>> {
        return authDataSource.getDependentUsers(mobileNumber)
    }

    override suspend fun getUserInfoBySSOId(
        ssoId: Long,
        username: String,
        active: Boolean
    ): Result<DependentUser> {
        return authDataSource.getDependentUsersMetaData(
            ssoId = ssoId,
            username = username,
            active = active
        )
    }

}