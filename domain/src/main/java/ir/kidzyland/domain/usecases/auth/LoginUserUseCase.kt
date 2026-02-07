package ir.kidzyland.domain.usecases.auth

import ir.kidzyland.domain.repositories.IAuthRepository
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke(refreshToken: String) =
        authRepository.loginWithTestRefreshToken(refreshToken)
}
