package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

interface IAuthRepository {

    suspend fun getSavesMobileNumber(): String?

    suspend fun getSavesUserName(): String?

    suspend fun revokeToken(): Result<Unit>

    suspend fun loginWithTestRefreshToken(refreshToken: String): Result<String>

    /** New login flow */
    suspend fun requestOtpForParent(parentPhoneNumber: String): Result<Int>

    suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String): Result<Unit>

    suspend fun loginAuthorizedChild(childSSOId: Long, deviceId: String?): Result<Boolean>

    suspend fun switchAuthorizedChild(childSSOId: Long, deviceId: String?): Result<String>

    fun getToken(): String?

    fun setAccessToken(token: String)

    fun getRefreshToken(): String?

    fun setRefreshToken(refreshToken: String)

    fun getSavedRefreshTokens(): List<ir.vidzy.domain.model.SavedToken>

    fun addSavedRefreshToken(token: String, name: String?)

    fun removeSavedRefreshToken(token: String)
}
