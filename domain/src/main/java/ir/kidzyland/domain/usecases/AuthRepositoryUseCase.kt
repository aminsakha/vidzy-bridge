package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class AuthRepositoryUseCase @Inject constructor(private val authRepository: IAuthRepository) {

    suspend fun getSavesMobileNumber() = authRepository.getSavesMobileNumber()

    suspend fun requestOTPForParent(mobileNumber: String) =
        authRepository.requestOTPForParent(mobileNumber)

    suspend fun verifyOtpForParent(code: String, mobileNumber: String) =
        authRepository.verifyOtpForParent(code, mobileNumber)

    suspend fun loginAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ) = authRepository.loginAuthorizedChild(
        ssoId,
        deviceId,
    )

    suspend fun switchAuthorizedChild(
        ssoId: Long,
        deviceId: String,
    ) = authRepository.switchAuthorizedChild(
        ssoId,
        deviceId,
    )

    suspend fun getAuthorizedChildren(isLoginProcess: Boolean) =
        authRepository.getAuthorizedChildren(isLoginProcess)
}