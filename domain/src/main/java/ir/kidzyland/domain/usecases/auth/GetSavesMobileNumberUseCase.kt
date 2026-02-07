package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class GetSavesMobileNumberUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke() = authRepository.getSavedMobileNumber()
}
