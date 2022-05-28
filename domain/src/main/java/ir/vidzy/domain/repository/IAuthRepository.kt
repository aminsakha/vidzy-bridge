package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.DependentUser

interface IAuthRepository {

    suspend fun getSavesMobileNumber(): String?

    suspend fun getSavesUserName(): String?

    suspend fun isUserExists(mobileNumber: String, childName: String): Boolean

    suspend fun requestOTP(mobileNumber: String, childName: String): Result<Unit>

    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        isNewUser: Boolean,
        deviceID: String?
    ): Result<Boolean>

    suspend fun revokeToken(): Result<Unit>

    suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>>

    suspend fun getUserInfoBySSOId(
        ssoId: Long,
        username: String,
        active: Boolean
    ): Result<DependentUser>

}