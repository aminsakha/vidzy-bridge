package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.User

interface IAuthRepository {

    suspend fun getSavesMobileNumber(): String?

    suspend fun getSavesUserName(): String?

    suspend fun revokeToken(): Result<Unit>
    suspend fun loginUserWithManualRefreshToken(refreshToken: String): Result<String>


    /**
     * New login flow
     */

    suspend fun requestOtpForParent(parentPhoneNumber: String): Result<Unit>

    suspend fun confirmParentOtpCode(
        otpCode: String,
        phoneNumber: String
    ): Result<ConfirmOtpForParent>

    suspend fun getAuthorizedChildren(): Result<List<User>>

    suspend fun loginAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean>

    suspend fun switchAuthorizedChild(
        childSSOId: Long,
        deviceId: String?
    ): Result<String>

}