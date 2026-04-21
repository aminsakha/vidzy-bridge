package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.auth.OTP
import ir.kidzyland.domain.models.auth.SavedToken
import ir.kidzyland.domain.models.auth.VerifyOtpForParent
import ir.kidzyland.domain.models.profile.ChildLogin
import ir.kidzyland.domain.models.profile.User

interface IAuthRepository {

    fun isLoggedIn(): Boolean

    fun getToken(): String?

    fun setAccessToken(token: String)

    fun getRefreshToken(): String?

    fun setRefreshToken(refreshToken: String)

    suspend fun getSavedMobileNumber(): String?

    suspend fun requestOTPForParent(mobileNumber: String): Result<OTP>

    suspend fun verifyOtpForParent(code: String, mobileNumber: String): Result<VerifyOtpForParent>

    suspend fun getAuthorizedChildren(): Result<List<User>>

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String>

    suspend fun loginAuthorizedChild(ssoId: Long, deviceId: String): Result<ChildLogin>

    fun getSavedRefreshTokens(): List<SavedToken>

    fun addSavedRefreshToken(token: String, name: String?)

    fun removeSavedRefreshToken(token: String)
}
