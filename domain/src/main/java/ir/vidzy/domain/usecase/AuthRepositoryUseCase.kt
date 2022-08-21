package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class AuthRepositoryUseCase @Inject constructor(private val iAuthRepository: IAuthRepository) {

    suspend fun getSavesMobileNumber() = iAuthRepository.getSavesMobileNumber()

    suspend fun getSavesUserName() = iAuthRepository.getSavesUserName()

    suspend fun isUserExists(mobileNumber: String, childName: String) =
        iAuthRepository.isUserExists(mobileNumber, childName)

    suspend fun requestOTP(mobileNumber: String, childName: String) =
        iAuthRepository.requestOTP(mobileNumber, childName)

    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        isNewUser: Boolean,
        deviceID: String?
    ) =
        iAuthRepository.confirmOTP(code, mobileNumber, name, age, avatar, isNewUser, deviceID)

    suspend fun revokeToken() = iAuthRepository.revokeToken()


    suspend fun getDependentUsers(mobileNumber: String) =
        iAuthRepository.getDependentUsers(mobileNumber = mobileNumber)

    suspend fun getUserInfoBySSOId(
        ssoId: Long,
        username: String,
        active: Boolean
    ) = iAuthRepository.getUserInfoBySSOId(ssoId, username, active)

    suspend fun requestOtpForParent(parentPhoneNumber: String, deviceId: String) =
        iAuthRepository.requestOtpForParent(parentPhoneNumber, deviceId)

    suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String) =
        iAuthRepository.confirmParentOtpCode(otpCode, phoneNumber)

    suspend fun getParentChildren(parentAccessToken: String) =
        iAuthRepository.getParentChildren(parentAccessToken)

    suspend fun childLogin(
        mobile: String,
        parentIdToken: String,
        childSSOId: Long,
        isNewUser: Boolean,
        deviceId: String
    ): Result<Boolean> =
        iAuthRepository.childLogin(mobile, parentIdToken, childSSOId, isNewUser, deviceId)

    suspend fun createChild(
        parentAccessToken: String,
        age: Int,
        nickname: String,
        avatar: String,
        gender: Int ,
        keyId: String,
        parentIdToken: String,
        mobile: String
    ): Result<Boolean> = iAuthRepository.createChild(parentAccessToken, age, nickname, avatar, gender,keyId, parentIdToken, mobile)
}