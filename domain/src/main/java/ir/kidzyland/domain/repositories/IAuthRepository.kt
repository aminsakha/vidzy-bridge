package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.ParentTokens
import ir.kidzyland.domain.models.User

interface IAuthRepository {

    /**
     * token
     */

    fun getToken(): String?

    suspend fun refreshToken(): Result<String>


    suspend fun getSavesMobileNumber(): String?

    suspend fun requestOTPForParent(mobileNumber: String): Result<Int>

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<ParentTokens>

    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit>

    suspend fun switchAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<String>

    suspend fun getAuthorizedChildren(isLoginProcess: Boolean): Result<List<User>>

}