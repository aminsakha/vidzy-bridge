package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class VerifyOtpForParentUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke(code: String, mobileNumber: String) =
        authRepository.verifyOtpForParent(code, mobileNumber)
}
