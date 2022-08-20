package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.DependentUser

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
        isNewUser: Boolean,
        deviceID: String?
    ): Result<Boolean>

    suspend fun revokeToken(): Result<Unit>

    suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>>

    suspend fun getUserInfoBySSOId(
        ssoId: Long,
        username: String,
        active: Boolean
    ): Result<DependentUser>

    suspend fun requestOtpForParent(parentPhoneNumber: String , deviceId: String): Result<Unit>

    suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String): Result<ConfirmOtpForParent>

    suspend fun getParentChildren(parentAccessToken : String): Result<List<DependentUser>>

    suspend fun childLogin(
        mobile: String,
        parentIdToken: String,
        childSSOId: Long,
        isNewUser: Boolean,
        deviceId: String
    ): Result<Boolean>

    suspend fun createChild(
        parentAccessToken :String,
        age: Int,
        nickname: String,
        avatar: String,
        gender: Int,
        keyId: String,
        parentIdToken: String,
        mobile: String
    ): Result<Boolean>

}