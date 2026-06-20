package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(private val repository: IAuthRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.revokeToken()
    }
}
