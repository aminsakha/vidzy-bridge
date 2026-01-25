package ir.kidzyland.domain.usecases

import ir.kidzyland.domain.base.Result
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

    suspend fun getAuthorizedChildren() =
        authRepository.getAuthorizedChildren()

    suspend fun loginUserWithManualRefreshToken(refreshToken: String) =
        authRepository.loginUserWithManualRefreshToken(refreshToken)
}