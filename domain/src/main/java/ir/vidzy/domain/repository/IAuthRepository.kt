package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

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
        isUserExists: Boolean
    ): Result<Unit>

    suspend fun revokeToken(): Result<Unit>
}