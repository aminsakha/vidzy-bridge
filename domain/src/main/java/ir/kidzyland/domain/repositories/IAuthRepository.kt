package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.DependentUser

interface IAuthRepository {

    suspend fun getSavesMobileNumber(): String?

    suspend fun getSavesUserName(): String?

    suspend fun requestOTP(childName: String, mobileNumber: String): Result<Unit>

    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ): Result<Unit>


    suspend fun getDependentUsers (mobileNumber: String) : Result<List<DependentUser>>

    suspend fun revokeAccessToken(refreshToken: String): Result<Unit>

}