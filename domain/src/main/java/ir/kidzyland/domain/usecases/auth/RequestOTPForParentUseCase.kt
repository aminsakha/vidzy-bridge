package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class RequestOTPForParentUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke(mobileNumber: String) =
        authRepository.requestOTPForParent(mobileNumber)
}
