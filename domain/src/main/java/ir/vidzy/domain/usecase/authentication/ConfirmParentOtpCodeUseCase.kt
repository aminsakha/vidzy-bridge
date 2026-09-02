package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class ConfirmParentOtpCodeUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(otpCode: String, phoneNumber: String): Result<Unit> {
        return repository.confirmParentOtpCode(otpCode, phoneNumber)
    }
}
