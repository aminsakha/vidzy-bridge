package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepositoryUseCase @Inject constructor(private val authRepository: IAuthRepository) {

    suspend fun getSavesMobileNumber() = authRepository.getSavesMobileNumber()

    suspend fun getSavesUserName() = authRepository.getSavesUserName()

    suspend fun requestOTP(childName: String, mobileNumber: String) =
        authRepository.requestOTP(childName, mobileNumber)

    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ) = authRepository.confirmOTP(code, mobileNumber, name, age, avatar, deviceId, isNewUser)

    suspend fun revokeAccessToken(refreshToken: String) =
        authRepository.revokeAccessToken(refreshToken)

    suspend fun getDependentUsers(mobileNumber: String) =
        authRepository.getDependentUsers(mobileNumber = mobileNumber)


    suspend fun isUserExists(userName: String) =
        authRepository.isUserExists(userName)
}