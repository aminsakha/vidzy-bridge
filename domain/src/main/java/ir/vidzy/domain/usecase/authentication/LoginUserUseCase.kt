package ir.vidzy.domain.usecase.authentication

import ir.vidzy.domain.repository.IAuthRepository
import javax.inject.Inject

class LoginUserUseCase @Inject constructor(private val authRepository: IAuthRepository) {
    suspend operator fun invoke(refreshToken: String) =
        authRepository.loginWithTestRefreshToken(refreshToken)
}
