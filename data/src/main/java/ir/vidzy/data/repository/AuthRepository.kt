package ir.vidzy.data.repository

import ir.vidzy.data.source.AuthDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ConfirmOtpForParent
import ir.vidzy.domain.model.DependentUser
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepository @Inject constructor(private val authDataSource: AuthDataSource) : IAuthRepository {

    override suspend fun getSavesMobileNumber(): String? {
        return authDataSource.getSavedMobileNumber()
    }

    override suspend fun getSavesUserName(): String? {
        return authDataSource.getSavedUserName()
    }

    override suspend fun isUserExists(mobileNumber: String, childName: String): Boolean {
        return authDataSource.isUserExists(mobileNumber, childName)
    }

    override suspend fun requestOTP(mobileNumber: String, childName: String): Result<Unit> {
        return authDataSource.requestOTPForChild(mobileNumber, childName)
    }

    override suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        isNewUser: Boolean,
        deviceID: String?
    ): Result<Boolean> {
        return authDataSource.confirmChildOTP(code, mobileNumber, name, age, avatar, isNewUser, deviceID)
    }

    override suspend fun revokeToken(): Result<Unit> {
        return authDataSource.revokeToken()
    }

    override suspend fun getDependentUsers(mobileNumber: String): Result<List<DependentUser>> {
        return authDataSource.getDependentUsers(mobileNumber)
    }

    override suspend fun getUserInfoBySSOId(
        ssoId: Long,
        username: String,
        active: Boolean
    ): Result<DependentUser> {
        return authDataSource.getDependentUsersMetaData(
            ssoId = ssoId,
            username = username,
            active = active
        )
    }

    override suspend fun requestOtpForParent(parentPhoneNumber: String): Result<Unit> {
        return authDataSource.requestOTPForParent(parentPhoneNumber)
    }

    override suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String): Result<ConfirmOtpForParent> {
        return authDataSource.confirmParentOtpCode(otpCode, phoneNumber)
    }

    override suspend fun getParentChildren(parentAccessToken : String): Result<List<DependentUser>> {
        return authDataSource.getParentChildren(parentAccessToken)
    }

    override suspend fun childLogin(
        mobile: String,
        parentIdToken: String,
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> {
        return authDataSource.childLogin(mobile, parentIdToken, childSSOId, deviceId)
    }

    override suspend fun createChild(
        mobile: String,
        deviceId: String?,
        parentAccessToken :String,
        parentIdToken: String,
        nickname: String,
        avatar: String,
        age: Int,
        gender : Int
    ): Result<Boolean> {
        return authDataSource.createChild(mobile, deviceId, parentAccessToken, parentIdToken, nickname, avatar, age, gender)
    }
}