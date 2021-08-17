package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result

interface IAuthRepository {

    suspend fun getSavesMobileNumber() : String?

    suspend fun getSavesUserName() : String?

    suspend fun requestOTP(mobileNumber: String, childName:String): Result<Unit>

    suspend fun confirmOTP(code: String, mobileNumber: String, name: String, age: Int, avatar: String?): Result<Unit>

    suspend fun revokeToken(refreshToken: String) : Result<Unit>
}