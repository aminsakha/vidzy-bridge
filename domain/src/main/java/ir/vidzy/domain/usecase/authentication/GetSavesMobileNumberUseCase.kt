package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class GetSavesMobileNumberUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(): String? {
        return repository.getSavesMobileNumber()
    }
}
