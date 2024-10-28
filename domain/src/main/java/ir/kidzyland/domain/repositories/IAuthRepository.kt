package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Child
import ir.kidzyland.domain.models.ParentTokens

interface IAuthRepository {

    suspend fun getSavesMobileNumber(): String?

    suspend fun requestOTPForParent(mobileNumber: String): Result<Unit>

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<ParentTokens>

    suspend fun createChild(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        deviceId: String,
        nickname: String,
        avatar: String?,
        age: Int,
    ): Result<Unit>

    suspend fun childLogin(
        parentToken: String,
        mobileNumber: String,
        idToken: String,
        ssoId: Long,
        deviceId: String,
    ): Result<Unit>

    suspend fun getMyChildren(parentToken: String, mobileNumber: String): Result<List<Child>>
}