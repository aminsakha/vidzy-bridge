package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class GetRefreshTokenUseCase @Inject constructor(
    private val authRepository: IAuthRepository
) {
    operator fun invoke(): String? = authRepository.getRefreshToken()
}
