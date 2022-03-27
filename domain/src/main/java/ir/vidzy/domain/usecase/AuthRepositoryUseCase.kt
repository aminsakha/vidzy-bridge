package ir.vidzy.domain.usecase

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

}