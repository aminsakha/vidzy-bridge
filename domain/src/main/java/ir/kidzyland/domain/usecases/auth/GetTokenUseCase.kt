package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class GetTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(): String? = authRepository.getToken()
}
