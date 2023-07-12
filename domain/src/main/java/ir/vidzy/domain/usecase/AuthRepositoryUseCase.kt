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


    /**
     * New Login flow
     */
    suspend fun requestOtpForParent(parentPhoneNumber: String) =
        iAuthRepository.requestOtpForParent(parentPhoneNumber)

    suspend fun confirmParentOtpCode(otpCode: String, phoneNumber: String) =
        iAuthRepository.confirmParentOtpCode(otpCode, phoneNumber)

    suspend fun getParentChildren(parentAccessToken: String) =
        iAuthRepository.getParentChildren(parentAccessToken)

    suspend fun childLogin(
        mobile: String,
        parentIdToken: String,
        childSSOId: Long,
        deviceId: String?
    ): Result<Boolean> =
        iAuthRepository.childLogin(mobile, parentIdToken, childSSOId, deviceId)

    suspend fun createChild(
        mobile: String,
        deviceId: String?,
        parentAccessToken :String,
        parentIdToken: String,
        nickname: String,
        avatar: String,
        age: Int,
        gender : Int = 0
    ): Result<Boolean> = iAuthRepository.createChild(mobile, deviceId, parentAccessToken, parentIdToken, nickname, avatar, age, gender)
}