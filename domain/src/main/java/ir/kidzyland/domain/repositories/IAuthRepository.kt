package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User

interface IAuthRepository {

    /**
     * token
     */

    fun getToken(): String?

    suspend fun refreshToken(): Result<String>


    suspend fun getSavesMobileNumber(): String?

    suspend fun requestOTPForParent(mobileNumber: String): Result<Int>

    suspend fun loginUserWithManualRefreshToken(refreshToken: String):Result<String>

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<Unit>

    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ): Result<Unit>

    suspend fun getAuthorizedChildren(): Result<List<User>>

}