package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.ChildLogin
import ir.kidzyland.domain.models.OTPResponse
import ir.kidzyland.domain.models.RefreshToken
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.models.VerifyOtpForParent

interface IAuthRepository {

    fun isLoggedIn(): Boolean

    fun getToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun getSavedMobileNumber(): String?

    suspend fun requestOTPForParent(mobileNumber: String): Result<OTPResponse>

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<VerifyOtpForParent>

    suspend fun getAuthorizedChildren(): Result<List<User>>

    suspend fun refreshUserToken(): Result<RefreshToken>

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String>

    suspend fun loginAuthorizedChild(ssoId: Long, deviceId: String): Result<ChildLogin>
}
