package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepositoryUseCase @Inject constructor(private val authRepository: IAuthRepository) {

    suspend fun getSavesMobileNumber() = authRepository.getSavesMobileNumber()

    suspend fun getSavesUserName() = authRepository.getSavesUserName()

    suspend fun requestOTPForParent(mobileNumber: String) =
        authRepository.requestOTPForParent(mobileNumber)

    suspend fun requestOTP(childName: String, mobileNumber: String) =
        authRepository.requestOTP(childName, mobileNumber)

    suspend fun verifyOtpForParent(code: String, mobileNumber: String) =
        authRepository.verifyOtpForParent(code, mobileNumber)

    suspend fun createChild (parentToken : String, nickname : String) = authRepository.createChild(parentToken, nickname)

    suspend fun childLogin(
        parentToken: String,
        mobileNumber: String,
        idToken : String,
        ssoId: Long,
        nickname : String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser: Boolean
    ) = authRepository.childLogin(parentToken, mobileNumber, idToken, ssoId, nickname, age, avatar, deviceId, isNewUser)

    suspend fun confirmOTP(
        code: String,
        mobileNumber: String,
        name: String,
        age: Int,
        avatar: String?,
        deviceId: String,
        isNewUser : Boolean
    ) = authRepository.confirmOTP(code, mobileNumber, name, age, avatar, deviceId, isNewUser)


    suspend fun getMyChildren(parentToken : String, mobileNumber: String) =
        authRepository.getMyChildren(parentToken, mobileNumber = mobileNumber)

    suspend fun getDependentUsers(mobileNumber: String) =
        authRepository.getDependentUsers(mobileNumber = mobileNumber)


    suspend fun revokeAccessToken(refreshToken: String) =
        authRepository.revokeAccessToken(refreshToken)

}